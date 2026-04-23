package com.kla.bip.controller;

import com.kla.bip.entity.Article;
import com.kla.bip.entity.Document;
import com.kla.bip.entity.Subsection;
import com.kla.bip.service.ArticleService;
import com.kla.bip.service.DocumentService;
import com.kla.bip.service.SubsectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class SubsectionControllerTest {

    private MockMvc mockMvc;

    private SubsectionService subsectionService;
    private ArticleService articleService;
    private DocumentService documentService;

    private SubsectionController controller;

    @BeforeEach
    void setup() {
        subsectionService = Mockito.mock(SubsectionService.class);
        articleService = Mockito.mock(ArticleService.class);
        documentService = Mockito.mock(DocumentService.class);

        controller = new SubsectionController(
                subsectionService,
                articleService,
                documentService
        );

        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("classpath:/templates/");
        viewResolver.setSuffix(".html");

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setViewResolvers(viewResolver)
                .build();
    }

    @Test
    @DisplayName("GET subsection page")
    public void testShowSubsection() throws Exception {

        Subsection subsection = new Subsection();
        subsection.setId(1L);
        subsection.setName("Test");

        when(subsectionService.findBySlug("test"))
                .thenReturn(subsection);

        mockMvc.perform(get("/sections/main/test"))
                .andExpect(status().isOk())
                .andExpect(view().name("subsection"))
                .andExpect(model().attributeExists("subsection"));
    }

    @Test
    @DisplayName("GET article in subsection - success")
    public void testShowArticleInSubsection() throws Exception {

        Article article = new Article();
        article.setId(1L);
        article.setTitle("Test Article");

        when(articleService.findById(1L))
                .thenReturn(Optional.of(article));

        mockMvc.perform(get("/sections/main/test/articles/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("article"))
                .andExpect(model().attributeExists("article"));
    }

    @Test
    @DisplayName("GET article in subsection - not found throws exception")
    public void testShowArticleNotFound() {

        when(articleService.findById(1L))
                .thenReturn(Optional.empty());

        try {
            mockMvc.perform(get("/sections/main/test/articles/1"))
                    .andReturn();
        } catch (Exception ex) {
            Throwable cause = ex.getCause();
            assertTrue(cause instanceof IllegalArgumentException);
        }
    }

    @Test
    @DisplayName("GET file download - file not found returns 404")
    public void testDownloadFileNotFound() throws Exception {

        Document doc = new Document();
        doc.setId(1L);
        doc.setFileName("file.pdf");
        doc.setFileType("application/pdf");
        doc.setStoragePath("/fake/path/file.pdf");

        when(documentService.findById(1L))
                .thenReturn(Optional.of(doc));

        mockMvc.perform(get("/sections/main/test/articles/1/files/1"))
                .andExpect(status().isNotFound());
    }
}