package com.TrabajoFinal.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                        "/",
                        "/login",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/webjars/**"
                )
                .permitAll()

                .requestMatchers("/admin/**")
                .hasRole("ADMIN")

                .requestMatchers("/tecnico/**")
                .hasRole("TECNICO")

                .requestMatchers("/supervisor/**")
                .hasRole("SUPERVISOR")

                .requestMatchers("/cliente/**")
                .hasRole("USUARIO")

                .anyRequest()
                .authenticated()
            )

            .formLogin(form -> form

                .loginPage("/login")

                .defaultSuccessUrl("/redirect", true)

                .permitAll()
            )

            .logout(logout -> logout

                .logoutSuccessUrl("/login")
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {

        DelegatingPasswordEncoder codificador =
                (DelegatingPasswordEncoder)
                PasswordEncoderFactories
                        .createDelegatingPasswordEncoder();

        codificador.setDefaultPasswordEncoderForMatches(
                NoOpPasswordEncoder.getInstance());

        return codificador;
    }

}
