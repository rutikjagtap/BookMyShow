package com.acciojobs.bookmyshow.model;

import com.acciojobs.bookmyshow.entity.BmsMovie;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class MovieTypes {
    public record Input(@NotBlank @Size String title, @NotNull @Positive Integer durationMinutes){

    };
    public record  View(Long id, String title, Integer durationMinutes){
        public static View from(BmsMovie movie){
            return new View(movie.getId(),movie.getTitle(),movie.getDurationMinutes());
        }
    }
}
