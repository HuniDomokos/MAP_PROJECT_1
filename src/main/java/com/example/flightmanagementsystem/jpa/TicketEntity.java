package com.example.flightmanagementsystem.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Table "tickets". A ticket belongs to one passenger and one flight and has many luggage items. */
@Entity
@Table(name = "tickets")
public class TicketEntity {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "price", nullable = false)
    private double price;

    @Column(name = "seat_number", nullable = false, length = 20)
    private String seatNumber;

    @ManyToOne(optional = false)
    @JoinColumn(name = "passenger_id", nullable = false)
    private PassengerEntity passenger;

    @ManyToOne(optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private FlightEntity flight;

    @OneToMany(mappedBy = "ticket")
    private List<LuggageEntity> luggages = new ArrayList<>();

    public TicketEntity() {
    }

    public TicketEntity(String id, double price, String seatNumber,
                        PassengerEntity passenger, FlightEntity flight) {
        this.id = id;
        this.price = price;
        this.seatNumber = seatNumber;
        this.passenger = passenger;
        this.flight = flight;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    public PassengerEntity getPassenger() { return passenger; }
    public void setPassenger(PassengerEntity passenger) { this.passenger = passenger; }
    public FlightEntity getFlight() { return flight; }
    public void setFlight(FlightEntity flight) { this.flight = flight; }
    public List<LuggageEntity> getLuggages() { return luggages; }
    public void setLuggages(List<LuggageEntity> luggages) { this.luggages = luggages; }
}
