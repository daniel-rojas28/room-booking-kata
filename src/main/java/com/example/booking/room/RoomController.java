package com.example.booking.room;

import com.example.booking.booking.BookingResponse;
import com.example.booking.booking.BookingService;

import java.time.LocalDateTime;
import java.util.List;

import com.example.booking.error.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rooms")
public class RoomController {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private RoomService roomService;

    @Autowired
    private BookingService bookingService;

    @GetMapping
    public List<Room> all() {
        return roomRepository.findAll();
    }

    @GetMapping("/{id}")
    public Room get(@PathVariable Long id) {
        return roomRepository.findById(id).orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND, "ROOM_NOT_FOUND", "Room with id " + id + "not found")
        );
    }

    @GetMapping("/{id}/bookings")
    public List<BookingResponse> bookings(@PathVariable Long id, @RequestParam LocalDateTime from,
                                          @RequestParam LocalDateTime to) {
        return bookingService.roomBookings(id, from, to);
    }

    @GetMapping("/available")
    public List<Room> findAvailable(
            @RequestParam LocalDateTime start,
            @RequestParam LocalDateTime end,
            @RequestParam Integer attendees) {
        return roomService.findAvailable(start,end,attendees);
    }
}
