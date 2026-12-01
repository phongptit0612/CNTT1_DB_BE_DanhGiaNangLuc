package vn.rikkei.cinemabox.booking;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateBookingRequest(
        @NotNull(message = "customerId không được để trống")
        @Min(value = 1, message = "customerId phải lớn hơn 0")
        Long customerId,

        @NotNull(message = "showtimeId không được để trống")
        @Min(value = 1, message = "showtimeId phải lớn hơn 0")
        Long showtimeId,

        @NotNull(message = "quantity không được để trống")
        @Min(value = 1, message = "quantity phải lớn hơn 0")
        Integer quantity) {
}
