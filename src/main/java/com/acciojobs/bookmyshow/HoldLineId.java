package com.acciojobs.bookmyshow;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class HoldLineId {
    @Column(name = "booking_ref", length = 36, columnDefinition = "CHAR(36)")
    private String bookingRef;

    @Column(name = "show_seat_id", nullable = false)
    private Long showSeatId;
}
