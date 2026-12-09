package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.Service.ReadService;
import com.acciojobs.bookmyshow.model.ShowTypes;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/bms/shows")
@RequiredArgsConstructor
public class ShowReadApi {

    private final ReadService service;

    @GetMapping
    public List<ShowTypes.View> showsForMovie(@RequestParam long movieId) {

        return service.showsForMovie(movieId);
    }

    @GetMapping("/{showId}/seat")
    public ShowTypes.MapView seatsForShow(@PathVariable long showId) {

        return service.seatsForShow(showId);
    }
}