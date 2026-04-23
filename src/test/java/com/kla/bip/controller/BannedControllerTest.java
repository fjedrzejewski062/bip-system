package com.kla.bip.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class BannedControllerTest {

    private MockMvc mockMvc;

    private BannedController bannedController;

    @BeforeEach
    void setup() {
        bannedController = new BannedController();

        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("classpath:/templates/");
        viewResolver.setSuffix(".html");

        mockMvc = MockMvcBuilders
                .standaloneSetup(bannedController)
                .setViewResolvers(viewResolver)
                .build();
    }

    @Test
    @DisplayName("GET /banned - returns banned view")
    public void testBannedPage() throws Exception {

        mockMvc.perform(get("/banned"))
                .andExpect(status().isOk())
                .andExpect(view().name("banned"));
    }
}