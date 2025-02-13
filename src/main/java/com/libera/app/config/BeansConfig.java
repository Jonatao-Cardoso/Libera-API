package com.libera.app.config;

import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import com.libera.app.user.User;
import com.libera.app.user.UserRepository;
import com.libera.app.user.roles.UserRole;
import com.libera.app.user.roles.UserRoleRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class BeansConfig {

	private final UserDetailsService userDetailsService;

	@Bean
	public CommandLineRunner commandLineRunner(UserRoleRepository roleRepository, UserRepository userRepository,
			PasswordEncoder passwordEncoder) {
		return args -> {
			if (roleRepository.findAll().isEmpty()) {
				roleRepository.saveAll(Arrays.asList(UserRole.builder().name("ROOT").build(),
						UserRole.builder().name("ADMIN").build(),
						UserRole.builder().name("USER").build()));
			}

			if (userRepository.findAll().isEmpty()) {
				userRepository.save(User.builder().fullname("Mauro Paulo Mateus").telemovel("936816520")
						.email("admin@gmail.com").password(passwordEncoder.encode("firewall"))
						.roles(Arrays.asList(roleRepository.findByName("ROOT").get())).build());
			}
		};
	}

	@Bean
	public AuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider daoProvider = new DaoAuthenticationProvider();
		daoProvider.setUserDetailsService(userDetailsService);
		daoProvider.setPasswordEncoder(passwordEnconder());
		return daoProvider;
	}

	@Bean
	public PasswordEncoder passwordEnconder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	@Bean
	public CorsFilter corsFilter() {
		final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		final CorsConfiguration config = new CorsConfiguration();
		config.setAllowCredentials(true);
		config.setAllowedOrigins(Arrays.asList("http://localhost:5173", "https://contabilidade.fiinika.com"));
		config.setAllowedHeaders(Arrays.asList(
				HttpHeaders.ORIGIN,
				HttpHeaders.ACCEPT,
				HttpHeaders.AUTHORIZATION,
				HttpHeaders.CONTENT_TYPE));
		config.setAllowedMethods(Arrays.asList(
				"GET",
				"PUT",
				"PATCH",
				"DELETE",
				"POST"));
		source.registerCorsConfiguration("/**", config);

		return new CorsFilter(source);
	}
}
