package com.example.flightmanagementsystem.controller;

import com.example.flightmanagementsystem.model.Luggage;
import com.example.flightmanagementsystem.service.LuggageService;
import com.example.flightmanagementsystem.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/luggage")
public class LuggageController {
    private final LuggageService luggageService;
    private final TicketService ticketService;

    public LuggageController(LuggageService luggageService, TicketService ticketService) {
        this.luggageService = luggageService;
        this.ticketService = ticketService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("luggageList", luggageService.getAllLuggage());
        return "luggage/index";
    }

    @GetMapping("/new")
    public String form(Model model) {
        Luggage luggage = new Luggage();
        luggage.setStatus(Luggage.Status.CHECKED_IN);
        model.addAttribute("luggage", luggage);
        model.addAttribute("tickets", ticketService.getAllTickets());
        return "luggage/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("luggage") Luggage luggage,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("tickets", ticketService.getAllTickets());
            return "luggage/form";
        }
        luggageService.registerLuggage(luggage.getTicketId());
        return "redirect:/luggage";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") String id) {
        luggageService.deleteLuggage(id);
        return "redirect:/luggage";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable("id") String id, Model model) {
        model.addAttribute("luggage", luggageService.getLuggageById(id));
        return "luggage/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") String id, Model model) {
        Luggage luggage = luggageService.getLuggageById(id);
        model.addAttribute("luggage", luggage);
        model.addAttribute("statuses", allowedStatuses(luggage.getStatus()));
        return "luggage/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") String id,
                         @Valid @ModelAttribute("luggage") Luggage luggage,
                         BindingResult bindingResult,
                         Model model) {
        Luggage existing = luggageService.getLuggageById(id);
        luggage.setId(id);
        luggage.setTicketId(existing.getTicketId());

        if (luggage.getStatus() != null
                && luggage.getStatus() != existing.getStatus()
                && !existing.getStatus().canChangeTo(luggage.getStatus())) {
            bindingResult.rejectValue("status", "invalidTransition",
                    "Invalid status transition from " + existing.getStatus() + " to " + luggage.getStatus());
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", allowedStatuses(existing.getStatus()));
            return "luggage/edit";
        }
        luggageService.updateStatus(id, luggage.getStatus());
        return "redirect:/luggage";
    }

    private List<Luggage.Status> allowedStatuses(Luggage.Status current) {
        return Arrays.stream(Luggage.Status.values())
                .filter(s -> s == current || current.canChangeTo(s))
                .toList();
    }
}