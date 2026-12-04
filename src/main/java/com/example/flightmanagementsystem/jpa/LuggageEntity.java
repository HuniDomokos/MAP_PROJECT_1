package com.example.flightmanagementsystem.jpa;

import com.example.flightmanagementsystem.model.Luggage;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Table "luggage". Every luggage item belongs to one ticket. */
@Entity
@Table(name = "luggage")
public class LuggageEntity {

    @Id
    @Column(length = 36)
    private String id;

    // stored as text (CHECKED_IN, LOADED, DELIVERED), not as a number
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private Luggage.Status status;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private TicketEntity ticket;

    public LuggageEntity() {
    }

    public LuggageEntity(String id, Luggage.Status status, TicketEntity ticket) {
        this.id = id;
        this.status = status;
        this.ticket = ticket;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Luggage.Status getStatus() { return status; }
    public void setStatus(Luggage.Status status) { this.status = status; }
    public TicketEntity getTicket() { return ticket; }
    public void setTicket(TicketEntity ticket) { this.ticket = ticket; }
}
