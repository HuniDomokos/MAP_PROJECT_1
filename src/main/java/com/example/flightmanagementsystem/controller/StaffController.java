package com.example.flightmanagementsystem.controller;

import com.example.flightmanagementsystem.model.AirlineEmployee;
import com.example.flightmanagementsystem.model.AirportEmployee;
import com.example.flightmanagementsystem.model.Staff;
import com.example.flightmanagementsystem.service.StaffService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/staff")
public class StaffController {
    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    public static class StaffForm {
        private String id;

        @NotBlank(message = "Staff type is required")
        private String type = "AIRLINE";

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        private String name;

        @Size(max = 100, message = "Role must be at most 100 characters")
        private String role;

        @Size(max = 100, message = "Designation must be at most 100 characters")
        private String designation;

        @Size(max = 100, message = "Department must be at most 100 characters")
        private String department;

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getDesignation() { return designation; }
        public void setDesignation(String designation) { this.designation = designation; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
    }

    @GetMapping
    public String index(Model model) {
        List<Staff> allStaff = staffService.getAllStaff();
        model.addAttribute("airlineEmployees", allStaff.stream()
                .filter(s -> s instanceof AirlineEmployee)
                .map(s -> (AirlineEmployee) s)
                .toList());
        model.addAttribute("airportEmployees", allStaff.stream()
                .filter(s -> s instanceof AirportEmployee)
                .map(s -> (AirportEmployee) s)
                .toList());
        return "staff/index";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("staffForm", new StaffForm());
        return "staff/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("staffForm") StaffForm staffForm,
                         BindingResult bindingResult) {
        validateSubtypeFields(staffForm, bindingResult);
        if (bindingResult.hasErrors()) {
            return "staff/form";
        }
        if ("AIRLINE".equals(staffForm.getType())) {
            staffService.createAirlineEmployee(staffForm.getName(), staffForm.getRole());
        } else {
            staffService.createAirportEmployee(staffForm.getName(), staffForm.getDesignation(), staffForm.getDepartment());
        }
        return "redirect:/staff";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") String id) {
        staffService.deleteStaff(id);
        return "redirect:/staff";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable("id") String id, Model model) {
        Staff staff = staffService.getStaffById(id);
        model.addAttribute("staff", staff);
        model.addAttribute("type", staff instanceof AirlineEmployee ? "AIRLINE" : "AIRPORT");
        return "staff/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") String id, Model model) {
        Staff staff = staffService.getStaffById(id);
        StaffForm form = new StaffForm();
        form.setId(staff.getId());
        form.setName(staff.getName());
        if (staff instanceof AirlineEmployee airline) {
            form.setType("AIRLINE");
            form.setRole(airline.getRole());
        } else if (staff instanceof AirportEmployee airport) {
            form.setType("AIRPORT");
            form.setDesignation(airport.getDesignation());
            form.setDepartment(airport.getDepartment());
        }
        model.addAttribute("staffForm", form);
        return "staff/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") String id,
                         @Valid @ModelAttribute("staffForm") StaffForm staffForm,
                         BindingResult bindingResult) {
        Staff existing = staffService.getStaffById(id);
        staffForm.setId(id);
        staffForm.setType(existing instanceof AirlineEmployee ? "AIRLINE" : "AIRPORT");
        validateSubtypeFields(staffForm, bindingResult);

        if (bindingResult.hasErrors()) {
            return "staff/edit";
        }
        if (existing instanceof AirlineEmployee) {
            staffService.updateAirlineEmployee(id, staffForm.getName(), staffForm.getRole());
        } else {
            staffService.updateAirportEmployee(id, staffForm.getName(), staffForm.getDesignation(), staffForm.getDepartment());
        }
        return "redirect:/staff";
    }

    private void validateSubtypeFields(StaffForm form, BindingResult bindingResult) {
        if ("AIRLINE".equals(form.getType())) {
            if (form.getRole() == null || form.getRole().isBlank()) {
                bindingResult.rejectValue("role", "NotBlank", "Role is required for an airline employee");
            }
        } else if ("AIRPORT".equals(form.getType())) {
            if (form.getDesignation() == null || form.getDesignation().isBlank()) {
                bindingResult.rejectValue("designation", "NotBlank", "Designation is required for an airport employee");
            }
            if (form.getDepartment() == null || form.getDepartment().isBlank()) {
                bindingResult.rejectValue("department", "NotBlank", "Department is required for an airport employee");
            }
        } else {
            bindingResult.rejectValue("type", "Invalid", "Invalid staff type");
        }
    }
}