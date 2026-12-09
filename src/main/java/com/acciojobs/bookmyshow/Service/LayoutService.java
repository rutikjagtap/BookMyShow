package com.acciojobs.bookmyshow.Service;

import com.acciojobs.bookmyshow.entity.BmsSeat;
import com.acciojobs.bookmyshow.entity.Bmstheatre;
import com.acciojobs.bookmyshow.enums.SeatTier;
import com.acciojobs.bookmyshow.exception.BmsConflict;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.LayoutSeatView;
import com.acciojobs.bookmyshow.repository.BmsTheaterRepository;
import com.acciojobs.bookmyshow.repository.BmsTheatreSeatRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LayoutService {
    private final BmsTheaterRepository theatres;
    private final BmsTheatreSeatRepository seats;

    public List<LayoutSeatView> initialize(long theatreId) {
        Bmstheatre theater = theatres.findById(theatreId).orElseThrow(()-> new BmsMissing("Theatre not found!"));
        if(!seats.findByTheatreIdOrderByLabelAsc(theatreId).isEmpty()) {
            throw new BmsConflict("Layout seats already exist!");
        }
        List<BmsSeat> layout = new ArrayList<>();
        for(String row : List.of("A","B","C","D")){
            SeatTier tier = (row.equals("A") || row.equals("B")) ? SeatTier.STANDARD : SeatTier.PREMIUM;
            for(int number = 1;number<=8;number++){
                layout.add(new BmsSeat(row + number, tier, theater));
            }
        }
        return seats.saveAll(layout).stream().map(LayoutSeatView::from).toList();
    }
}
