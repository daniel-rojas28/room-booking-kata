package com.example.booking.booking;

import com.example.booking.room.Room;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Room room;

    @Column(nullable = false)
    private String organizerEmail;

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAttendees(int attendees) {
        this.attendees = attendees;
    }

    @Column(nullable = false)
    private String title;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime start;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime end;

    private int attendees;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.CONFIRMED;

    @Version
    private Long version;

    protected Booking() {
    }

    public Booking(Room room, String organizerEmail, String title, LocalDateTime start, LocalDateTime end, int attendees) {
        this.room = room;
        this.organizerEmail = organizerEmail.toLowerCase();
        this.title = title;
        this.start = start;
        this.end = end;
        this.attendees = attendees;
    }

    public void cancel() {
        this.status = BookingStatus.CANCELLED;
    }

    public Long getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public String getOrganizerEmail() {
        return organizerEmail;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public int getAttendees() {
        return attendees;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public Long getVersion() {
        return version;
    }

    public void update(String title, Integer attendees) {
        if (title != null) this.title = title;
        if (attendees != null) this.attendees = attendees;
    }
}
