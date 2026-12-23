package com.acciojobs.bookmyshow.Service;

import com.acciojobs.bookmyshow.model.MovieTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BmsMovieCachServiceTest {

    private static final String KEY = "bms:movie:all";

    private final StringRedisTemplate redis = mock(StringRedisTemplate.class);
    private final ValueOperations<String, String> values = mock(ValueOperations.class);
    private final BmsMovieService movies = mock(BmsMovieService.class);
    private final JsonMapper json = JsonMapper.builder().build();
    private BmsMovieCachService service;

    @BeforeEach
    void setUp() {
        when(redis.opsForValue()).thenReturn(values);
        service = new BmsMovieCachService(redis, json, movies);
    }

    @Test
    void returnsCachedCatalogueWithoutQueryingMovies() throws Exception {
        List<MovieTypes.View> expected = List.of(new MovieTypes.View(1L, "Example", 120));
        when(values.get(KEY)).thenReturn(json.writeValueAsString(expected));

        assertEquals(expected, service.list());
        verify(movies, never()).list();
    }

    @Test
    void loadsAndCachesCatalogueOnCacheMiss() {
        List<MovieTypes.View> expected = List.of(new MovieTypes.View(1L, "Example", 120));
        when(values.get(KEY)).thenReturn(null);
        when(movies.list()).thenReturn(expected);

        assertEquals(expected, service.list());
        verify(values).set(eq(KEY), anyString(), eq(Duration.ofSeconds(60)));
    }

    @Test
    void invalidatesCatalogue() {
        service.invalidate();

        verify(redis).delete(KEY);
    }
}