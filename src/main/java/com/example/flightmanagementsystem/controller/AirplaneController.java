package com.example.flightmanagementsystem.controller;

import com.example.flightmanagementsystem.model.Airplane;
import com.example.flightmanagementsystem.service.AirplaneService;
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
@RequestMapping("/airplanes")
public class AirplaneController {
    private final AirplaneService airplaneService;

    public AirplaneController(AirplaneService airplaneService) {
        this.airplaneService = airplaneService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("airplanes", airplaneService.getAllAirplanes());
        return "airplane/index";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("airplane", new Airplane());
        return "airplane/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("airplane") Airplane airplane,
                         BindingResult bindingResult) {
        if (airplane.getNumber() != null && isDuplicateNumber(airplane.getNumber(), null)) {
            bindingResult.rejectValue("number", "duplicate", "Airplane number must be unique");
        }
        if (bindingResult.hasErrors()) {
            return "airplane/form";
        }
        airplaneService.createAirplane(airplane.getNumber(), airplane.getCapacity());
        return "redirect:/airplanes";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") String id) {
        airplaneService.deleteAirplane(id);
        return "redirect:/airplanes";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable("id") String id, Model model) {
        model.addAttribute("airplane", airplaneService.getAirplaneById(id));
        return "airplane/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") String id, Model model) {
        model.addAttribute("airplane", airplaneService.getAirplaneById(id));
        return "airplane/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") String id,
                         @Valid @ModelAttribute("airplane") Airplane airplane,
                         BindingResult bindingResult) {
        airplane.setId(id);
        if (airplane.getNumber() != null && isDuplicateNumber(airplane.getNumber(), id)) {
            bindingResult.rejectValue("number", "duplicate", "Airplane number must be unique");
        }
        if (bindingResult.hasErrors()) {
            return "airplane/edit";
        }
        airplaneService.updateAirplane(id, airplane.getNumber(), airplane.getCapacity());
        return "redirect:/airplanes";
    }

    private boolean isDuplicateNumber(int number, String excludeId) {
        return airplaneService.getAllAirplanes().stream()
                .anyMatch(a -> a.getNumber() != null
                        && a.getNumber() == number
                        && (excludeId == null || !a.getId().equals(excludeId)));
    }
}