package com.tassisfernando.chamegoapi.infrastructure.web;

import com.tassisfernando.chamegoapi.infrastructure.security.PublicEndpointSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("local")
class PingMockMvcTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void pingPublicoRetorna200SemAutenticacao() throws Exception {
        mockMvc.perform(get(PublicEndpointSupport.PING_PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }
}