package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.Service.BmsMovieCachService;
import com.acciojobs.bookmyshow.Service.BmsMovieService;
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
    private final BmsMovieCachService cache;

    @PostMapping
    public MovieTypes.View create(@Valid @RequestBody MovieTypes.Input input) {
        MovieTypes.View movie = service.create(input);
        cache.invalidate();
        return movie;
    }

    @GetMapping("/{id}")
    public MovieTypes.View get(@PathVariable("id") long id) {

        return service.get(id);
    }

    @GetMapping
    public List<MovieTypes.View> list() {
        return cache.list();
    }
}
