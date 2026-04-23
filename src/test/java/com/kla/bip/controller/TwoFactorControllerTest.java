package com.kla.bip.controller;

import com.kla.bip.entity.User;
import com.kla.bip.repository.UserRepository;
import com.kla.bip.service.TwoFactorService;
import com.kla.bip.service.EmailService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class TwoFactorControllerTest {

    private MockMvc mockMvc;

    private TwoFactorService twoFactorService;
    private EmailService emailService;
    private UserRepository userRepository;

    private TwoFactorController controller;

    @BeforeEach
    void setup() {

        twoFactorService = Mockito.mock(TwoFactorService.class);
        emailService = Mockito.mock(EmailService.class);
        userRepository = Mockito.mock(UserRepository.class);

        controller = new TwoFactorController();

        inject(controller, "twoFactorService", twoFactorService);
        inject(controller, "emailService", emailService);
        inject(controller, "userRepository", userRepository);
        inject(controller, "twoFactorEnabled", true);

        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("classpath:/templates/");
        viewResolver.setSuffix(".html");

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setViewResolvers(viewResolver)
                .build();
    }

    private void inject(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("GET /2fa - returns 2fa page when enabled")
    public void testShow2faPage() throws Exception {

        mockMvc.perform(get("/2fa"))
                .andExpect(status().isOk())
                .andExpect(view().name("2fa"));
    }

    @Test
    @DisplayName("POST /2fa - valid OTP redirects to home")
    public void testVerifyOtpSuccess() throws Exception {

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(user));

        when(twoFactorService.validateOtp(eq(user), eq("123456")))
                .thenReturn(true);

        mockMvc.perform(post("/2fa")
                        .param("otp", "123456")
                        .sessionAttr("2fa_user", "testuser"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(twoFactorService).deleteOtp(user);
    }

    @Test
    @DisplayName("POST /2fa - invalid OTP returns 2fa page with error")
    public void testVerifyOtpFail() throws Exception {

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(user));

        when(twoFactorService.validateOtp(any(), eq("000000")))
                .thenReturn(false);

        mockMvc.perform(post("/2fa")
                        .param("otp", "000000")
                        .sessionAttr("2fa_user", "testuser"))
                .andExpect(status().isOk())
                .andExpect(view().name("2fa"))
                .andExpect(model().attributeExists("error"));
    }
}