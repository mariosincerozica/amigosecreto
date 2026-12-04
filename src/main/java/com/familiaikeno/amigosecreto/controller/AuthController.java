package com.familiaikeno.amigosecreto.controller;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.familiaikeno.amigosecreto.model.AppUser;
import com.familiaikeno.amigosecreto.model.amigo;
import com.familiaikeno.amigosecreto.repository.AmigoRepository;
import com.familiaikeno.amigosecreto.repository.AppUserRepository;


@RestController
public class AuthController {
    public record AuthRequest(String username, String password) {}
    public record RegisterRequest(String username, String password, String nome, String palavrachave, byte[] fotoamigo) {}
    public record TokenResponse(String accessToken, long expiresInSeconds, String amigo_id) {}

    private static final String CODIGO_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODIGO_LENGTH = 10;
    private static final String PALAVRA_CHAVE = "libertadores";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AppUserRepository repository;
    private final AmigoRepository amigoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthController(AppUserRepository repository,
                          AmigoRepository amigoRepository,
                          PasswordEncoder passwordEncoder,
                          JwtEncoder jwtEncoder) {
        this.repository = repository;
        this.amigoRepository = amigoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    private String gerarCodigoAmigo() {
        StringBuilder sb = new StringBuilder(CODIGO_LENGTH);
        for (int i = 0; i < CODIGO_LENGTH; i++) {
            sb.append(CODIGO_CHARS.charAt(RANDOM.nextInt(CODIGO_CHARS.length())));
        }
        return sb.toString();
    }

    @Operation(summary = "Registrar usuário")
    @PostMapping("/auth/register")
    @Transactional
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()
                || request.nome() == null || request.nome().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "username, password e nome são obrigatórios"));
        }
        if (!PALAVRA_CHAVE.equals(request.palavrachave())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Palavra-chave inválida"));
        }
        if (repository.existsByUsername(request.username())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Usuário já existe"));
        }

        String codigoAmigo = gerarCodigoAmigo();

        var user = new AppUser(request.username(), passwordEncoder.encode(request.password()));
        user.setAmigo_id(codigoAmigo);
        AppUser saved = repository.save(user);

        var novoAmigo = new amigo();
        novoAmigo.setCodAmigo(codigoAmigo);
        novoAmigo.setNome(request.nome());
        novoAmigo.setFotoamigo(request.fotoamigo());
        amigoRepository.save(novoAmigo);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", saved.getId(), "username", saved.getUsername(), "amigo_id", saved.getAmigo_id()));
    }

    @Operation(summary = "Autenticar usuário e obter token JWT")
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        var userOpt = repository.findByUsername(request.username());
        if (userOpt.isEmpty() || !passwordEncoder.matches(request.password(), userOpt.get().getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Credenciais inválidas"));
        }

        AppUser user = userOpt.get();
        Instant now = Instant.now();
        long expiresIn = 3600;

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("mvp-jwt")
                .issuedAt(now)
                .expiresAt(now.plus(expiresIn, ChronoUnit.SECONDS))
                .subject(user.getUsername())
                .claim("uid", user.getId())
                .build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
        return ResponseEntity.ok(new TokenResponse(token, expiresIn, user.getAmigo_id()));
    }

    @Operation(summary = "Atualizar senha do usuário")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/auth/password")
    public ResponseEntity<?> updatePassword(@AuthenticationPrincipal Jwt jwt, @RequestBody AuthRequest request) {
        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Não autenticado"));
        }

        String loggedUsername = jwt.getSubject();
        if (!"admin".equals(loggedUsername) && !loggedUsername.equals(request.username())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Sem permissão para alterar a senha deste usuário"));
        }

        if (request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "username e password são obrigatórios"));
        }

        AppUser user = repository.findByUsername(request.username())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_ENTITY, "Não foi possível atualizar a senha"));

        user.setPasswordHash(passwordEncoder.encode(request.password()));
        repository.save(user);

        return ResponseEntity.ok(Map.of("message", "Senha atualizada com sucesso"));
    }

    @Operation(summary = "Obter dados do usuário autenticado")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "username", jwt.getSubject(),
                "userId", jwt.getClaim("uid"),
                "expiresAt", jwt.getExpiresAt()
        );
    }
}
