package com.usenex.crm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SegurancaConfig {

    private final RedirecionamentoSucessoHandler redirecionamentoSucessoHandler;

    public SegurancaConfig(RedirecionamentoSucessoHandler redirecionamentoSucessoHandler) {
        this.redirecionamentoSucessoHandler = redirecionamentoSucessoHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/", "/splash", "/login", "/cadastro-cliente/**", "/api/otp/**",
                    "/pix/cobranca/**", "/loja/**", "/css/**", "/js/**", "/img/**", "/error"
                ).permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN_MASTER")
                .requestMatchers("/subadmin/**").hasAnyRole("SUB_ADMIN", "GERENTE")
                .requestMatchers("/pdv/**").hasAnyRole("SUB_ADMIN", "GERENTE", "VENDEDOR")
                .requestMatchers("/gerente/**").hasAnyRole("GERENTE", "SUB_ADMIN")
                .requestMatchers("/vendedor/**").hasAnyRole("VENDEDOR", "GERENTE", "SUB_ADMIN")
                .requestMatchers("/cliente/**").hasRole("CLIENTE")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("login")
                .passwordParameter("senha")
                .successHandler(redirecionamentoSucessoHandler)
                .failureUrl("/login?erro=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?saiu=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}
