package com.example.flightmanagementsystem.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Table "passengers". One passenger has many tickets. */
@Entity
@Table(name = "passengers")
public class PassengerEntity {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "currency", nullable = false, length = 20)
    private String currency;

    @Column(name = "email", nullable = false)
    private String email;

    @OneToMany(mappedBy = "passenger")
    private List<TicketEntity> tickets = new ArrayList<>();

    public PassengerEntity() {
    }

    public PassengerEntity(String id, String name, String currency, String email) {
        this.id = id;
        this.name = name;
        this.currency = currency;
        this.email = email;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<TicketEntity> getTickets() { return tickets; }
    public void setTickets(List<TicketEntity> tickets) { this.tickets = tickets; }
}
