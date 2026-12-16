package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.Service.LayoutService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class LayoutApiTest {

    @Test
    void initializesSeatsThroughCurrentAndPreviousSetupRoutes() throws Exception {
        LayoutService service = mock(LayoutService.class);
        when(service.initialize(7L)).thenReturn(List.of());
        MockMvc mvc = standaloneSetup(new LayoutApi(service)).build();

        for (String route : List.of("/bms/seats/7/layout", "/bms/theatres/7/layout", "/bms/theatre/7/layout")) {
            mvc.perform(post(route)).andExpect(status().isOk());
        }

        verify(service, times(3)).initialize(7L);
    }
}