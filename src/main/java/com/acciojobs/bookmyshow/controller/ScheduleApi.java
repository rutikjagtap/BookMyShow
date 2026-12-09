package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.Service.ScheduleService;
import com.acciojobs.bookmyshow.model.ShowTypes;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bms/schedule")
@RequiredArgsConstructor
public class ScheduleApi {
    private final ScheduleService schedule;

    @PostMapping
    public ShowTypes.View schedule(@Valid @RequestBody ShowTypes.Input input) {
        return schedule.schedule(input);
    }
}
