package com.example.flightmanagementsystem.jpa;

import com.example.flightmanagementsystem.model.*;
import com.example.flightmanagementsystem.repository.CrudRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositories for the profile "mysql". Every bean converts between the domain class
 * (Airplane, Flight, ...) and the JPA entity (AirplaneEntity, FlightEntity, ...).
 * The services never see the entities.
 */
@Configuration
@Profile("mysql")
public class MysqlRepositoryConfig {

    /** Loads the row a foreign key points to. */
    private static <E> E ref(JpaRepository<E, String> repo, String id, String what) {
        return repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(what + " not found: " + id));
    }

    @Bean
    public CrudRepository<Airplane, String> airplaneRepository(AirplaneJpaRepository jpa) {
        return new JpaCrudRepository<>(jpa,
                e -> new Airplane(e.getId(), e.getNumber(), e.getCapacity()),
                a -> new AirplaneEntity(a.getId(), a.getNumber(), a.getCapacity()),
                Airplane::getId);
    }

    @Bean
    public CrudRepository<Passenger, String> passengerRepository(PassengerJpaRepository jpa) {
        return new JpaCrudRepository<>(jpa,
                e -> new Passenger(e.getId(), e.getName(), e.getCurrency(), e.getEmail()),
                p -> new PassengerEntity(p.getId(), p.getName(), p.getCurrency(), p.getEmail()),
                Passenger::getId);
    }

    @Bean
    public CrudRepository<NoticeBoard, String> noticeBoardRepository(NoticeBoardJpaRepository jpa) {
        return new JpaCrudRepository<>(jpa,
                e -> new NoticeBoard(e.getId(), e.getDate()),
                b -> new NoticeBoardEntity(b.getId(), b.getDate()),
                NoticeBoard::getId);
    }

    @Bean
    public CrudRepository<Flight, String> flightRepository(FlightJpaRepository jpa,
                                                           AirplaneJpaRepository airplanes,
                                                           NoticeBoardJpaRepository boards) {
        return new JpaCrudRepository<>(jpa,
                e -> new Flight(e.getId(), e.getName(), e.getNoticeBoard().getId(),
                        e.getAirplane().getId(), e.getDepartureTime()),
                f -> new FlightEntity(f.getId(), f.getName(), f.getDepartureTime(),
                        ref(airplanes, f.getAirplaneId(), "Airplane"),
                        ref(boards, f.getNoticeBoardId(), "Notice board")),
                Flight::getId);
    }

    @Bean
    public CrudRepository<Ticket, String> ticketRepository(TicketJpaRepository jpa,
                                                           PassengerJpaRepository passengers,
                                                           FlightJpaRepository flights) {
        return new JpaCrudRepository<>(jpa,
                e -> new Ticket(e.getId(), e.getPassenger().getId(), e.getFlight().getId(),
                        e.getPrice(), e.getSeatNumber()),
                t -> new TicketEntity(t.getId(), t.getPrice(), t.getSeatNumber(),
                        ref(passengers, t.getPassengerId(), "Passenger"),
                        ref(flights, t.getFlightId(), "Flight")),
                Ticket::getId);
    }

    @Bean
    public CrudRepository<Luggage, String> luggageRepository(LuggageJpaRepository jpa,
                                                             TicketJpaRepository tickets) {
        return new JpaCrudRepository<>(jpa,
                e -> new Luggage(e.getId(), e.getTicket().getId(), e.getStatus()),
                l -> new LuggageEntity(l.getId(), l.getStatus(),
                        ref(tickets, l.getTicketId(), "Ticket")),
                Luggage::getId);
    }

    @Bean
    public CrudRepository<Staff, String> staffRepository(StaffJpaRepository jpa) {
        return new JpaCrudRepository<>(jpa,
                e -> {
                    if (e instanceof AirlineEmployeeEntity a) {
                        return new AirlineEmployee(a.getId(), a.getName(), a.getRole());
                    }
                    AirportEmployeeEntity p = (AirportEmployeeEntity) e;
                    return new AirportEmployee(p.getId(), p.getName(), p.getDesignation(), p.getDepartment());
                },
                s -> {
                    if (s instanceof AirlineEmployee a) {
                        return new AirlineEmployeeEntity(a.getId(), a.getName(), a.getRole());
                    }
                    AirportEmployee p = (AirportEmployee) s;
                    return new AirportEmployeeEntity(p.getId(), p.getName(), p.getDesignation(), p.getDepartment());
                },
                Staff::getId);
    }

    @Bean
    public CrudRepository<FlightAssignment, String> flightAssignmentRepository(FlightAssignmentJpaRepository jpa,
                                                                                FlightJpaRepository flights,
                                                                                StaffJpaRepository staff) {
        return new JpaCrudRepository<>(jpa,
                e -> new FlightAssignment(e.getId(), e.getFlight().getId(), e.getStaff().getId()),
                a -> new FlightAssignmentEntity(a.getId(),
                        ref(flights, a.getFlightId(), "Flight"),
                        ref(staff, a.getStaffId(), "Staff member")),
                FlightAssignment::getId);
    }
}
