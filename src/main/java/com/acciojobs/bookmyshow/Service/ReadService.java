package com.acciojobs.bookmyshow.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.acciojobs.bookmyshow.entity.BmsShowSeat;
import com.acciojobs.bookmyshow.enums.Status;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.ShowTypes;
import com.acciojobs.bookmyshow.repository.BmsMovieRepository;
import com.acciojobs.bookmyshow.repository.BmsShowRepository;
import com.acciojobs.bookmyshow.repository.BmsShowSeatRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReadService {

    private final BmsMovieRepository movies;
    private final BmsShowRepository shows;
    private final BmsShowSeatRepository showSeats;

    public List<ShowTypes.View> showsForMovie(long movieId) {
        if (!movies.existsById(movieId)) {
            throw new BmsMissing("Movie not found!");
        }
        return shows.findByMovieIdOrderByStartsAtAscIdAsc(movieId).stream()
                .map(ShowTypes.View::from)
                .toList();
    }

    public ShowTypes.MapView seatsForShow(long showId) {
        if (!shows.existsById(showId)) {
            throw new BmsMissing("Show not found!");
        }
        List<BmsShowSeat> seats = showSeats.findByShowIdOrderByPhysicalSeatLabelAsc(showId);
        List<ShowTypes.Seat> seatViews = seats.stream()
                .map(seat -> new ShowTypes.Seat(
                        seat.getId(),
                        seat.getPhysicalSeat().getId(),
                        seat.getPhysicalSeat().getLabel(),
                        seat.getPhysicalSeat().getTier(),
                        seat.getPriceRupees(),
                        seat.getStatus()))
                .toList();
        long availableCount = seats.stream()
                .filter(seat -> seat.getStatus() == Status.AVAILABLE)
                .count();
        return new ShowTypes.MapView(showId, availableCount, seatViews);
    }
}
