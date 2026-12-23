package com.acciojobs.bookmyshow.model;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class HoldTypes {

    public record Input(@NotEmpty @Size(max = 8) List<@NotNull @Positive Long> showSeatIds){

    }
    public record SeatPrice(long showSeatId, int priceRupees){

    }

    public record View(String ref,
                       long showId,
                       List<Long> showSeatIds,
                       long totalRupees,
                       long expiresAt){

    }

    public record BookingActionView(String ref, List<Long> showseatIds, String state){

    }

    public record CancellationView(String ref,String state){

    }
    public record BookingListItem(String ref, long showId, String state, long createdAt){

    }
    public record BookingSeatView(long showSeatId,
                                  String label,
                                  int priceRupees){

    }

    public record BookingView(String ref,
                              long showId,
                              String state,
                              Long expireAt,
                              List<BookingSeatView> seats,
                              long totalRupees){

    }

}