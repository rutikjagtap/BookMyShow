package com.acciojobs.bookmyshow.Security;

import com.acciojobs.bookmyshow.Service.LayoutService;
import com.acciojobs.bookmyshow.controller.LayoutApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = LayoutApi.class, properties = "BMS_JWT_SECRET_BASE64=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
@Import({BmsSecurity.class, ServletWebSecurityAutoConfiguration.class})
class LayoutAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LayoutService layoutService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void adminCanInitializeTheatreLayout() throws Exception {
        when(jwtDecoder.decode("admin-token")).thenReturn(jwt("admin-token", "ADMIN"));
        when(layoutService.initialize(5L)).thenReturn(List.of());

        mockMvc.perform(post("/bms/seats/5/layout").header("Authorization", "Bearer admin-token"))
                .andExpect(status().isOk());

        verify(layoutService).initialize(5L);
    }

    @Test
    void customerCannotInitializeTheatreLayout() throws Exception {
        when(jwtDecoder.decode("customer-token")).thenReturn(jwt("customer-token", "CUSTOMER"));

        mockMvc.perform(post("/bms/seats/5/layout").header("Authorization", "Bearer customer-token"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(layoutService);
    }

    private Jwt jwt(String token, String role) {
        Instant now = Instant.now();
        return Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .issuer("bookmyshow")
                .subject("42")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(600))
                .claim("roles", List.of(role))
                .build();
    }
}