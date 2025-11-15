package com.actuator.example.configuration;

import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configurers.provisioning.InMemoryUserDetailsManagerConfigurer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;


@Configuration(proxyBeanMethods = false)
public class MySecurityConfiguration {

    private static final String BASIC_USER_ROLE = "BASIC_ROLE";
    private static final String ADMIN_ROLE = "ADMIN_ROLE";
    private static final String SUPER_ADMIN_ROLE = "SUPER_ADMIN_ROLE";

    private ActuatorSecurityProperties actuatorSecurityProperties;

    public MySecurityConfiguration(ActuatorSecurityProperties actuatorSecurityProperties) {
        this.actuatorSecurityProperties = actuatorSecurityProperties;
    }

    @Bean
    public PasswordEncoder actuatorSecurityPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain actuatorSecurityWebFilterChain(final HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .securityMatcher(AntPathRequestMatcher.antMatcher("/actuator/**"))
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(AntPathRequestMatcher.antMatcher(actuatorSecurityProperties.getActuatorUnauthenticated())).permitAll();
                    configureSpecialActuator(auth);
                })
                .authenticationManager(authenticationManager(http))
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    private void configureSpecialActuator(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry auth) {
        actuatorSecurityProperties.getActuatorRoles().forEach((act, role)->{
            auth.requestMatchers(AntPathRequestMatcher.antMatcher("/actuator/"+act)).hasRole(role);
        });
    }

    AuthenticationManager authenticationManager(final HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        InMemoryUserDetailsManagerConfigurer<AuthenticationManagerBuilder> inMem = authenticationManagerBuilder.inMemoryAuthentication();

        inMem.withUser(actuatorSecurityProperties.getBasicUser().getLogin())
                .password(actuatorSecurityPasswordEncoder().encode(actuatorSecurityProperties.getBasicUser().getPassword()))
                .roles(BASIC_USER_ROLE);
        inMem.withUser(actuatorSecurityProperties.getAdminUser().getLogin())
                .password(actuatorSecurityPasswordEncoder().encode(actuatorSecurityProperties.getAdminUser().getPassword()))
                .roles(BASIC_USER_ROLE, ADMIN_ROLE);
        inMem.withUser(actuatorSecurityProperties.getSuperAdminUser().getLogin())
                .password(actuatorSecurityPasswordEncoder().encode(actuatorSecurityProperties.getSuperAdminUser().getPassword()))
                .roles(BASIC_USER_ROLE, ADMIN_ROLE, SUPER_ADMIN_ROLE);
        return authenticationManagerBuilder.build();

    }

}