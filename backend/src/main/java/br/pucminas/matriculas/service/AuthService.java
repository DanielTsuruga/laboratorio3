package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.LoginRequest;
import br.pucminas.matriculas.dto.LoginResponse;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.UsuarioRepository;
import br.pucminas.matriculas.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final String CREDENCIAIS_INVALIDAS = "Credenciais inválidas";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException(CREDENCIAIS_INVALIDAS));
        if (!passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            throw new BadCredentialsException(CREDENCIAIS_INVALIDAS);
        }
        String token = jwtService.gerarToken(usuario);
        return new LoginResponse(token, usuario.getPerfil(), usuario.getNome());
    }

    /** Recupera o usuário autenticado a partir do id (subject do token). */
    public Usuario buscarPorId(String id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new BadCredentialsException(CREDENCIAIS_INVALIDAS));
    }
}
