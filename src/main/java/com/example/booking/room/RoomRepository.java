package com.example.booking.room;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {
    @Query("""
        select r from Room r
        where r.active = true
          and r.capacity >= :attendees
          and not exists (
              select b from Booking b
              where b.room = r
                and b.status = com.example.booking.booking.BookingStatus.CONFIRMED
                and b.start < :end
                and b.end > :start)
        order by r.capacity, r.name
        """)
    List<Room> findAvailable(LocalDateTime start, LocalDateTime end, int attendees);

    List<Room>findByActiveTrue();
}
