package com.example.booking.booking;

import jakarta.validation.constraints.*;

public record PatchBookingRequest(
        @Size(max = 100) @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        String title,

        @Min(1)
        Integer attendees
) {
}
