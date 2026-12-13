package com.example.flightmanagementsystem.service;

import com.example.flightmanagementsystem.model.*;
import com.example.flightmanagementsystem.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.time.*;

@Service
public class NoticeBoardService {
    private final CrudRepository<NoticeBoard, String> noticeBoardRepository;
    private final FlightService flightService;

    public NoticeBoardService(CrudRepository<NoticeBoard, String> noticeBoardRepository, FlightService flightService) {
        this.noticeBoardRepository = noticeBoardRepository;
        this.flightService = flightService;
    }

    public NoticeBoard createNoticeBoard(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date must not be null");
        }
        NoticeBoard board = new NoticeBoard(UUID.randomUUID().toString(), date);
        return noticeBoardRepository.save(board);
    }

    public List<NoticeBoard> getAllNoticeBoards() {
        return noticeBoardRepository.findAll();
    }

    public NoticeBoard getNoticeBoardById(String id) {
        return noticeBoardRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Notice board not found: " + id));
    }

    public NoticeBoard updateNoticeBoard(String id, LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date must not be null");
        }
        NoticeBoard board = getNoticeBoardById(id);
        boolean flightOnOtherDay = board.getFlightsOfTheDay().stream()
            .anyMatch(f -> !f.getDepartureTime().toLocalDate().equals(date));
        if (flightOnOtherDay) {
            throw new IllegalStateException("Date cannot change: flights of this notice board depart on the current date");
        }
        board.setDate(date);
        return noticeBoardRepository.save(board);
    }

    public void deleteNoticeBoard(String id) {
        NoticeBoard board = getNoticeBoardById(id);
        // flights that have already departed are deleted together with the notice board
        LocalDateTime now = LocalDateTime.now();
        if (board.getFlightsOfTheDay().stream().anyMatch(f -> !f.getDepartureTime().isBefore(now))) {
            throw new IllegalStateException("Notice board still has flights that have not departed yet");
        }
        // copy, because deleting a flight removes it from the notice board's own list
        new ArrayList<>(board.getFlightsOfTheDay()).forEach(f -> flightService.deleteFlight(f.getId()));
        noticeBoardRepository.deleteById(id);
    }
}
