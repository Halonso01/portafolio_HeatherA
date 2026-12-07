
package portafolio_HeatherA.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private static final String[] PUBLIC_URLS = {
        "/",
        "/index",
        "/login",
        "/acceso_denegado",
        "/css/**",
        "/js/**",
        "/webjars/**",
        "/images/**",
        "/consultas/**"
    };

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                // Direcciones públicas
                .requestMatchers(PUBLIC_URLS).permitAll()

                // Categorías: solamente ADMIN
                .requestMatchers("/categoria/**").hasRole("ADMIN")

                // Productos: ADMIN y VENDEDOR
                .requestMatchers("/producto/**")
                    .hasAnyRole("ADMIN", "VENDEDOR")

                // Cualquier otra dirección requiere autenticación
                .anyRequest().authenticated()
            )

            // Inicio de sesión
            .formLogin(form -> form
                .loginPage("/login")
                .permitAll()
            )

            // Cierre de sesión
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )

            // Acceso denegado
            .exceptionHandling(exception -> exception
                .accessDeniedPage("/acceso_denegado")
            )

            // Control de sesiones
            .sessionManagement(session -> session
                .maximumSessions(1)
            );

        return http.build();
    }
}
