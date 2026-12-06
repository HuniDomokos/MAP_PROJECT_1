package com.example.flightmanagementsystem.controller;

import com.example.flightmanagementsystem.model.Passenger;
import com.example.flightmanagementsystem.service.PassengerService;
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
@RequestMapping("/passengers")
public class PassengerController {
    private final PassengerService passengerService;

    public PassengerController(PassengerService passengerService) {
        this.passengerService = passengerService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("passengers", passengerService.getAllPassengers());
        return "passenger/index";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("passenger", new Passenger());
        return "passenger/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("passenger") Passenger passenger,
                         BindingResult bindingResult) {
        if (passenger.getEmail() != null && !passenger.getEmail().isBlank()
                && isDuplicateEmail(passenger.getEmail(), null)) {
            bindingResult.rejectValue("email", "duplicate", "Email address is already registered");
        }
        if (bindingResult.hasErrors()) {
            return "passenger/form";
        }
        passengerService.createPassenger(passenger.getName(), passenger.getCurrency().toUpperCase(), passenger.getEmail());
        return "redirect:/passengers";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") String id) {
        passengerService.deletePassenger(id);
        return "redirect:/passengers";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable("id") String id, Model model) {
        model.addAttribute("passenger", passengerService.getPassengerById(id));
        return "passenger/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") String id, Model model) {
        model.addAttribute("passenger", passengerService.getPassengerById(id));
        return "passenger/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") String id,
                         @Valid @ModelAttribute("passenger") Passenger passenger,
                         BindingResult bindingResult) {
        passenger.setId(id);
        if (passenger.getEmail() != null && !passenger.getEmail().isBlank()
                && isDuplicateEmail(passenger.getEmail(), id)) {
            bindingResult.rejectValue("email", "duplicate", "Email address is already registered");
        }
        if (bindingResult.hasErrors()) {
            return "passenger/edit";
        }
        passengerService.updatePassenger(id, passenger.getName(), passenger.getCurrency().toUpperCase(), passenger.getEmail());
        return "redirect:/passengers";
    }

    private boolean isDuplicateEmail(String email, String excludeId) {
        return passengerService.getAllPassengers().stream()
                .anyMatch(p -> p.getEmail() != null
                        && p.getEmail().equalsIgnoreCase(email.trim())
                        && (excludeId == null || !p.getId().equals(excludeId)));
    }
}