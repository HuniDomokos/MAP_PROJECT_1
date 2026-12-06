package com.example.flightmanagementsystem.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class Luggage {

    public enum Status {
        CHECKED_IN, LOADED, DELIVERED;

        public boolean canChangeTo(Status next) {
            return switch (this) {
                case CHECKED_IN -> next == LOADED;
                case LOADED -> next == DELIVERED;
                case DELIVERED -> false;
            };
        }
    }

    private String id;

    @NotBlank(message = "Ticket is required")
    private String ticketId;

    @NotNull(message = "Status is required")
    private Status status;

    public Luggage() {
    }

    public Luggage(String id, String ticketId, Status status) {
        this.id = id;
        this.ticketId = ticketId;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}