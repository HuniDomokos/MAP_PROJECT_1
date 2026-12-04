package com.example.flightmanagementsystem.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Table "notice_boards". One notice board lists the flights of one day. */
@Entity
@Table(name = "notice_boards")
public class NoticeBoardEntity {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "board_date", nullable = false)
    private LocalDate date;

    @OneToMany(mappedBy = "noticeBoard")
    private List<FlightEntity> flights = new ArrayList<>();

    public NoticeBoardEntity() {
    }

    public NoticeBoardEntity(String id, LocalDate date) {
        this.id = id;
        this.date = date;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public List<FlightEntity> getFlights() { return flights; }
    public void setFlights(List<FlightEntity> flights) { this.flights = flights; }
}
