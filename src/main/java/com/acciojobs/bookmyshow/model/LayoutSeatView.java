package com.acciojobs.bookmyshow.model;

import com.acciojobs.bookmyshow.entity.BmsSeat;
import com.acciojobs.bookmyshow.enums.SeatTier;

public record LayoutSeatView(Long id, String label, SeatTier teir) {
    public static LayoutSeatView from(BmsSeat theatreSeat) {
        return new LayoutSeatView(theatreSeat.getId(), theatreSeat.getLabel(), theatreSeat.getTier());
    }
}
