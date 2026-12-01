package com.TrabajoFinal.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.web.SecurityFilterChain;
//para el bloqueo de cuentas
import org.springframework.beans.factory.annotation.Autowired;

@Configuration
public class SecurityConfig {

    //para el bloqueo de cuentas
    @Autowired
    private LoginFailureHandler loginFailureHandler;
    //para el conteo de intentos 
    @Autowired
    private LoginSuccessHandler loginSuccessHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/login",
                                "/recuperar",
                                "/recuperar/**",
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
                        .hasAnyRole("SUPERVISOR", "ADMIN")
                        .requestMatchers("/cliente/**")
                        .hasRole("USUARIO")
                        .anyRequest()
                        .authenticated()
                )
                //bloqueo de cuentas

                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(loginSuccessHandler)
                        .failureHandler(loginFailureHandler)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {

        DelegatingPasswordEncoder codificador
                = (DelegatingPasswordEncoder) PasswordEncoderFactories
                        .createDelegatingPasswordEncoder();

        codificador.setDefaultPasswordEncoderForMatches(
                NoOpPasswordEncoder.getInstance());

        return codificador;
    }

}
