package com.example.booking.booking;

import com.example.booking.error.ApiException;
import com.example.booking.room.Room;
import com.example.booking.room.RoomRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final Clock clock;

    public BookingService(BookingRepository bookings, RoomRepository rooms, Clock clock) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public BookingResponse get(Long id) {
        Booking booking = bookings.findById(id).orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND, "BOOKING_NOT_FOUND", "Booking " + id + " not found"));
        return BookingResponse.from(booking);
    }

    private static boolean onQuarterHour(LocalDateTime t) {
        return t.getMinute() % 15 == 0      // :00 :15 :30 :45
                && t.getSecond() == 0           // 10:15:30 is not on the boundary
                && t.getNano() == 0;            // 10:15:00.5 isn't either
    }

    private boolean isValidTimes(LocalDateTime start, LocalDateTime end) {
        if (!start.isBefore(end)) return false;
        if (start.isBefore(LocalDateTime.now(clock))) return false;
        if (!onQuarterHour(start) || !onQuarterHour(end)) return false;
        return Duration.between(start, end).compareTo(Duration.ofHours(4)) <= 0;
    }

    @Transactional
    public BookingResponse create(CreateBookingRequest request) {
        if (!isValidTimes(request.start(), request.end())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "start and end times are not valid");
        }
        Room r = rooms.findById(request.roomId()).orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND, "ROOM_NOT_FOUND", "Room not found")
        );
        if (!r.isActive()) {
            throw new ApiException(HttpStatus.CONFLICT, "ROOM_INACTIVE", "Room is not active");
        }

        if (r.getCapacity() < request.attendees()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CAPACITY_EXCEEDED", "Attendees exceeds capacity");
        }
        if (bookings.existsOverlap(r.getId(), request.start(), request.end())) {
            throw new ApiException(HttpStatus.CONFLICT, "BOOKING_CONFLICT", "Booking conflict");
        }

        Booking b = bookings.save(new Booking(
                r,
                request.organizerEmail(),
                request.title(),
                request.start(),
                request.end(),
                request.attendees()));
        return BookingResponse.from(b);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> roomBookings(Long roomId, LocalDateTime from, LocalDateTime to) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings.findAll()) {
            if (b.getRoom().getId().equals(roomId)
                    && b.getStatus() == BookingStatus.CONFIRMED
                    && b.getStart().isBefore(to)
                    && b.getEnd().isAfter(from)) {
                result.add(b);
            }
        }
        result.sort((a, b) -> a.getStart().compareTo(b.getStart()));
        List<BookingResponse> responses = new ArrayList<>();
        for (Booking b : result) {
            responses.add(BookingResponse.from(b));
        }
        return responses;
    }

    @Transactional
    public BookingResponse cancel(Long id, String organizerEmail) {
        Booking b = bookings.findById(id).orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND, "BOOKING_NOT_FOUND", "Booking " + id + " not found"));
        if (!b.getOrganizerEmail().equals(organizerEmail.toLowerCase())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "NOT_ORGANIZER", "Can't cancel another organizer booking");
        }
        if (BookingStatus.CANCELLED.equals(b.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "ALREADY_CANCELLED", "Booking already cancelled");
        }
        if (!b.getStart().isAfter(LocalDateTime.now(clock))) {
            throw new ApiException(HttpStatus.CONFLICT, "BOOKING_STARTED", "Booking already started");
        }

        b.cancel();
        return BookingResponse.from(b);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> byOrganizer(String organizer, int page, int size) {
        if (page < 0) throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "page is invalid");
        if (size < 1 || size > 100)
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "size is invalid");
        Pageable pageable = PageRequest.of(page, size, Sort.by("start", "id"));   // sort by start, ties by id
        return bookings.findByOrganizerEmail(organizer.toLowerCase(Locale.ROOT), pageable)
                .map(BookingResponse::from);                                       // Page.map keeps the total
    }

    @Transactional
    public BookingResponse patchBooking(Long id, String organizer, String etag, PatchBookingRequest request) {
        Booking b = bookings.findById(id).orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND, "BOOKING_NOT_FOUND", "Booking " + id + " not found"));
        if (!b.getOrganizerEmail().equals(organizer.toLowerCase(Locale.ROOT))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "NOT_ORGANIZER", "This is not your booking");
        }
        String bookingEtag = BookingResponse.from(b).etag();
        if (!bookingEtag.equals(etag)) {
            throw new ApiException(HttpStatus.PRECONDITION_FAILED, "PRECONDITION_FAILED", "Booking has been changed");
        }
        if (BookingStatus.CANCELLED.equals(b.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "ALREADY_CANCELLED", "Booking already cancelled");
        }
        if (!b.getStart().isAfter(LocalDateTime.now(clock))) {
            throw new ApiException(HttpStatus.CONFLICT, "BOOKING_STARTED", "Booking already started");
        }
        if (b.getRoom().getCapacity() < request.attendees()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CAPACITY_EXCEEDED", "Attendees exceeds capacity");
        }
        b.update(request.title(), request.attendees());
        bookings.flush();
        return BookingResponse.from(b);
    }
}
