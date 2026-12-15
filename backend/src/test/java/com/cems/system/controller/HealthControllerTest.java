package com.cems.system.controller;

import com.cems.system.service.HealthService;
import com.cems.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class HealthControllerTest {
    private HealthService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(HealthService.class);
        mvc = MockMvcBuilders.standaloneSetup(new HealthController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void ready() throws Exception {
        when(service.isDatabaseReady()).thenReturn(true);
        mvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data.status").value("UP"));
    }

    @Test
    void unavailable() throws Exception {
        when(service.isDatabaseReady()).thenReturn(false);
        mvc.perform(get("/api/health"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value(50301))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    void rejectsUnknownQuery() throws Exception {
        mvc.perform(get("/api/health?unknown=1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40001));
        verifyNoInteractions(service);
    }

    @Test
    void internalError() throws Exception {
        when(service.isDatabaseReady()).thenThrow(new IllegalStateException("test"));
        mvc.perform(get("/api/health"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }
}
