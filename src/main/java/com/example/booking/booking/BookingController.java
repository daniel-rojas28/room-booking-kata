package com.example.booking.booking;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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
    public ResponseEntity<BookingResponse> get(
            @PathVariable Long id,
            @RequestHeader(value = HttpHeaders.IF_NONE_MATCH, required = false) String ifNoneMatch) {
        BookingResponse b = this.service.get(id);

        String eTag = b.etag();
        if (eTag.equals(ifNoneMatch)) {
            return ResponseEntity
                    .status(HttpStatus.NOT_MODIFIED)
                    .eTag(eTag)
                    .build();
        }
        return ResponseEntity.ok()
                .eTag(eTag)
                .body(b);
    }

    @PostMapping
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody CreateBookingRequest request) {
        BookingResponse b = service.create(request);
        return ResponseEntity.created(URI.create("/bookings/" + b.id())).body(b);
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

    @PatchMapping("/{id}")
    public ResponseEntity<BookingResponse> patchBooking(
            @RequestHeader(value = "X-User-Email") String email,
            @RequestHeader(value = "If-Match") String ifMatch,
            @PathVariable Long id,
            @Valid @RequestBody PatchBookingRequest request
    ) {
        BookingResponse response = service.patchBooking(id, email, ifMatch, request);
        return ResponseEntity.ok().eTag(response.etag()).body(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancel(
            @RequestHeader(value = "X-User-Email") String userEmail,
            @PathVariable Long id
    ) {
        BookingResponse res = this.service.cancel(id, userEmail);
        return ResponseEntity.ok(res);
    }
}
