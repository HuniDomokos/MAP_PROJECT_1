package com.example.flightmanagementsystem.controller;

import com.example.flightmanagementsystem.model.Flight;
import com.example.flightmanagementsystem.model.FlightAssignment;
import com.example.flightmanagementsystem.model.Staff;
import com.example.flightmanagementsystem.service.FlightAssignmentService;
import com.example.flightmanagementsystem.service.FlightService;
import com.example.flightmanagementsystem.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/flight-assignments")
public class FlightAssignmentController {
    private final FlightAssignmentService assignmentService;
    private final FlightService flightService;
    private final StaffService staffService;

    public FlightAssignmentController(FlightAssignmentService assignmentService,
                                      FlightService flightService,
                                      StaffService staffService) {
        this.assignmentService = assignmentService;
        this.flightService = flightService;
        this.staffService = staffService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("assignments", assignmentService.getAllAssignments());
        model.addAttribute("flightNames", getFlightNameMap());
        model.addAttribute("staffNames", getStaffNameMap());
        return "flightassignment/index";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("assignment", new FlightAssignment());
        model.addAttribute("flights", flightService.getAllFlights());
        model.addAttribute("staffMembers", staffService.getAllStaff());
        return "flightassignment/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("assignment") FlightAssignment assignment,
                         BindingResult bindingResult,
                         Model model) {
        if (isDuplicateAssignment(assignment.getFlightId(), assignment.getStaffId(), null)) {
            bindingResult.rejectValue("staffId", "duplicate", "This staff member is already assigned to this flight");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("flights", flightService.getAllFlights());
            model.addAttribute("staffMembers", staffService.getAllStaff());
            return "flightassignment/form";
        }
        assignmentService.assignStaff(assignment.getFlightId(), assignment.getStaffId());
        return "redirect:/flight-assignments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") String id) {
        assignmentService.removeAssignment(id);
        return "redirect:/flight-assignments";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable("id") String id, Model model) {
        model.addAttribute("assignment", assignmentService.getAssignmentById(id));
        model.addAttribute("flightNames", getFlightNameMap());
        model.addAttribute("staffNames", getStaffNameMap());
        return "flightassignment/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") String id, Model model) {
        model.addAttribute("assignment", assignmentService.getAssignmentById(id));
        model.addAttribute("flights", flightService.getAllFlights());
        model.addAttribute("staffMembers", staffService.getAllStaff());
        return "flightassignment/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") String id,
                         @Valid @ModelAttribute("assignment") FlightAssignment assignment,
                         BindingResult bindingResult,
                         Model model) {
        assignment.setId(id);
        if (isDuplicateAssignment(assignment.getFlightId(), assignment.getStaffId(), id)) {
            bindingResult.rejectValue("staffId", "duplicate", "This staff member is already assigned to this flight");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("flights", flightService.getAllFlights());
            model.addAttribute("staffMembers", staffService.getAllStaff());
            return "flightassignment/edit";
        }
        assignmentService.updateAssignment(id, assignment.getFlightId(), assignment.getStaffId());
        return "redirect:/flight-assignments";
    }

    private Map<String, String> getFlightNameMap() {
        return flightService.getAllFlights().stream()
                .collect(Collectors.toMap(Flight::getId, Flight::getName, (a, b) -> a));
    }

    private Map<String, String> getStaffNameMap() {
        return staffService.getAllStaff().stream()
                .collect(Collectors.toMap(Staff::getId, Staff::getName, (a, b) -> a));
    }

    private boolean isDuplicateAssignment(String flightId, String staffId, String excludeId) {
        if (flightId == null || flightId.isBlank() || staffId == null || staffId.isBlank()) {
            return false;
        }
        return assignmentService.getAllAssignments().stream()
                .anyMatch(a -> flightId.equals(a.getFlightId())
                        && staffId.equals(a.getStaffId())
                        && (excludeId == null || !a.getId().equals(excludeId)));
    }
}