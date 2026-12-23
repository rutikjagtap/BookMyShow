package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.Service.SeatHoldService;
import com.acciojobs.bookmyshow.model.HoldTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingActionApiTest {

    private final SeatHoldService service = mock(SeatHoldService.class);
    private final BookingActionApi api = new BookingActionApi(service);
    private final Jwt user = mock(Jwt.class);

    @BeforeEach
    void setUp() {
        when(user.getSubject()).thenReturn("42");
    }

    @Test
    void listsBookingsForAuthenticatedCustomer() {
        List<HoldTypes.BookingListItem> bookings = List.of(
                new HoldTypes.BookingListItem("ref", 7L, "HELD", 1_000L));
        when(service.listBookings(42L)).thenReturn(bookings);

        assertEquals(bookings, api.listBookings(user));
        verify(service).listBookings(42L);
    }

    @Test
    void loadsDetailsForAuthenticatedCustomer() {
        HoldTypes.BookingView booking = new HoldTypes.BookingView("ref", 7L, "HELD", 2_000L, List.of(), 0L);
        when(service.details("ref", 42L)).thenReturn(booking);

        assertEquals(booking, api.details("ref", user));
        verify(service).details("ref", 42L);
    }

    @Test
    void confirmsBookingForAuthenticatedCustomer() {
        HoldTypes.BookingActionView result = new HoldTypes.BookingActionView("ref", List.of(12L), "CONFIRMED");
        when(service.confirm("ref", 42L)).thenReturn(result);

        assertEquals(result, api.confirm("ref", user));
        verify(service).confirm("ref", 42L);
    }

    @Test
    void cancelsBookingForAuthenticatedCustomer() {
        HoldTypes.CancellationView result = new HoldTypes.CancellationView("ref", "CANCELLED");
        when(service.cancel("ref", 42L)).thenReturn(result);

        assertEquals(result, api.cancel("ref", user));
        verify(service).cancel("ref", 42L);
    }
}