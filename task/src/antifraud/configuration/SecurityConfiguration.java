package antifraud.configuration;

import antifraud.entity.Role;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        RestAuthenticationEntryPoint restAuthenticationEntryPoint = new RestAuthenticationEntryPoint();
        return http
                .httpBasic(Customizer.withDefaults())
                .csrf(CsrfConfigurer::disable)                           // For modifying requests via Postman
                .exceptionHandling(handing -> handing
                        .authenticationEntryPoint(restAuthenticationEntryPoint) // Handles auth error
                )
                .headers(headers -> headers.frameOptions().disable())           // for Postman, the H2 console
                .authorizeHttpRequests(requests -> requests// manage access
                                .requestMatchers(HttpMethod.POST,"/api/auth/user").permitAll()
                                .requestMatchers(HttpMethod.GET,"/api/auth/list").hasAnyRole(Role.ADMINISTRATOR.name(),Role.SUPPORT.name())
                                .requestMatchers(HttpMethod.DELETE, "/api/auth/user/*").hasAnyRole(Role.ADMINISTRATOR.name())
                                .requestMatchers(HttpMethod.PUT ,"/api/auth/access").hasRole(Role.ADMINISTRATOR.name())
                                .requestMatchers(HttpMethod.PUT ,"/api/auth/role").hasRole(Role.ADMINISTRATOR.name())
                                .requestMatchers(HttpMethod.POST,"/api/antifraud/transaction").hasRole(Role.MERCHANT.name())
                                .requestMatchers(HttpMethod.PUT, "/api/antifraud/transaction").hasRole(Role.SUPPORT.name())
                                .requestMatchers(HttpMethod.GET, "/api/antifraud/history")
                                .hasRole(Role.SUPPORT.name())
                                .requestMatchers(HttpMethod.GET, "/api/antifraud/history/**")
                                .hasRole(Role.SUPPORT.name())
                                .requestMatchers("/api/antifraud/suspicious-ip", "/api/antifraud/suspicious-ip/**")
                                .hasRole(Role.SUPPORT.name())
                                .requestMatchers("/api/antifraud/stolencard", "/api/antifraud/stolencard/**")
                                .hasRole(Role.SUPPORT.name())
                                //.requestMatchers("/api/auth/*").authenticated()
                                .requestMatchers("/error").permitAll()
                                .requestMatchers("/actuator/shutdown").permitAll()      // needs to run test
                        // other matchers
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // no session
                )
                // other configurations
                .build();
    }
}
