package com.acciojobs.bookmyshow.Service;

import com.acciojobs.bookmyshow.entity.Bmstheatre;
import com.acciojobs.bookmyshow.enums.SeatTier;
import com.acciojobs.bookmyshow.repository.BmsTheaterRepository;
import com.acciojobs.bookmyshow.repository.BmsTheatreSeatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LayoutServiceTest {

    private final BmsTheaterRepository theatres = mock(BmsTheaterRepository.class);
    private final BmsTheatreSeatRepository seats = mock(BmsTheatreSeatRepository.class);
    private LayoutService service;

    @BeforeEach
    void setUp() {
        service = new LayoutService(theatres, seats);
        when(theatres.findById(7L)).thenReturn(Optional.of(mock(Bmstheatre.class)));
        when(seats.findByTheatreIdOrderByLabelAsc(7L)).thenReturn(List.of());
        when(seats.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void persistsTheGeneratedLayoutAndReturnsItsSeats() {
        var result = service.initialize(7L);

        verify(seats).saveAll(anyList());
        assertEquals(32, result.size());
        assertEquals("A1", result.getFirst().label());
        assertEquals(SeatTier.STANDARD, result.getFirst().teir());
        assertEquals("D8", result.getLast().label());
        assertEquals(SeatTier.PREMIUM, result.getLast().teir());
    }
}