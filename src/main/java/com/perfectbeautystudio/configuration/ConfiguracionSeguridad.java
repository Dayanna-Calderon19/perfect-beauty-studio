package com.perfectbeautystudio.configuration;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(PropiedadesSupabase.class)
public class ConfiguracionSeguridad {

    @Bean
    public SecurityFilterChain cadenaFiltrosSeguridad(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/",
                    "/iniciar-sesion",
                    "/registro",
                    "/cerrar-sesion",
                    "/css/**",
                    "/js/**",
                    "/img/**",
                    "/favicon.ico"
                ).permitAll()
                .requestMatchers(HttpMethod.GET, "/api/servicios", "/api/disponibilidad", "/api/disponibilidad/**").permitAll()
                .requestMatchers("/reservar", "/mis-citas", "/mis-citas/**", "/mi-perfil", "/mi-perfil/**", "/api/mis-citas", "/api/mis-citas/**", "/api/perfil/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/citas").authenticated()
                .requestMatchers(
                    "/admin/**",
                    "/api/citas/**",
                    "/api/servicios/**",
                    "/api/stats",
                    "/api/clientes",
                    "/api/clientes/**",
                    "/api/bloqueos/**",
                    "/api/reportes/**"
                ).hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .logout(logout -> logout.disable())
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    if (request.getRequestURI().startsWith("/api/")) {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"error\":\"Debes iniciar sesión para realizar esta acción.\"}");
                    } else {
                        response.sendRedirect("/iniciar-sesion?requerido=true");
                    }
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    if (request.getRequestURI().startsWith("/api/")) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"error\":\"No tienes permisos suficientes para esta operación.\"}");
                    } else {
                        response.sendRedirect("/?accesoDenegado=true");
                    }
                })
            );

        return http.build();
    }
}
