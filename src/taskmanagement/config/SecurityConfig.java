package taskmanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import taskmanagement.security.jwt.JwtAuthEntryPoint;
import taskmanagement.security.jwt.JwtAuthFilter;

@Configuration
public class SecurityConfig {
    private final JwtAuthEntryPoint unauthHandler;
    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthEntryPoint unauthHandler, JwtAuthFilter jwtAuthFilter) {
        this.unauthHandler = unauthHandler;
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .httpBasic(Customizer.withDefaults()) // enable basic HTTP authentication
                .exceptionHandling(e -> e.authenticationEntryPoint(unauthHandler))
                .authorizeHttpRequests(auth -> auth
                        // other matchers
                        .requestMatchers("/error").permitAll() // expose the /error endpoint
                        .requestMatchers("/actuator/shutdown").permitAll() // required for tests
                        .requestMatchers("/h2-console/**").permitAll() // expose H2 console

                        .requestMatchers(HttpMethod.POST, "/api/accounts").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/auth/token").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/tasks/{taskId}/assign").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/tasks/{taskId}/status").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/tasks").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/tasks").authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/tasks/{taskId}/comments").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/tasks/{taskId}/comments").authenticated()

                        .anyRequest().permitAll()
                )
                .csrf(AbstractHttpConfigurer::disable) // allow modifying requests from tests
                .sessionManagement(sessions ->
                        sessions.sessionCreationPolicy(SessionCreationPolicy.STATELESS) // no session
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception{
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
