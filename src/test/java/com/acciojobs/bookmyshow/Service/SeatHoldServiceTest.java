package com.acciojobs.bookmyshow.Service;

import com.acciojobs.bookmyshow.entity.BmsShowSeat;
import com.acciojobs.bookmyshow.entity.BmsShow;
import com.acciojobs.bookmyshow.entity.BmsCustomer;
import com.acciojobs.bookmyshow.entity.BmsMovie;
import com.acciojobs.bookmyshow.entity.BmsSeat;
import com.acciojobs.bookmyshow.entity.Bmstheatre;
import com.acciojobs.bookmyshow.entity.HoldBooking;
import com.acciojobs.bookmyshow.entity.HoldClaim;
import com.acciojobs.bookmyshow.entity.HoldLine;
import com.acciojobs.bookmyshow.entity.HoldLineId;
import com.acciojobs.bookmyshow.exception.BmsConflict;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.BookingConfirmed;
import com.acciojobs.bookmyshow.model.HoldTypes;
import com.acciojobs.bookmyshow.repository.*;
import org.springframework.context.ApplicationEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SeatHoldServiceTest {

    private final BmsCustomerRepository customers = mock(BmsCustomerRepository.class);
    private final BmsShowSeatRepository showSeats = mock(BmsShowSeatRepository.class);
    private final HoldBookingRepository bookings = mock(HoldBookingRepository.class);
    private final HoldingLineRepository lines = mock(HoldingLineRepository.class);
    private final HoldClaimRepository claims = mock(HoldClaimRepository.class);
    private final BmsShowSeat seat = mock(BmsShowSeat.class);
    private final BmsShow show = mock(BmsShow.class);
    private final BmsCustomer customer = mock(BmsCustomer.class);
    private final BmsMovie movie = mock(BmsMovie.class);
    private final Bmstheatre theatre = mock(Bmstheatre.class);
    private final BmsSeat physicalSeat = mock(BmsSeat.class);
    private final ApplicationEventPublisher event = mock(ApplicationEventPublisher.class);
    private SeatHoldService service;

    @BeforeEach
    void setUp() {
        service = new SeatHoldService(showSeats, bookings, lines, claims, customers, event);
        when(customers.existsById(4L)).thenReturn(true);
        when(customers.findById(4L)).thenReturn(Optional.of(customer));
        when(customer.getEmail()).thenReturn("customer@example.com");
        when(showSeats.findForUpdate(25L, 101L)).thenReturn(Optional.of(seat));
        when(seat.getId()).thenReturn(101L);
        when(seat.getShow()).thenReturn(show);
        when(seat.getPhysicalSeat()).thenReturn(physicalSeat);
        when(physicalSeat.getLabel()).thenReturn("A1");
        when(show.getId()).thenReturn(25L);
        when(show.getMovie()).thenReturn(movie);
        when(movie.getTitle()).thenReturn("Example Movie");
        when(show.getTheatre()).thenReturn(theatre);
        when(theatre.getName()).thenReturn("Example Theatre");
        when(show.getStartsAt()).thenReturn(LocalDateTime.of(2026, 12, 26, 18, 0));
        when(seat.getPriceRupees()).thenReturn(350);
        when(bookings.countFutureShows(25L)).thenReturn(1L);
        when(bookings.currentTimeMillis()).thenReturn(1_000_000L);
        when(claims.findForUpdate(101L)).thenReturn(Optional.empty());
        when(bookings.saveAndFlush(any(HoldBooking.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(lines.save(any(HoldLine.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(claims.save(any(HoldClaim.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private HoldBooking stubOwnedBooking(String ref, String state){
        HoldBooking booking = new HoldBooking(ref, 4L, 25L, state, 1_300_000L, 1_000_000L);
        HoldLine holdLine = new HoldLine(new HoldLineId(ref, 101L), 350, null, seat);
        when(bookings.existsByRefAndCustomerId(ref, 4L)).thenReturn(true);
        when(bookings.findByRef(ref)).thenReturn(Optional.of(booking));
        when(lines.findByIdRefAndBookingCustomerIdOrderByIdSeatIdAsc(ref, 4L)).thenReturn(List.of(holdLine));
        return booking;
    }

    @Test
    void createsTimedHoldForAvailableSeat() {
        HoldTypes.View result = service.hold(25L, 4L, new HoldTypes.Input(List.of(101L)));

        assertEquals(25L, result.showId());
        assertEquals(List.of(101L), result.showSeatIds());
        assertEquals(350, result.totalRupees());
        assertEquals(1_300_000L, result.expiresAt());
        verify(bookings).saveAndFlush(any(HoldBooking.class));
        ArgumentCaptor<HoldLine> holdLineCaptor = ArgumentCaptor.forClass(HoldLine.class);
        verify(lines).save(holdLineCaptor.capture());
        HoldLine savedLine = holdLineCaptor.getValue();
        assertEquals(350, savedLine.getPrice());
        assertEquals(new HoldLineId(result.ref(), 101L), savedLine.getId());
        verify(claims).save(any(HoldClaim.class));
    }

    @Test
    void rejectsSeatWithActiveClaim() {
        HoldClaim claim = mock(HoldClaim.class);
        when(claims.findForUpdate(101L)).thenReturn(Optional.of(claim));

        assertThrows(BmsConflict.class, () -> service.hold(25L, 4L, new HoldTypes.Input(List.of(101L))));
    }

    @Test
    void confirmsHeldBookingAndMakesItsSeatBooked() {
        HoldBooking booking = stubOwnedBooking("held-ref", "HELD");
        when(claims.confirmActiveClaim(101L, "held-ref")).thenReturn(1);

        HoldTypes.BookingActionView result = service.confirm("held-ref", 4L);

        assertEquals("CONFIRMED", result.state());
        assertEquals(List.of(101L), result.showseatIds());
        assertEquals("CONFIRMED", booking.getState());
        verify(claims).confirmActiveClaim(101L, "held-ref");
        ArgumentCaptor<BookingConfirmed> eventCaptor = ArgumentCaptor.forClass(BookingConfirmed.class);
        verify(event).publishEvent(eventCaptor.capture());
        assertEquals(List.of("A1"), eventCaptor.getValue().seats());
        assertEquals(350, eventCaptor.getValue().totalRupees());
    }

    @Test
    void cancelsHeldBookingAndReleasesItsClaim(){
        HoldBooking booking = stubOwnedBooking("held-ref", "HELD");

        HoldTypes.CancellationView result = service.cancel("held-ref", 4L);

        assertEquals("CANCELLED", result.state());
        assertEquals("CANCELLED", booking.getState());
        verify(claims).deleteBySeatIdAndRef(101L, "held-ref");
    }

    @Test
    void cancelsConfirmedBookingWithoutNeedingAnActiveClaim(){
        HoldBooking booking = stubOwnedBooking("confirmed-ref", "CONFIRMED");

        HoldTypes.CancellationView result = service.cancel("confirmed-ref", 4L);

        assertEquals("CANCELLED", result.state());
        assertEquals("CANCELLED", booking.getState());
        verify(claims, never()).findByRef("confirmed-ref");
        verify(claims).deleteBySeatIdAndRef(101L, "confirmed-ref");
    }

    @Test
    void rejectsCancellationAfterShowStarts(){
        HoldBooking booking = stubOwnedBooking("started-ref", "CONFIRMED");
        when(bookings.countFutureShows(25L)).thenReturn(0L);

        assertThrows(BmsConflict.class, () -> service.cancel("started-ref", 4L));

        assertEquals("CONFIRMED", booking.getState());
        verify(claims, never()).deleteBySeatIdAndRef(101L, "started-ref");
    }

    @Test
    void cancellingAlreadyCancelledBookingIsIdempotent(){
        stubOwnedBooking("cancelled-ref", "CANCELLED");

        HoldTypes.CancellationView result = service.cancel("cancelled-ref", 4L);

        assertEquals("CANCELLED", result.state());
        verify(claims, never()).deleteBySeatIdAndRef(101L, "cancelled-ref");
    }

    @Test
    void createsHoldForSeatOfRequestedShow() {
        HoldTypes.View result = service.hold(25L, 4L, new HoldTypes.Input(List.of(101L)));

        assertEquals(25L, result.showId());
        assertEquals(List.of(101L), result.showSeatIds());
    }

    @Test
    void rejectsSeatThatDoesNotBelongToRequestedShow() {
        assertThrows(BmsMissing.class, () -> service.hold(26L, 4L, new HoldTypes.Input(List.of(101L))));

        verify(bookings, never()).saveAndFlush(any(HoldBooking.class));
    }
}