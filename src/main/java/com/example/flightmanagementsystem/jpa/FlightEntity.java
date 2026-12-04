package com.example.flightmanagementsystem.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Table "flights". Every flight belongs to exactly one airplane and one notice board
 * (two foreign keys) and has many tickets and flight assignments.
 */
@Entity
@Table(name = "flights")
public class FlightEntity {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    // owning side: the column airplane_id is a foreign key to airplanes(id)
    @ManyToOne(optional = false)
    @JoinColumn(name = "airplane_id", nullable = false)
    private AirplaneEntity airplane;

    @ManyToOne(optional = false)
    @JoinColumn(name = "notice_board_id", nullable = false)
    private NoticeBoardEntity noticeBoard;

    @OneToMany(mappedBy = "flight")
    private List<TicketEntity> tickets = new ArrayList<>();

    @OneToMany(mappedBy = "flight")
    private List<FlightAssignmentEntity> flightAssignments = new ArrayList<>();

    public FlightEntity() {
    }

    public FlightEntity(String id, String name, LocalDateTime departureTime,
                        AirplaneEntity airplane, NoticeBoardEntity noticeBoard) {
        this.id = id;
        this.name = name;
        this.departureTime = departureTime;
        this.airplane = airplane;
        this.noticeBoard = noticeBoard;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }
    public AirplaneEntity getAirplane() { return airplane; }
    public void setAirplane(AirplaneEntity airplane) { this.airplane = airplane; }
    public NoticeBoardEntity getNoticeBoard() { return noticeBoard; }
    public void setNoticeBoard(NoticeBoardEntity noticeBoard) { this.noticeBoard = noticeBoard; }
    public List<TicketEntity> getTickets() { return tickets; }
    public void setTickets(List<TicketEntity> tickets) { this.tickets = tickets; }
    public List<FlightAssignmentEntity> getFlightAssignments() { return flightAssignments; }
    public void setFlightAssignments(List<FlightAssignmentEntity> flightAssignments) { this.flightAssignments = flightAssignments; }
}
