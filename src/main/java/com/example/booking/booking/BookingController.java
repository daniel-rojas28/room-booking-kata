package com.example.booking.booking;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public BookingResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody CreateBookingRequest request) {
        BookingResponse b = service.create(request);
        return ResponseEntity.created(URI.create("/bookings/" + b.id())).body(b);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancel(
            @RequestHeader(value = "X-User-Email") String userEmail,
            @PathVariable Long id) {
        BookingResponse b = service.cancel(id, userEmail);
        return ResponseEntity.ok(b);
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> listMyBookings(
            @RequestParam String organizer,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Page<BookingResponse> bookings = service.byOrganizer(organizer, page, size);
        return ResponseEntity
                .ok()
                .header("X-Total-Count", String.valueOf(bookings.getTotalElements()))
                .body(bookings.getContent());
    }
}
