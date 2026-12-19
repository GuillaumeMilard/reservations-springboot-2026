package be.iccbxl.pid.reservations_springboot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

@Configuration
public class SpringSecurityConfig {

    // Configuration du hachage des mots de passe
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(
                BCryptPasswordEncoder.BCryptVersion.$2Y, 12);
    }

    // Configuration de la sécurité Web
    @Bean
    public SecurityFilterChain configure(HttpSecurity http) throws Exception {
        return http
                // Configuration des autorisations
                .authorizeHttpRequests(auth -> {auth
                 .requestMatchers("/").permitAll()
                 .requestMatchers("/login", "/login**", "/css/**", "/js/**").permitAll()
                 .requestMatchers("/admin").hasRole("ADMIN")
                 .requestMatchers("/user").hasRole("MEMBER")
                 .anyRequest().authenticated();
              })
               .formLogin((form) -> form
                    .loginPage("/login")
                    .usernameParameter("login")
                    .failureUrl("/login?loginError=true")
                    .permitAll()
               )
                // Authentification requise
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                new LoginUrlAuthenticationEntryPoint(
                                        "/login?loginRequired=true"
                                )
                        )
                )
                .rememberMe(Customizer.withDefaults())
                .logout((logout) -> logout
                        .logoutSuccessUrl("/login?logoutSuccess=true")
                        .permitAll()
                )
                .build();
    }
}
