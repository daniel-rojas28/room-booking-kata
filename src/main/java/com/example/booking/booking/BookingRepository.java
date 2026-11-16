package com.example.booking.booking;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("""
            SElECT count(b) > 0 FROM Booking b
                        WHERE b.room.id = :roomId
                                    AND b.status = com.example.booking.booking.BookingStatus.CONFIRMED
                                    AND b.start < :end
                                    AND b.end > :start
            """
    )
    public boolean existsOverlap(Long roomId, LocalDateTime start, LocalDateTime end);

    @EntityGraph(attributePaths = "room")          // load each booking's room in the SAME query (no N+1)
    Page<Booking> findByOrganizerEmail(String organizerEmail, Pageable pageable);
}
