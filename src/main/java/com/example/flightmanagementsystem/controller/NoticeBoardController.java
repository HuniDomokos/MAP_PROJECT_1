package com.example.flightmanagementsystem.controller;

import com.example.flightmanagementsystem.model.NoticeBoard;
import com.example.flightmanagementsystem.service.NoticeBoardService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;

@Controller
@RequestMapping("/notice-boards")
public class NoticeBoardController {
    private final NoticeBoardService noticeBoardService;

    public NoticeBoardController(NoticeBoardService noticeBoardService) {
        this.noticeBoardService = noticeBoardService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("noticeBoards", noticeBoardService.getAllNoticeBoards());
        return "noticeboard/index";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("noticeBoard", new NoticeBoard());
        return "noticeboard/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("noticeBoard") NoticeBoard noticeBoard,
                         BindingResult bindingResult) {
        if (noticeBoard.getDate() != null && isDuplicateDate(noticeBoard.getDate(), null)) {
            bindingResult.rejectValue("date", "duplicate", "A notice board for this date already exists");
        }
        if (bindingResult.hasErrors()) {
            return "noticeboard/form";
        }
        noticeBoardService.createNoticeBoard(noticeBoard.getDate());
        return "redirect:/notice-boards";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") String id) {
        noticeBoardService.deleteNoticeBoard(id);
        return "redirect:/notice-boards";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable("id") String id, Model model) {
        model.addAttribute("noticeBoard", noticeBoardService.getNoticeBoardById(id));
        return "noticeboard/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") String id, Model model) {
        model.addAttribute("noticeBoard", noticeBoardService.getNoticeBoardById(id));
        return "noticeboard/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") String id,
                         @Valid @ModelAttribute("noticeBoard") NoticeBoard noticeBoard,
                         BindingResult bindingResult) {
        noticeBoard.setId(id);
        if (noticeBoard.getDate() != null && isDuplicateDate(noticeBoard.getDate(), id)) {
            bindingResult.rejectValue("date", "duplicate", "A notice board for this date already exists");
        }
        if (bindingResult.hasErrors()) {
            return "noticeboard/edit";
        }
        noticeBoardService.updateNoticeBoard(id, noticeBoard.getDate());
        return "redirect:/notice-boards";
    }

    private boolean isDuplicateDate(LocalDate date, String excludeId) {
        return noticeBoardService.getAllNoticeBoards().stream()
                .anyMatch(nb -> nb.getDate() != null
                        && nb.getDate().equals(date)
                        && (excludeId == null || !nb.getId().equals(excludeId)));
    }
}