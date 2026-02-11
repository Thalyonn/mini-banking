package com.htd.banking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * The type Security configuration.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    /**
     * Security filter chain security filter chain.
     *
     * @param http the http
     * @return the security filter chain
     * @throws Exception the exception
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) //only disabled for dev purposes
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers( "/css/**", "/js/**").permitAll()

                        .anyRequest().authenticated()
                ).formLogin(
                    form -> form.loginPage("/login")
                            .loginPage("/login.html") //serve the login.html
                            .loginProcessingUrl("/login") //letting spring handle the POST /login
                            .defaultSuccessUrl("/index.html", true)
                            .permitAll()

                )
                .logout(LogoutConfigurer::permitAll);
        return http.build();
    }

    /**
     * Password encoder password encoder.
     *
     * @return the password encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

