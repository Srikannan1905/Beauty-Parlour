package com.example.beauty.config;

import com.example.beauty.repository.UserRepository;
import com.example.beauty.security.JwtAuthenticationEntryPoint;
import com.example.beauty.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

	private final UserRepository userRepository;
	private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

	public SecurityConfig(UserRepository userRepository,
	                     JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint) {
		this.userRepository = userRepository;
		this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
	}

	@Bean
	public UserDetailsService userDetailsService() {
		return username -> userRepository.findByUsername(username)
				.map(u -> org.springframework.security.core.userdetails.User.withUsername(u.getUsername())
						.password(u.getPasswordHash()).roles(u.getRole().name().replace("ROLE_", "")).build())
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
		return authConfig.getAuthenticationManager();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
		http
			.cors(cors -> cors.disable())
			// CSRF is disabled for stateless JWT authentication on REST API endpoints
			// Form-based endpoints could enable CSRF if needed by configuring ignoringRequestMatchers
			.csrf(csrf -> csrf.disable())
			.exceptionHandling(exception -> exception.authenticationEntryPoint(jwtAuthenticationEntryPoint))
			// Use IF_REQUIRED to support both JWT (stateless) and form-based (stateful) authentication
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
			.authorizeHttpRequests(auth -> auth
				// Public static resources - must be first
				.requestMatchers("/css/**", "/js/**", "/images/**", "/static/**").permitAll()
				// Public pages
				.requestMatchers("/", "/index", "/home").permitAll()
				.requestMatchers("/services", "/services/**").permitAll()
				.requestMatchers("/register", "/login", "/error").permitAll()
				// Public API endpoints
				.requestMatchers("/api/auth/**").permitAll()
				.requestMatchers("/api/offers", "/api/offers/{id}").permitAll()
				// H2 console
				.requestMatchers("/h2-console/**").permitAll()
				// Swagger/OpenAPI endpoints
				.requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
				// Actuator health endpoints (public for load balancer health checks)
				.requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info").permitAll()
				// Other actuator endpoints require admin
				.requestMatchers("/actuator/**").hasRole("ADMIN")
				// Admin endpoints
				.requestMatchers("/admin/**", "/api/dashboard/**").hasRole("ADMIN")
				// Staff endpoints
				.requestMatchers("/staff/**").hasAnyRole("ADMIN", "STYLIST")
				// All other requests need authentication
				.anyRequest().authenticated()
			)
			// Form login for web UI
			.formLogin(form -> form
				.loginPage("/login")
				.defaultSuccessUrl("/", true)
				.permitAll()
			)
			.logout(logout -> logout
				.logoutSuccessUrl("/login?logout")
				.permitAll()
			)
			// For H2 console
			.headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()));

		// Add JWT filter before UsernamePasswordAuthenticationFilter
		// This allows JWT authentication for API requests while preserving form-based auth for web UI
		http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
}
