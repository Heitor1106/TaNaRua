package br.com.tanarua.service;

import br.com.tanarua.domain.entity.Usuario;
import br.com.tanarua.domain.enums.PerfilUsuario;
import br.com.tanarua.dto.auth.AuthResponse;
import br.com.tanarua.dto.auth.CadastroRequest;
import br.com.tanarua.dto.auth.LoginRequest;
import br.com.tanarua.repository.UsuarioRepository;
import br.com.tanarua.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse cadastrar(CadastroRequest request) {
        String emailLimpo = request.email().trim().toLowerCase();
        String cpfLimpo = request.cpf().replaceAll("\\D", "");

        if (cpfLimpo.length() != 11) {
            throw new IllegalArgumentException("O CPF deve conter exatamente 11 dígitos.");
        }
        if (usuarioRepository.existsByEmail(emailLimpo)) {
            throw new IllegalArgumentException("Já existe uma conta cadastrada com este e-mail.");
        }
        if (usuarioRepository.existsByCpf(cpfLimpo)) {
            throw new IllegalArgumentException("Já existe uma conta cadastrada com este CPF.");
        }

        Usuario novoUsuario = Usuario.builder()
                .nomeCompleto(request.nomeCompleto().trim())
                .cpf(cpfLimpo)
                .email(emailLimpo)
                .senha(passwordEncoder.encode(request.senha()))
                .perfil(PerfilUsuario.CIDADAO)
                .build();

        Usuario salvo = usuarioRepository.save(novoUsuario);
        String token = jwtService.gerarToken(salvo);

        return montarResposta(salvo, token);
    }

    public AuthResponse login(LoginRequest request) {
        String entrada = request.login().trim();
        String busca = entrada.contains("@") ? entrada.toLowerCase() : entrada.replaceAll("\\D", "");

        Usuario usuario = usuarioRepository.findByEmailOrCpf(busca, busca)
                .orElseThrow(() -> new IllegalArgumentException("E-mail/CPF ou senha inválidos."));

        if (!passwordEncoder.matches(request.senha(), usuario.getSenha())) {
            throw new IllegalArgumentException("E-mail/CPF ou senha inválidos.");
        }

        String token = jwtService.gerarToken(usuario);
        return montarResposta(usuario, token);
    }

    private AuthResponse montarResposta(Usuario usuario, String token) {
        Long orgaoId = usuario.getOrgao() != null ? usuario.getOrgao().getId() : null;
        return new AuthResponse(
                token,
                usuario.getId(),
                usuario.getNomeCompleto(),
                usuario.getEmail(),
                usuario.getPerfil().name(),
                orgaoId
        );
    }
}
