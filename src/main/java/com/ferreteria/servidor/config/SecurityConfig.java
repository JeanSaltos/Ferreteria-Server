package com.ferreteria.servidor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Define los usuarios y contraseñas.
     * Para RNF6 "Seguridad básica", un usuario en memoria es suficiente.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails admin = User.withDefaultPasswordEncoder()
                .username("admin")
                .password("12345")
                // ¡Asegúrate de que tenga AMBOS roles!
                .roles("ADMIN", "USER")
                .build();

        UserDetails user = User.withDefaultPasswordEncoder()
                .username("user")
                .password("password")
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }

    /**
     * Configura las reglas de acceso (el "acceso restringido").
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/ws/**")
                )

                .authorizeHttpRequests(authorize -> authorize
                        // 1. Permisos del SOAP (Público)
                        .requestMatchers("/ws/**").permitAll()

                        // 2. Permisos de ADMIN (Acciones CUD)
                        .requestMatchers("/articulos/nuevo", "/articulos/editar/**", "/articulos/guardar", "/articulos/eliminar/**")
                        .hasRole("ADMIN")

                        // 3. Permisos de LECTURA (Usuario y Admin)
                        .requestMatchers("/articulos").hasAnyRole("ADMIN", "USER")

                        // 4. Todas las demás peticiones requieren login
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .permitAll()
                        .defaultSuccessUrl("/articulos", true)
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}