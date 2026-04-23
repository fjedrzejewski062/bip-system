package com.kla.bip.controller;

import com.kla.bip.entity.Article;
import com.kla.bip.entity.Subsection;
import com.kla.bip.service.ArticleService;
import com.kla.bip.service.SubsectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class SearchControllerTest {

    private MockMvc mockMvc;

    private ArticleService articleService;
    private SubsectionService subsectionService;

    private SearchController searchController;

    @BeforeEach
    void setup() {
        articleService = Mockito.mock(ArticleService.class);
        subsectionService = Mockito.mock(SubsectionService.class);

        searchController = new SearchController(articleService, subsectionService);

        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("classpath:/templates/");
        viewResolver.setSuffix(".html");

        mockMvc = MockMvcBuilders
                .standaloneSetup(searchController)
                .setViewResolvers(viewResolver)
                .build();
    }

    private List<Article> mockArticles() {
        Article a1 = new Article();
        a1.setId(1L);
        a1.setTitle("Spring Boot Guide");

        return Arrays.asList(a1);
    }

    private List<Subsection> mockSubsections() {
        Subsection s1 = new Subsection();
        s1.setId(1L);
        s1.setName("Java");

        return Arrays.asList(s1);
    }

    @Test
    @DisplayName("GET /search - returns search results")
    public void testSearch() throws Exception {

        when(articleService.searchPublishedVisibleArticles("spring"))
                .thenReturn(mockArticles());

        when(subsectionService.searchByName("spring"))
                .thenReturn(mockSubsections());

        mockMvc.perform(get("/search")
                        .param("query", "spring"))
                .andExpect(status().isOk())
                .andExpect(view().name("search"))
                .andExpect(model().attributeExists("query"))
                .andExpect(model().attributeExists("articles"))
                .andExpect(model().attributeExists("subsections"));
    }
}