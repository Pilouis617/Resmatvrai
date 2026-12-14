package spring.sio.resmat.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import spring.sio.resmat.repositories.UtilisateurRepository;
import spring.sio.resmat.services.CaptchaService;

import java.util.List;

/**
 * Connexion par formulaire et deux rôles :
 * USER (emprunteur) et GESTIONNAIRE.
 * On se connecte avec son adresse e-mail (ou avec l'identifiant des comptes de démonstration).
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UtilisateurRepository utilisateurRepository) {
        // On cherche d'abord par identifiant, puis par e-mail
        return identifiant -> utilisateurRepository.findByLogin(identifiant)
                .or(() -> utilisateurRepository.findByEmailIgnoreCase(identifiant.trim()))
                .map(u -> new User(u.getLogin(), u.getMotDePasse(),
                        List.of(new SimpleGrantedAuthority(u.isGestionnaire() ? "ROLE_GESTIONNAIRE" : "ROLE_USER"))))
                .orElseThrow(() -> new UsernameNotFoundException("Compte inconnu"));
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, CaptchaService captchaService) throws Exception {
        return http
                // Le captcha est contrôlé avant la vérification du mot de passe
                // (créé ici et non en @Bean, sinon Spring Boot l'enregistrerait une 2e fois)
                .addFilterBefore(new CaptchaLoginFilter(captchaService), UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/login", "/inscription", "/captcha", "/error").permitAll()
                        .requestMatchers("/gestion/**", "/types-materiel/**").hasRole("GESTIONNAIRE")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/catalogue", true)
                        .permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .build();
    }
}
