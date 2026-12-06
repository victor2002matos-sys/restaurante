package br.com.restaurante.service;

import br.com.restaurante.domain.Cliente;
import br.com.restaurante.domain.Funcionario;
import br.com.restaurante.domain.RecuperacaoSenha;
import br.com.restaurante.repository.ClienteRepository;
import br.com.restaurante.repository.FuncionarioRepository;
import br.com.restaurante.repository.RecuperacaoSenhaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class RecuperacaoSenhaService {

    private static final Logger log = LoggerFactory.getLogger(RecuperacaoSenhaService.class);

    private final RecuperacaoSenhaRepository recuperacaoRepository;
    private final ClienteRepository clienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final JavaMailSender javaMailSender;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Value("${spring.mail.username:}")
    private String remetente;

    public RecuperacaoSenhaService(RecuperacaoSenhaRepository recuperacaoRepository,
                                   ClienteRepository clienteRepository,
                                   FuncionarioRepository funcionarioRepository,
                                   JavaMailSender javaMailSender,
                                   PasswordEncoder passwordEncoder) {
        this.recuperacaoRepository = recuperacaoRepository;
        this.clienteRepository = clienteRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.javaMailSender = javaMailSender;
        this.passwordEncoder = passwordEncoder;
    }

    /** Não revela se o CPF existe; só gera token quando há e-mail cadastrado. */
    public void solicitarRecuperacao(String cpf) {
        cpf = cpf.replaceAll("\\D", "");
        boolean cliente = clienteRepository.existsById(cpf);
        boolean funcionario = funcionarioRepository.existsById(cpf);
        if (!cliente && !funcionario) return;

        String email = obterEmail(cpf);
        if (email == null || email.isBlank()) {
            log.warn("Recuperação solicitada para CPF sem e-mail cadastrado; nenhum token foi criado.");
            return;
        }

        recuperacaoRepository.deleteByCpfAndUsadoFalse(cpf);
        RecuperacaoSenha recuperacao = recuperacaoRepository.save(new RecuperacaoSenha(cpf, cliente ? "CLIENTE" : "FUNCIONARIO"));
        try {
            enviarEmailRecuperacao(recuperacao, email);
        } catch (MailException e) {
            recuperacaoRepository.delete(recuperacao);
            log.error("Não foi possível enviar o e-mail de recuperação. Verifique MAIL_HOST, MAIL_PORT, MAIL_USER e MAIL_PASS.", e);
        }
    }

    private void enviarEmailRecuperacao(RecuperacaoSenha recuperacao, String email) {
        String raiz = baseUrl == null ? "http://localhost:8080" : baseUrl.replaceAll("/+$", "");
        String link = raiz + "/recuperacao/redefinir?token=" + recuperacao.getToken();
        SimpleMailMessage message = new SimpleMailMessage();
        if (remetente != null && !remetente.isBlank()) message.setFrom(remetente);
        message.setTo(email);
        message.setSubject("Recuperação de senha - OHMELETE");
        message.setText("Olá,\n\nFoi solicitada a recuperação da sua conta OHMELETE.\n\nAcesse o link para redefinir sua senha: "
                + link + "\n\nO link expira em 2 horas e pode ser usado uma única vez.\n\nSe você não solicitou esta recuperação, ignore esta mensagem.");
        javaMailSender.send(message);
    }

    private String obterEmail(String cpf) {
        String emailCliente = clienteRepository.findById(cpf).map(Cliente::getEmail).orElse(null);
        if (emailCliente != null && !emailCliente.isBlank()) return emailCliente;
        return funcionarioRepository.findById(cpf).map(Funcionario::getEmail).orElse(null);
    }

    public void redefinirSenha(String token, String novaSenha, String confirmarSenha) {
        RecuperacaoSenha recuperacao = recuperacaoRepository.findByToken(token)
                .orElseThrow(() -> new RegraNegocioException("Token inválido ou expirado."));
        if (!recuperacao.isValido()) throw new RegraNegocioException("Token inválido ou expirado.");
        if (!novaSenha.equals(confirmarSenha)) throw new RegraNegocioException("As senhas não conferem.");
        if (novaSenha.length() < 6) throw new RegraNegocioException("A nova senha deve ter pelo menos 6 caracteres.");

        if ("CLIENTE".equals(recuperacao.getTipo())) {
            Cliente cliente = clienteRepository.findById(recuperacao.getCpf())
                    .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado."));
            cliente.setSenha(passwordEncoder.encode(novaSenha));
            clienteRepository.save(cliente);
        } else {
            Funcionario funcionario = funcionarioRepository.findById(recuperacao.getCpf())
                    .orElseThrow(() -> new RegraNegocioException("Funcionário não encontrado."));
            funcionario.setSenha(passwordEncoder.encode(novaSenha));
            funcionarioRepository.save(funcionario);
        }
        recuperacao.marcarComoUsado();
        recuperacaoRepository.save(recuperacao);
    }

    public boolean isTokenValido(String token) {
        return recuperacaoRepository.findByToken(token).map(RecuperacaoSenha::isValido).orElse(false);
    }

    @Transactional
    public void limparTokensExpirados() {
        recuperacaoRepository.deleteExpired(LocalDateTime.now());
    }
}
