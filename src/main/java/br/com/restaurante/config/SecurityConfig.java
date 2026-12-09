package br.com.restaurante.config;

import br.com.restaurante.domain.Cliente;
import br.com.restaurante.domain.Funcionario;
import br.com.restaurante.repository.ClienteRepository;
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
                        "/webjars/**", "/error", "/error/**", "/clientes/cadastro", "/clientes/cadastro/**",
                        "/recuperacao", "/recuperacao/**", "/avaliacao", "/avaliacao/**", "/favicon.ico").permitAll()
                .requestMatchers("/admin/**").hasRole("GERENTE")
                .requestMatchers("/cozinha/**").hasAnyRole("COZINHEIRO", "GERENTE")
                .requestMatchers("/pedidos/**").hasAnyRole("GARCOM", "GERENTE")
                .requestMatchers("/clientes/perfil", "/clientes/perfil/**").hasRole("CLIENTE")
                .requestMatchers("/clientes", "/clientes/", "/clientes/novo", "/clientes/*/editar", "/clientes/*/excluir")
                    .hasAnyRole("GARCOM", "GERENTE")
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
    public UserDetailsService userDetailsService(FuncionarioRepository funcionarioRepository,
                                                  ClienteRepository clienteRepository) {
        return cpf -> {
            String cpfLimpo = cpf.replaceAll("\\D", "");
            var funcionarioOpt = funcionarioRepository.findById(cpfLimpo);
            if (funcionarioOpt.isPresent()) {
                Funcionario f = funcionarioOpt.get();
                return User.withUsername(f.getCpf()).password(f.getSenha()).roles(f.getFuncao().name()).build();
            }
            var clienteOpt = clienteRepository.findById(cpfLimpo);
            if (clienteOpt.isPresent() && clienteOpt.get().getSenha() != null) {
                Cliente c = clienteOpt.get();
                return User.withUsername(c.getCpf()).password(c.getSenha()).roles("CLIENTE").build();
            }
            throw new UsernameNotFoundException("CPF não cadastrado");
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}
