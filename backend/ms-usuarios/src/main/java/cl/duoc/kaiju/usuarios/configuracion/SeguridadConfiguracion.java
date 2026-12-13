package cl.duoc.kaiju.usuarios.configuracion;

import cl.duoc.kaiju.usuarios.seguridad.JwtFiltro;
import cl.duoc.kaiju.usuarios.seguridad.UsuarioDetallesServicio;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.DispatcherType;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SeguridadConfiguracion {

    private final JwtFiltro jwtFiltro;

    public SeguridadConfiguracion(JwtFiltro jwtFiltro) {
        this.jwtFiltro = jwtFiltro;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuracion)
            throws Exception {

        return configuracion.getAuthenticationManager();
    }

    @Bean
    public org.springframework.security.authentication.dao.DaoAuthenticationProvider
    authenticationProvider(
            UsuarioDetallesServicio usuarioDetallesServicio,
            PasswordEncoder passwordEncoder) {

        var proveedor =
                new org.springframework.security.authentication.dao.DaoAuthenticationProvider(
                        usuarioDetallesServicio
                );

        proveedor.setPasswordEncoder(passwordEncoder);

        return proveedor;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            org.springframework.security.authentication.dao.DaoAuthenticationProvider proveedor)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authenticationProvider(proveedor)
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(excepciones -> excepciones
                        .authenticationEntryPoint((request, response, excepcion) ->
                                response.sendError(
                                        HttpServletResponse.SC_UNAUTHORIZED,
                                        "Se requiere autenticación."
                                )
                        )
                        .accessDeniedHandler((request, response, excepcion) ->
                                response.sendError(
                                        HttpServletResponse.SC_FORBIDDEN,
                                        "No tienes permisos para realizar esta operación."
                                )
                        )
                )
                .headers(headers ->
                        headers.frameOptions(frame -> frame.disable())
                )
                .addFilterBefore(
                        jwtFiltro,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
