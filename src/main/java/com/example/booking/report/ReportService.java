package com.example.booking.report;

import com.example.booking.booking.Booking;
import com.example.booking.booking.BookingRepository;
import com.example.booking.room.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private static final LocalTime OPEN = LocalTime.of(8, 0);
    private static final LocalTime CLOSE = LocalTime.of(18, 0);
    private static final long DAY_MINUTES = Duration.between(OPEN, CLOSE).toMinutes();   // 600

    private final BookingRepository bookings;
    private final RoomRepository rooms;

    public ReportService(BookingRepository bookings, RoomRepository rooms) {
        this.bookings = bookings;
        this.rooms = rooms;
    }

    @Transactional(readOnly = true)
    public List<RoomUtilization> utilization(LocalDate date) {
        // 1. window
        LocalDateTime open = date.atTime(OPEN);
        LocalDateTime close = date.atTime(CLOSE);

        // 2 + 3. confirmed bookings overlapping the window, clipped, summed per room
        Map<Long, Long> minutesByRoom = bookings.findConfirmedOverlapping(open, close).stream()
                .collect(Collectors.groupingBy(
                        b -> b.getRoom().getId(),
                        Collectors.summingLong(b -> clippedMinutes(b, open, close))));

        // 4 + 5. every active room (0 if no bookings), percent, sorted
        return rooms.findByActiveTrue().stream()
                .map(r -> {
                    long minutes = minutesByRoom.getOrDefault(r.getId(), 0L);
                    return new RoomUtilization(r.getId(), r.getName(), minutes, percent(minutes));
                })
                .sorted(Comparator.comparingDouble(RoomUtilization::utilizationPercent).reversed()
                        .thenComparing(RoomUtilization::roomName))
                .toList();
    }

    private static long clippedMinutes(Booking b, LocalDateTime open, LocalDateTime close) {
        LocalDateTime from = b.getStart().isAfter(open) ? b.getStart() : open;
        LocalDateTime to = b.getEnd().isBefore(close) ? b.getEnd() : close;
        return Duration.between(from, to).toMinutes();
    }

    private static double percent(long minutes) {
        return BigDecimal.valueOf(minutes * 100)
                .divide(BigDecimal.valueOf(DAY_MINUTES), 1, RoundingMode.HALF_UP)
                .doubleValue();
    }
}