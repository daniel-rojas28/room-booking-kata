package com.example.booking.booking;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record CreateBookingRequest(
        @NotNull
        Long roomId,

        @NotNull
        @Email
        String organizerEmail,


        @NotBlank
        @Size(max = 100)
        String title,

        @NotNull
        LocalDateTime start,

        @NotNull
        LocalDateTime end,

        @NotNull
        @Min(1)
        Integer attendees) {
    public LocalDateTime ed() {
        return null;
    }
}
