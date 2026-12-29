package be.iccbxl.pid.reservations_springboot.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.expression.WebExpressionAuthorizationManager;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;


@Configuration
@EnableWebSecurity //Activer la sécurité des requêtes HTTP
@EnableMethodSecurity //Activer les contrôles d'autorisation au niveau des méthodes
public class SpringSecurityConfig {

    // Configuration du hachage des mots de passe
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(
                BCryptPasswordEncoder.BCryptVersion.$2Y, 12);
    }

    // Gestionnaire d'authentification
    @Bean
    public AuthenticationManager authenticationManager(
            final AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    // Configuration de la sécurité Web
    @Bean
    public SecurityFilterChain configure(HttpSecurity http) throws Exception {

        return http

                //  - Protection et intégration des requêtes HTTP -

                // permettre au serveur de définir quelles origines externes
                // sont autorisées à accéder à ses ressources depuis un navigateur
                .cors(Customizer.withDefaults()) //Cross-Origin Resource Sharing


                // Activer la protection contre les attaques CSRF (Cross-Site Request Forgery)
                // = empêcher l'exécution de requêtes non sollicitées au nom d'un utilisateur
                .csrf(Customizer.withDefaults())

                // Protection contre la divulgation de l'URL de provenance (Referrer-Policy) :
                // Empêcher la transmission de l'URL de provenance dans l'en-tête HTTP Referer
                .headers(headers -> headers
                        .referrerPolicy(referrer -> referrer
                                .policy(ReferrerPolicyHeaderWriter
                                        .ReferrerPolicy.NO_REFERRER)))

                // - Configuration des autorisations -
                // Autorisations d'accès
                .authorizeHttpRequests(auth -> {auth

                     // Autoriser le traitement interne des erreurs HTTP
                     .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                     // Accès public à la page d'accueil
                     .requestMatchers("/").permitAll()

                     // Autoriser l'accès à la page d'inscription à tous les utilisateurs
                     .requestMatchers(HttpMethod.GET, "/register").permitAll()

                    // Autoriser l'accès à la page d'inscription aux utilisateurs non connectés
                    // et aux administrateurs
                     .requestMatchers(HttpMethod.POST, "/register").access(
                                new WebExpressionAuthorizationManager(
                                        "isAnonymous() or hasRole('ADMIN')"))

                     // Accès public aux fonctionnalités d'authentification
                     .requestMatchers("/login", "/login/**",
                     "/forgot-password", "/reset-password").permitAll()

                     // Accès public aux ressources statiques
                     .requestMatchers("/css/**", "/js/**").permitAll()

                     // Espace administrateur
                     .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")

                     // Espace membre
                     .requestMatchers("/user", "/user/**").hasRole("MEMBER")

                     .anyRequest().authenticated();
              })

              // Authentification par formulaire
              .formLogin((form) -> form
                    .loginPage("/login")
                    .usernameParameter("login")
                    .failureUrl("/login?loginError=true")
                    .permitAll()
               )

              // Gestion des accès nécessitant une authentification
              .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                new LoginUrlAuthenticationEntryPoint(
                                        "/login?loginRequired=true"
                                )
                        )
              )

              // Mémorisation de la connexion
              .rememberMe(Customizer.withDefaults())

              // Déconnexion
              .logout((logout) -> logout
                        .logoutSuccessUrl("/")
                        // .logoutSuccessUrl("/login?logoutSuccess=true")
                        .deleteCookies("JSESSIONID")
                        .permitAll()
              )
              .build();
    }
}
