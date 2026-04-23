package com.kla.bip.config;

import com.kla.bip.entity.User;
import com.kla.bip.repository.UserRepository;
import com.kla.bip.service.CustomUserDetailsService;
import com.kla.bip.service.EmailService;
import com.kla.bip.service.TwoFactorService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Configuration
public class SecurityConfig {
    private final CustomUserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final TwoFactorService twoFactorService;

    @Value("${app.2fa.enabled:true}")
    private boolean twoFactorEnabled;

    public SecurityConfig(CustomUserDetailsService userDetailsService,
                          UserRepository userRepository,
                          EmailService emailService,
                          TwoFactorService twoFactorService) {
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.twoFactorService = twoFactorService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/sections/**", "/search/**", "/css/**", "/js/**", "/img/**", "/static/**", "/uploads/**").permitAll()
                        .requestMatchers("/admin/**").hasAuthority("ADMIN")
                        .requestMatchers("/editor/**").hasAnyAuthority("ADMIN", "REDAKTOR")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            String email = authentication.getName();
                            User user = userRepository.findByEmail(email)
                                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

                            if (twoFactorEnabled) {
                                String otp = twoFactorService.generateOtp(user);
                                emailService.sendOtp(user.getEmail(), otp);

                                request.getSession().setAttribute("2fa_user", user.getUsername());
                                request.getSession().setAttribute("2fa_passed", false);
                                response.sendRedirect("/2fa");
                            } else {
                                request.getSession().setAttribute("2fa_passed", true);
                                request.getSession().setAttribute("USER_LOGGED_IN", user);
                                response.sendRedirect("/");
                            }
                        })
                        .permitAll()
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/403")
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll()
                )
                .csrf(csrf -> csrf.disable())
                .httpBasic(Customizer.withDefaults());

        if (twoFactorEnabled) {
            http.addFilterBefore(new OncePerRequestFilter() {
                @Override
                protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                        throws ServletException, IOException {
                    String uri = request.getRequestURI();
                    HttpSession session = request.getSession(false);
                    Boolean passed = session != null ? (Boolean) session.getAttribute("2fa_passed") : null;

                    if ((uri.startsWith("/admin") || uri.startsWith("/editor")) && (passed == null || !passed)) {
                        response.sendRedirect("/2fa");
                        return;
                    }

                    filterChain.doFilter(request, response);
                }
            }, org.springframework.security.web.context.SecurityContextPersistenceFilter.class);
        }

        System.out.println("Security configuration loaded (2FA enabled = " + twoFactorEnabled + ")");
        return http.build();
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
