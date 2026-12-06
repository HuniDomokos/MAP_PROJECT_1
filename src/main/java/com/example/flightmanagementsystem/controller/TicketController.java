package com.example.flightmanagementsystem.controller;

import com.example.flightmanagementsystem.model.Flight;
import com.example.flightmanagementsystem.model.Ticket;
import com.example.flightmanagementsystem.service.AirplaneService;
import com.example.flightmanagementsystem.service.FlightService;
import com.example.flightmanagementsystem.service.PassengerService;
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

@Controller
@RequestMapping("/tickets")
public class TicketController {
    private final TicketService ticketService;
    private final PassengerService passengerService;
    private final FlightService flightService;
    private final AirplaneService airplaneService;

    public TicketController(TicketService ticketService,
                            PassengerService passengerService,
                            FlightService flightService,
                            AirplaneService airplaneService) {
        this.ticketService = ticketService;
        this.passengerService = passengerService;
        this.flightService = flightService;
        this.airplaneService = airplaneService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("tickets", ticketService.getAllTickets());
        return "ticket/index";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("ticket", new Ticket());
        model.addAttribute("passengers", passengerService.getAllPassengers());
        model.addAttribute("flights", flightService.getAllFlights());
        return "ticket/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("ticket") Ticket ticket,
                         BindingResult bindingResult,
                         Model model) {
        validateTicketBusinessRules(ticket, null, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("passengers", passengerService.getAllPassengers());
            model.addAttribute("flights", flightService.getAllFlights());
            return "ticket/form";
        }
        ticketService.bookTicket(ticket.getPassengerId(), ticket.getFlightId(), ticket.getSeatNumber(), ticket.getPrice());
        return "redirect:/tickets";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") String id) {
        ticketService.cancelTicket(id);
        return "redirect:/tickets";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable("id") String id, Model model) {
        model.addAttribute("ticket", ticketService.getTicketById(id));
        return "ticket/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") String id, Model model) {
        model.addAttribute("ticket", ticketService.getTicketById(id));
        model.addAttribute("passengers", passengerService.getAllPassengers());
        model.addAttribute("flights", flightService.getAllFlights());
        return "ticket/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") String id,
                         @Valid @ModelAttribute("ticket") Ticket ticket,
                         BindingResult bindingResult,
                         Model model) {
        ticket.setId(id);
        validateTicketBusinessRules(ticket, id, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("passengers", passengerService.getAllPassengers());
            model.addAttribute("flights", flightService.getAllFlights());
            return "ticket/edit";
        }
        ticketService.updateTicket(id, ticket.getPassengerId(), ticket.getFlightId(), ticket.getSeatNumber(), ticket.getPrice());
        return "redirect:/tickets";
    }

    private void validateTicketBusinessRules(Ticket ticket, String excludeId, BindingResult bindingResult) {
        if (ticket.getFlightId() == null || ticket.getFlightId().isBlank()) {
            return;
        }
        if (ticket.getSeatNumber() != null && !ticket.getSeatNumber().isBlank()) {
            boolean seatTaken = ticketService.getAllTickets().stream()
                    .anyMatch(t -> t.getFlightId().equals(ticket.getFlightId())
                            && t.getSeatNumber() != null
                            && t.getSeatNumber().equalsIgnoreCase(ticket.getSeatNumber().trim())
                            && (excludeId == null || !t.getId().equals(excludeId)));
            if (seatTaken) {
                bindingResult.rejectValue("seatNumber", "duplicate", "This seat is already taken on the selected flight");
            }
        }
        Flight flight = flightService.getFlightById(ticket.getFlightId());
        if (flight != null && flight.getAirplaneId() != null) {
            var airplane = airplaneService.getAirplaneById(flight.getAirplaneId());
            if (airplane != null && airplane.getCapacity() != null) {
                long bookedCount = ticketService.getAllTickets().stream()
                        .filter(t -> t.getFlightId().equals(ticket.getFlightId())
                                && (excludeId == null || !t.getId().equals(excludeId)))
                        .count();
                if (bookedCount >= airplane.getCapacity()) {
                    bindingResult.rejectValue("flightId", "capacity", "Flight has reached maximum airplane capacity");
                }
            }
        }
    }
}