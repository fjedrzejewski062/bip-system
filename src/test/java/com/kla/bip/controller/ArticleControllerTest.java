package com.kla.bip.controller;

import com.kla.bip.entity.Article;
import com.kla.bip.service.ArticleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.hasProperty;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ArticleControllerTest {

    private MockMvc mockMvc;

    private ArticleService articleService;

    private ArticleController articleController;

    @BeforeEach
    void setup() {
        articleService = Mockito.mock(ArticleService.class);

        articleController = new ArticleController(articleService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(articleController)
                .build();
    }

    private Article mockArticle() {
        Article article = new Article();
        article.setId(1L);
        article.setTitle("Test Article");
        article.setContent("Some test content");
        article.setPublishedAt(LocalDateTime.now());
        return article;
    }

    @Test
    @DisplayName("GET /articles/{id} - displays article page when exists")
    public void testShowArticleSuccess() throws Exception {
        Article article = mockArticle();

        when(articleService.findById(1L))
                .thenReturn(Optional.of(article));

        mockMvc.perform(get("/articles/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("article"))
                .andExpect(model().attributeExists("article"))
                .andExpect(model().attribute("article", hasProperty("id", is(1L))))
                .andExpect(model().attribute("article", hasProperty("title", is("Test Article"))));
    }

    @Test
    @DisplayName("GET /articles/{id} - throws exception when article not found")
    public void testShowArticleNotFound() throws Exception {

        when(articleService.findById(1L))
                .thenReturn(Optional.empty());

        try {
            mockMvc.perform(get("/articles/1"))
                    .andReturn();
        } catch (Exception ex) {
            Throwable cause = ex.getCause();

            assertTrue(cause instanceof IllegalArgumentException);
            assertEquals("Nie znaleziono artykułu", cause.getMessage());
        }
    }
}