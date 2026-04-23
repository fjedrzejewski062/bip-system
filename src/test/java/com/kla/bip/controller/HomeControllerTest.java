package com.kla.bip.controller;

import com.kla.bip.entity.HomePageContent;
import com.kla.bip.service.HomePageContentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class HomeControllerTest {

    private MockMvc mockMvc;

    private HomePageContentService homePageContentService;

    private HomeController homeController;

    @BeforeEach
    void setup() {
        homePageContentService = Mockito.mock(HomePageContentService.class);

        homeController = new HomeController(homePageContentService);

        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("classpath:/templates/");
        viewResolver.setSuffix(".html");

        mockMvc = MockMvcBuilders
                .standaloneSetup(homeController)
                .setViewResolvers(viewResolver)
                .build();
    }

    private HomePageContent mockContent() {
        HomePageContent content = new HomePageContent();
        content.setId(1L);
        content.setContent("Welcome to home page");
        content.setUpdatedAt(LocalDateTime.now());
        return content;
    }

    @Test
    @DisplayName("GET / - returns home view with content from service")
    public void testHomePageWithContent() throws Exception {

        when(homePageContentService.getContent())
                .thenReturn(Optional.of(mockContent()));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeExists("homePageContent"));
    }

    @Test
    @DisplayName("GET / - returns home view with empty content when service returns empty")
    public void testHomePageWithEmptyContent() throws Exception {

        when(homePageContentService.getContent())
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeExists("homePageContent"));
    }
}