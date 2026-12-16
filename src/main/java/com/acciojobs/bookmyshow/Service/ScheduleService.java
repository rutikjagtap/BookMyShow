package com.acciojobs.bookmyshow.Service;

import com.acciojobs.bookmyshow.entity.BmsMovie;
import com.acciojobs.bookmyshow.entity.BmsSeat;
import com.acciojobs.bookmyshow.entity.BmsShow;
import com.acciojobs.bookmyshow.entity.BmsShowSeat;
import com.acciojobs.bookmyshow.entity.Bmstheatre;
import com.acciojobs.bookmyshow.enums.Status;
import com.acciojobs.bookmyshow.enums.SeatTier;
import com.acciojobs.bookmyshow.exception.BmsConflict;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.ShowTypes;
import com.acciojobs.bookmyshow.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional

public class ScheduleService {

    private final BmsMovieRepository movies;
    private final BmsTheaterRepository theatres;
    private final BmsTheatreSeatRepository layout;
    private final BmsShowRepository shows;
    private final BmsShowSeatRepository seatInventory;

    public ShowTypes.View schedule(ShowTypes.Input input){

        // get movie details
        BmsMovie movie = movies.findById(input.movieId())
                .orElseThrow(() -> new BmsMissing("Movie not found"));

        Bmstheatre theatre = theatres.findById(input.theatreId())
                .orElseThrow(() -> new BmsMissing("Theatre not found"));

        // validation --> starts time
        // 10:00, 14:00, 18:00 --> slots --> movie show
        LocalTime start = input.startsAt().toLocalTime();
        if(!List.of(LocalTime.of(10, 0),
                LocalTime.of(14, 0),
                LocalTime.of(18,0)).contains(start)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a supported start time");
        }

        // Get a seat layout for specific theter
        List<BmsSeat> seats = layout.findByTheatreIdOrderByLabelAsc(input.theatreId());
        if(seats.isEmpty()){
            throw new BmsConflict("Initialize seats for theatre " + input.theatreId() + " first");
        }

        // creat a show
        BmsShow show = shows.save(new BmsShow(movie, theatre, input.startsAt()));

        for (BmsSeat seat : seats){
            int price = seat.getTier() == SeatTier.STANDARD ? input.standardPrice() : input.premiumPrice();
            seatInventory.save(new BmsShowSeat(show, seat, price, Status.AVAILABLE));
        }

        return ShowTypes.View.from(show);

    }

}