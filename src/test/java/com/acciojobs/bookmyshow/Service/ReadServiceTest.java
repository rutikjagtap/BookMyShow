package com.acciojobs.bookmyshow.Service;

import com.acciojobs.bookmyshow.entity.BmsMovie;
import com.acciojobs.bookmyshow.entity.BmsSeat;
import com.acciojobs.bookmyshow.entity.BmsShow;
import com.acciojobs.bookmyshow.entity.BmsShowSeat;
import com.acciojobs.bookmyshow.entity.Bmstheatre;
import com.acciojobs.bookmyshow.enums.SeatTier;
import com.acciojobs.bookmyshow.enums.Status;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.ShowTypes;
import com.acciojobs.bookmyshow.repository.BmsMovieRepository;
import com.acciojobs.bookmyshow.repository.BmsShowRepository;
import com.acciojobs.bookmyshow.repository.BmsShowSeatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReadServiceTest {

    private final BmsMovieRepository movies = mock(BmsMovieRepository.class);
    private final BmsShowRepository shows = mock(BmsShowRepository.class);
    private final BmsShowSeatRepository showSeats = mock(BmsShowSeatRepository.class);
    private ReadService service;

    @BeforeEach
    void setUp() {
        service = new ReadService(movies, shows, showSeats);
    }

    @Test
    void listsMovieShowsWithMovieAndTheatreDetails() {
        BmsShow show = mock(BmsShow.class);
        BmsMovie movie = mock(BmsMovie.class);
        Bmstheatre theatre = mock(Bmstheatre.class);
        LocalDateTime startsAt = LocalDateTime.of(2026, 12, 1, 10, 0);

        when(movies.existsById(15L)).thenReturn(true);
        when(shows.findByMovieIdOrderByStartsAtAscIdAsc(15L)).thenReturn(List.of(show));
        when(show.getId()).thenReturn(25L);
        when(show.getMovie()).thenReturn(movie);
        when(movie.getId()).thenReturn(15L);
        when(movie.getTitle()).thenReturn("Example Movie");
        when(show.getTheatre()).thenReturn(theatre);
        when(theatre.getId()).thenReturn(35L);
        when(theatre.getName()).thenReturn("Central Theatre");
        when(show.getStartsAt()).thenReturn(startsAt);

        List<ShowTypes.View> result = service.showsForMovie(15L);

        assertEquals(1, result.size());
        assertEquals(new ShowTypes.View(25L, 15L, "Example Movie", 35L, "Central Theatre", startsAt), result.getFirst());
    }

    @Test
    void mapsShowSeatsAndCountsOnlyAvailableSeats() {
        BmsSeat availableSeat = mock(BmsSeat.class);
        BmsSeat bookedSeat = mock(BmsSeat.class);
        BmsShowSeat available = mock(BmsShowSeat.class);
        BmsShowSeat booked = mock(BmsShowSeat.class);

        when(shows.existsById(25L)).thenReturn(true);
        when(showSeats.findByShowIdOrderByPhysicalSeatLabelAsc(25L)).thenReturn(List.of(available, booked));
        when(available.getId()).thenReturn(101L);
        when(available.getPhysicalSeat()).thenReturn(availableSeat);
        when(availableSeat.getId()).thenReturn(1L);
        when(availableSeat.getLabel()).thenReturn("A1");
        when(availableSeat.getTier()).thenReturn(SeatTier.STANDARD);
        when(available.getPriceRupees()).thenReturn(250);
        when(available.getStatus()).thenReturn(Status.AVAILABLE);
        when(booked.getId()).thenReturn(102L);
        when(booked.getPhysicalSeat()).thenReturn(bookedSeat);
        when(bookedSeat.getId()).thenReturn(2L);
        when(bookedSeat.getLabel()).thenReturn("A2");
        when(bookedSeat.getTier()).thenReturn(SeatTier.PREMIUM);
        when(booked.getPriceRupees()).thenReturn(400);
        when(booked.getStatus()).thenReturn(Status.BOOKED);

        ShowTypes.MapView result = service.seatsForShow(25L);

        assertEquals(25L, result.showId());
        assertEquals(1, result.availableCount());
        assertEquals(List.of(
                new ShowTypes.Seat(101L, 1L, "A1", SeatTier.STANDARD, 250, Status.AVAILABLE),
                new ShowTypes.Seat(102L, 2L, "A2", SeatTier.PREMIUM, 400, Status.BOOKED)), result.seats());
    }

    @Test
    void rejectsUnknownShowWhenReadingSeats() {
        when(shows.existsById(99L)).thenReturn(false);

        assertThrows(BmsMissing.class, () -> service.seatsForShow(99L));
    }
}