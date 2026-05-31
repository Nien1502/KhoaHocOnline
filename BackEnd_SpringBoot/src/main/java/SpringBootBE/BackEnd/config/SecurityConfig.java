package SpringBootBE.BackEnd.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    private final JwtTokenService jwtTokenService;

    public SecurityConfig(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                // Public auth endpoints
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register",
                        "/api/auth/users/checklogin", "/api/auth/oauth2/google").permitAll()

                // Public catalog endpoints
                .requestMatchers(HttpMethod.GET, "/api/courses/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/categories/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/lessons/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/videos/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/reviews/course/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/assets/**").permitAll()

                // Payment callbacks must stay public for MoMo
                .requestMatchers(HttpMethod.GET, "/api/payment/momo/callback").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/payment/momo/ipn", "/api/payment/momo/callback").permitAll()

                // Admin-only endpoints
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/users/**").hasRole("ADMIN")
                .requestMatchers("/api/roles/**").hasRole("ADMIN")
                .requestMatchers("/api/permissions/**").hasRole("ADMIN")
                .requestMatchers("/api/role-permissions/**").hasRole("ADMIN")
                .requestMatchers("/api/user-roles/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/auth/users/non-admins/count").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/courses", "/api/categories", "/api/lessons").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/courses/**", "/api/categories/**", "/api/lessons/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/courses/**", "/api/categories/**", "/api/lessons/**").hasRole("ADMIN")

                // Student actions
                .requestMatchers(HttpMethod.POST, "/api/payment/momo/create").hasRole("STUDENT")
                .requestMatchers(HttpMethod.POST, "/api/reviews").hasRole("STUDENT")

                // Teacher portal (Teacher or Admin)
                .requestMatchers("/api/teacher/**").authenticated()

                // Coupon: validate = authenticated; CRUD = admin only (handled in controller)
                .requestMatchers("/api/coupons/**").authenticated()

                // Certificate download (handled in controller)
                .requestMatchers(HttpMethod.GET, "/api/enrollments/*/certificate").authenticated()

                // Authenticated owner/admin flows - ownership is validated in controllers
                .requestMatchers("/api/orders/**").authenticated()
                .requestMatchers("/api/order-details/**").authenticated()
                .requestMatchers("/api/enrollments/**").authenticated()
                .requestMatchers("/api/lesson-progress/**").authenticated()
                .requestMatchers("/api/wishlists/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/reviews/**").authenticated()

                .anyRequest().authenticated()
            )
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, authException) ->
                    response.sendError(HttpStatus.UNAUTHORIZED.value()))
                .accessDeniedHandler((request, response, accessDeniedException) ->
                    response.sendError(HttpStatus.FORBIDDEN.value()))
            )
            .addFilterBefore(new JwtAuthenticationFilter(jwtTokenService), UsernamePasswordAuthenticationFilter.class)
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5000"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
