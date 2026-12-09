package br.com.restaurante.config;

import br.com.restaurante.domain.Funcionario;
import br.com.restaurante.repository.FuncionarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** Controle de acesso por perfil (RNF002). */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/cardapio", "/login", "/css/**", "/js/**", "/images/**",
                        "/webjars/**", "/error", "/error/**",
                        "/recuperacao", "/recuperacao/**", "/favicon.ico").permitAll()
                // Avaliação abre no aparelho do garçom ao finalizar o pedido
                .requestMatchers("/avaliacao/**").hasAnyRole("GARCOM", "GERENTE")
                .requestMatchers("/admin/**").hasRole("GERENTE")
                .requestMatchers("/cozinha/**").hasAnyRole("COZINHEIRO", "GERENTE")
                .requestMatchers("/pedidos/**").hasAnyRole("GARCOM", "GERENTE")
                .requestMatchers("/painel/gerente/**").hasRole("GERENTE")
                .requestMatchers("/painel/garcom/**").hasAnyRole("GARCOM", "GERENTE")
                .requestMatchers("/painel").authenticated()
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login")
                    .usernameParameter("cpf").passwordParameter("senha")
                    .defaultSuccessUrl("/painel", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/?saiu").permitAll())
            .exceptionHandling(ex -> ex.accessDeniedPage("/error/403"));
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(FuncionarioRepository funcionarioRepository) {
        // Só funcionários entram no sistema (CPF e senha). O cliente avalia sem conta ao finalizar o pedido.
        return cpf -> {
            String cpfLimpo = cpf == null ? "" : cpf.replaceAll("\\D", "");
            var funcionarioOpt = funcionarioRepository.findById(cpfLimpo);
            if (funcionarioOpt.isPresent()) {
                Funcionario f = funcionarioOpt.get();
                return User.withUsername(f.getCpf()).password(f.getSenha()).roles(f.getFuncao().name()).build();
            }
            throw new UsernameNotFoundException("CPF não cadastrado");
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}
