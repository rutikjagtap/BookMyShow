package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.Service.BmsMovieService;
import com.acciojobs.bookmyshow.entity.BmsMovie;
import com.acciojobs.bookmyshow.model.MovieTypes;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bms/movies")
@RequiredArgsConstructor
public class MoviesApi {
    private final BmsMovieService service;

    @PostMapping
    public MovieTypes.View create(@Valid @RequestBody MovieTypes.Input input) {

        return service.create(input);
    }

    @GetMapping("/{id}")
    public MovieTypes.View get(@PathVariable("id") long id) {

        return service.get(id);
    }

    @GetMapping
    public List<MovieTypes.View> list() {

        return service.list();
    }
}
