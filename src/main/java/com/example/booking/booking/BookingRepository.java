package com.example.booking.booking;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("""
            SElECT count(b) > 0 FROM Booking b
                        WHERE b.room.id = :roomId
                                    AND b.status = com.example.booking.booking.BookingStatus.CONFIRMED
                                    AND b.start < :end
                                    AND b.end > :start
            """
    )
    boolean existsOverlap(Long roomId, LocalDateTime start, LocalDateTime end);


    @EntityGraph(attributePaths = "room")
        // load each booking's room in the SAME query (no N+1)
    Page<Booking> findByOrganizerEmail(String organizerEmail, Pageable pageable);

    @Query("""
            select b from Booking b join fetch b.room
            where b.status = com.example.booking.booking.BookingStatus.CONFIRMED
              and b.start < :close and b.end > :open
            """)
    List<Booking> findConfirmedOverlapping(LocalDateTime open, LocalDateTime close);

    @Query("""
    SELECT b FROM Booking b
    JOIN FETCH b.room
    WHERE b.status = com.example.booking.booking.BookingStatus.CONFIRMED
              AND b.start < :close
              AND b.end > :open
              AND b.room.id = :id
    ORDER BY b.start

""")
    List<Booking> findRoomBookings(Long id, LocalDateTime open, LocalDateTime close);
}
