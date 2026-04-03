package com.cisco.gctechops.wellnesshub.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractAuthenticationFilterConfigurer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@Slf4j
public class AuthenticationConfig {
    @Value("${application.default-username}")
    private String defaultUsername;

    @Value("${application.default-password}")
    private String defaultPassword;

    @Value("${application.journalist-username}")
    private String journalistUsername;

    @Value("${application.journalist-password}")
    private String journalistPassword;

    @Value("${application.restrict_access}")
    private boolean restrictAccess;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        log.info("Restrict access: {}",
                 restrictAccess);
        if (restrictAccess) {
            log.info("Configuring form authentication");
            configureFormAuthentication(http);
        } else {
            log.info("Configuring public access");
            configurePublicAccess(http);
        }
        http.headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives("frame-ancestors 'self' https://www.oecd.org https://preview.oecd.org http://127.0.0.1:8081 http://localhost:8081")));
        http.csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails defaultUser = User
                .withDefaultPasswordEncoder()
                .username(defaultUsername)
                .password(defaultPassword)
                .roles("USER")
                .build();

        UserDetails journalistUser = User
                .withDefaultPasswordEncoder()
                .username(journalistUsername)
                .password(journalistPassword)
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(defaultUser,
                                              journalistUser);
    }

    private void configureFormAuthentication(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests((authorize) -> {
                    authorize
                            .requestMatchers("/login",
                                             "/gslb-probe",
                                             "/public/**",
                                             "/favicon.ico")
                            .permitAll()
                            .anyRequest()
                            .authenticated();
                })
                .formLogin(AbstractAuthenticationFilterConfigurer::permitAll)
                .sessionManagement((session) -> session
                        .sessionFixation()
                        .migrateSession());
    }

    private void configurePublicAccess(HttpSecurity http) throws Exception {
        http
                .sessionManagement((session) -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests((authorize) -> {
                    authorize
                            .anyRequest()
                            .permitAll(); // Allow all requests without authentication
                });
    }
}
