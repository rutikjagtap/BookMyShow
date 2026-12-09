package com.acciojobs.bookmyshow.Service;

import com.acciojobs.bookmyshow.entity.Bmstheatre;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.TheatreTypes;
import com.acciojobs.bookmyshow.repository.BmsTheaterRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class TheatreService {

    private final BmsTheaterRepository repository;

    public TheatreTypes.View create(TheatreTypes.Input input){
        Bmstheatre theatre = new Bmstheatre(input.name().strip(),
                input.city().strip());

        return TheatreTypes.View.from(repository.save(theatre));
    }

    public TheatreTypes.View get(long id){
        return TheatreTypes.View.from(repository.findById(id)
                .orElseThrow(() -> new BmsMissing("Theatre not found!")));
    }
}