package br.com.restaurante.service;

import br.com.restaurante.domain.Cliente;
import br.com.restaurante.domain.Funcionario;
import br.com.restaurante.repository.ClienteRepository;
import br.com.restaurante.repository.FuncionarioRepository;
import br.com.restaurante.repository.PessoaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final PessoaRepository pessoaRepository;
    private final PasswordEncoder passwordEncoder;

    public ClienteService(ClienteRepository clienteRepository, FuncionarioRepository funcionarioRepository,
                          PessoaRepository pessoaRepository, PasswordEncoder passwordEncoder) {
        this.clienteRepository = clienteRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.pessoaRepository = pessoaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Cadastro público de cliente (qualquer pessoa pode se cadastrar). */
    public void cadastrarPublico(Cliente cliente) {
        String cpf = cliente.getCpf().replaceAll("\\D", "");
        if (pessoaRepository.existsById(cpf)) {
            throw new RegraNegocioException("Já existe uma pessoa cadastrada com este CPF.");
        }
        cliente.setCpf(cpf);
        // Hash da senha antes de salvar
        if (cliente.getSenha() != null && !cliente.getSenha().isEmpty()) {
            cliente.setSenha(passwordEncoder.encode(cliente.getSenha()));
        }
        clienteRepository.save(cliente);
    }

    /** Salvar cliente (uso administrativo). */
    public void salvar(Cliente cliente) {
        if (cliente.getSenha() != null && !cliente.getSenha().isBlank() && !cliente.getSenha().startsWith("$2")) {
            cliente.setSenha(passwordEncoder.encode(cliente.getSenha()));
        }
        clienteRepository.save(cliente);
    }

    /** Atualizar perfil do cliente logado. */
    public void atualizarPerfil(String cpf, Cliente dadosAtualizados) {
        Cliente cliente = clienteRepository.findById(cpf)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado."));

        // Atualiza apenas campos permitidos
        cliente.setNome(dadosAtualizados.getNome());
        cliente.setTelefone(dadosAtualizados.getTelefone());
        cliente.setEmail(dadosAtualizados.getEmail());
        cliente.setPreferencias(dadosAtualizados.getPreferencias());
        cliente.setAlergias(dadosAtualizados.getAlergias());
        cliente.setMesaPreferida(dadosAtualizados.getMesaPreferida());
        cliente.setVegano(dadosAtualizados.isVegano());
        cliente.setVegetariano(dadosAtualizados.isVegetariano());
        cliente.setCeliaco(dadosAtualizados.isCeliaco());
        cliente.setIntoleranteLactose(dadosAtualizados.isIntoleranteLactose());
        cliente.setAplicarPreferenciasAutomaticamente(dadosAtualizados.isAplicarPreferenciasAutomaticamente());
        cliente.setOutrasRestricoes(dadosAtualizados.getOutrasRestricoes());

        clienteRepository.save(cliente);
    }

    /** Alterar senha do cliente. */
    public void alterarSenha(String cpf, String senhaAtual, String novaSenha, String confirmarSenha) {
        Cliente cliente = clienteRepository.findById(cpf)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado."));

        if (!passwordEncoder.matches(senhaAtual, cliente.getSenha())) {
            throw new RegraNegocioException("Senha atual incorreta.");
        }
        if (!novaSenha.equals(confirmarSenha)) {
            throw new RegraNegocioException("As novas senhas não conferem.");
        }
        if (novaSenha.length() < 6) {
            throw new RegraNegocioException("A nova senha deve ter pelo menos 6 caracteres.");
        }

        cliente.setSenha(passwordEncoder.encode(novaSenha));
        clienteRepository.save(cliente);
    }

    /** Verificar se CPF pertence a um cliente (não funcionário). */
    public boolean isCliente(String cpf) {
        return clienteRepository.existsById(cpf);
    }

    /** Buscar cliente por CPF. */
    public Optional<Cliente> buscarPorCpf(String cpf) {
        return clienteRepository.findById(cpf);
    }
}