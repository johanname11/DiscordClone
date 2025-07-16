package org.messagingApp;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
/**
 * Security configuration defining HTTP security, form login, and password encoding.
 */
@Configuration
public class SecurityConfig {

    /**
     * Configures security filter chain, disabling CSRF and setting URL permissions.
     *
     * @param http security builder
     * @param userDetailsService service to load user details
     * @return configured SecurityFilterChain
     * @throws Exception on configuration errors
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            UserDetailsService userDetailsService
    ) throws Exception {
        http
                // CSRF deaktivieren
                .csrf(csrf -> csrf.disable())

                // URL-Permissions
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/register", "/login", "/css/**", "/js/**")
                        .permitAll()
                        .anyRequest()
                        .authenticated()
                )

                // UserDetailsService registrieren
                .userDetailsService(userDetailsService)

                // Form-Login konfigurieren
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/")
                        .permitAll()
                )

                // Logout erlauben
                .logout(logout -> logout.permitAll())
        ;

        return http.build();
    }

    /**
     * Provides BCrypt-based password encoder.
     *
     * @return PasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Exposes the default AuthenticationManager using provided configuration.
     *
     * @param authConfig authentication configuration
     * @return AuthenticationManager instance
     * @throws Exception on error
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig
    ) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}

