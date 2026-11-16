package com.example.booking.room;

import com.example.booking.error.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RoomService {
    private final RoomRepository repository;

    public RoomService(RoomRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Room> findAvailable(LocalDateTime start, LocalDateTime end, int attendees){
        if(!start.isBefore(end) || attendees < 1){
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Validation error");
        }
        return repository.findAvailable(start, end, attendees);
    }


}
