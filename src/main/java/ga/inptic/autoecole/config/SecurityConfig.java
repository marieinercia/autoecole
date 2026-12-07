package ga.inptic.autoecole.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** Configure l'authentification par formulaire et les droits d'accès. */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/error").permitAll()
                        .requestMatchers("/lecons/moniteur/**").hasRole("MONITEUR")
                        .requestMatchers("/lecons/**").hasAnyRole("GERANT", "SECRETAIRE")
                        .requestMatchers("/categories/**", "/moniteurs/**", "/vehicules/**").hasRole("GERANT")
                        .requestMatchers("/dashboard/**").hasAnyRole("GERANT", "SECRETAIRE")
                        .requestMatchers("/candidats/**", "/seances-code/**", "/paiements/**", "/examens/**")
                        .hasAnyRole("GERANT", "SECRETAIRE")
                        .requestMatchers("/candidat/espace/**").hasRole("CANDIDAT")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll());

        return http.build();
    }
}
