
package com.tutormatch.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http.authorizeHttpRequests(authorize -> {
            authorize
                    .requestMatchers(
                            "/",
                            "/login",
                            "/register",
                            "/tutors",
                            "/tutor_profile",
                            "/css/**",
                            "/images/**",
                            "/js/**"
                    ).permitAll()
                    .requestMatchers("/tutor_dashboard").hasRole("TUTOR")
                    .anyRequest().authenticated();
        });

        http.formLogin(form -> {
            form
                    .loginPage("/login")
                    .loginProcessingUrl("/login")
                    .usernameParameter("email")
                    .defaultSuccessUrl("/dashboard", false)
                    .failureUrl("/login?error")
                    .permitAll();
        });

        http.logout(logout -> {
            logout
                    .logoutSuccessUrl("/")
                    .permitAll();
        });

        return http.build();
    }
}
