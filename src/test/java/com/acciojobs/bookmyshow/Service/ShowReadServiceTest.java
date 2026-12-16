package com.acciojobs.bookmyshow.Service;

import com.acciojobs.bookmyshow.entity.BmsSeat;
import com.acciojobs.bookmyshow.entity.BmsShowSeat;
import com.acciojobs.bookmyshow.entity.HoldClaim;
import com.acciojobs.bookmyshow.enums.SeatTier;
import com.acciojobs.bookmyshow.enums.Status;
import com.acciojobs.bookmyshow.model.ShowTypes;
import com.acciojobs.bookmyshow.repository.BmsMovieRepository;
import com.acciojobs.bookmyshow.repository.BmsShowRepository;
import com.acciojobs.bookmyshow.repository.BmsShowSeatRepository;
import com.acciojobs.bookmyshow.repository.HoldBookingRepository;
import com.acciojobs.bookmyshow.repository.HoldClaimRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ShowReadServiceTest {

    private final BmsMovieRepository movies = mock(BmsMovieRepository.class);
    private final BmsShowRepository shows = mock(BmsShowRepository.class);
    private final BmsShowSeatRepository seatInventory = mock(BmsShowSeatRepository.class);
    private final HoldClaimRepository claims = mock(HoldClaimRepository.class);
    private final HoldBookingRepository bookings = mock(HoldBookingRepository.class);
    private ShowReadService service;

    @BeforeEach
    void setUp() {
        service = new ShowReadService(movies, shows, seatInventory, claims, bookings);
    }

    @Test
    void mapsClaimStatusesAndCountsOnlyAvailableSeats() {
        List<BmsShowSeat> seats = List.of(
                showSeat(101L, "A1"),
                showSeat(102L, "A2"),
                showSeat(103L, "A3"),
                showSeat(104L, "A4"));
        HoldClaim bookedClaim = mock(HoldClaim.class);
        when(bookedClaim.getSeatId()).thenReturn(103L);
        when(bookedClaim.getDeadline()).thenReturn(null);
        when(shows.existsById(25L)).thenReturn(true);
        when(seatInventory.findByShowIdOrderByPhysicalSeatLabelAsc(25L)).thenReturn(seats);
        when(claims.findBySeatIdIn(List.of(101L, 102L, 103L, 104L))).thenReturn(List.of(
                new HoldClaim(102L, "active-hold", 1_100_000L),
                bookedClaim,
                new HoldClaim(104L, "expired-hold", 900_000L)));
        when(bookings.currentTimeMillis()).thenReturn(1_000_000L);
        when(seatInventory.countAvailable(25L)).thenReturn(4L);

        ShowTypes.MapView result = service.seatMap(25L);

        assertEquals(2L, result.availableCount());
        assertEquals(List.of(Status.AVAILABLE, Status.HELD, Status.BOOKED, Status.AVAILABLE),
                result.seats().stream().map(ShowTypes.Seat::status).toList());
    }

    private BmsShowSeat showSeat(long id, String label) {
        BmsShowSeat seat = mock(BmsShowSeat.class);
        BmsSeat physicalSeat = mock(BmsSeat.class);
        when(seat.getId()).thenReturn(id);
        when(seat.getPhysicalSeat()).thenReturn(physicalSeat);
        when(physicalSeat.getId()).thenReturn(id + 1000);
        when(physicalSeat.getLabel()).thenReturn(label);
        when(physicalSeat.getTier()).thenReturn(SeatTier.STANDARD);
        when(seat.getPriceRupees()).thenReturn(300);
        return seat;
    }
}