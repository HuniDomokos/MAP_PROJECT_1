package com.example.flightmanagementsystem.controller;

import com.example.flightmanagementsystem.model.Flight;
import com.example.flightmanagementsystem.service.AirplaneService;
import com.example.flightmanagementsystem.service.FlightService;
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

@Controller
@RequestMapping("/flights")
public class FlightController {
    private final FlightService flightService;
    private final AirplaneService airplaneService;
    private final NoticeBoardService noticeBoardService;

    public FlightController(FlightService flightService,
                            AirplaneService airplaneService,
                            NoticeBoardService noticeBoardService) {
        this.flightService = flightService;
        this.airplaneService = airplaneService;
        this.noticeBoardService = noticeBoardService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("flights", flightService.getAllFlights());
        return "flight/index";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("flight", new Flight());
        model.addAttribute("airplanes", airplaneService.getAllAirplanes());
        model.addAttribute("noticeBoards", noticeBoardService.getAllNoticeBoards());
        return "flight/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("flight") Flight flight,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("airplanes", airplaneService.getAllAirplanes());
            model.addAttribute("noticeBoards", noticeBoardService.getAllNoticeBoards());
            return "flight/form";
        }
        flightService.createFlight(flight.getName(), flight.getAirplaneId(), flight.getNoticeBoardId(), flight.getDepartureTime());
        return "redirect:/flights";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") String id) {
        flightService.deleteFlight(id);
        return "redirect:/flights";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable("id") String id, Model model) {
        model.addAttribute("flight", flightService.getFlightById(id));
        return "flight/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") String id, Model model) {
        model.addAttribute("flight", flightService.getFlightById(id));
        model.addAttribute("airplanes", airplaneService.getAllAirplanes());
        model.addAttribute("noticeBoards", noticeBoardService.getAllNoticeBoards());
        return "flight/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") String id,
                         @Valid @ModelAttribute("flight") Flight flight,
                         BindingResult bindingResult,
                         Model model) {
        flight.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("airplanes", airplaneService.getAllAirplanes());
            model.addAttribute("noticeBoards", noticeBoardService.getAllNoticeBoards());
            return "flight/edit";
        }
        flightService.updateFlight(id, flight.getName(), flight.getAirplaneId(), flight.getNoticeBoardId(), flight.getDepartureTime());
        return "redirect:/flights";
    }
}