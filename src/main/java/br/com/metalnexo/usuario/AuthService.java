package br.com.metalnexo.usuario;

import br.com.metalnexo.ContatoNormalizer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;

@Service
public class AuthService {

    public static final String COOKIE_NOME = "metalnexo_session";
    public static final Duration DURACAO_SESSAO = Duration.ofDays(7);

    private static final int PBKDF2_ITERACOES = 120_000;
    private static final int PBKDF2_BITS = 256;

    private final UsuarioRepository repository;
    private final ObjectMapper objectMapper;
    private final byte[] hmacSecret;
    private final SecureRandom random = new SecureRandom();

    public AuthService(
            UsuarioRepository repository,
            ObjectMapper objectMapper,
            @Value("${metalnexo.auth.secret:metalnexo-dev-secret-troque-em-producao}") String authSecret) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        String segredoEfetivo = (authSecret == null || authSecret.isBlank())
                ? "metalnexo-fallback-secret-configure-env"
                : authSecret;
        this.hmacSecret = sha256(segredoEfetivo.getBytes(StandardCharsets.UTF_8));
    }

    public Usuario cadastrar(CadastroRequest request) {
        validarCompatibilidadeDocumento(request);

        String emailNormalizado = request.email().trim().toLowerCase(Locale.ROOT);
        String documentoDigitos = DocumentoValidator.extrairDigitos(request.documento());

        if (repository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new ConflitoCadastroException("Já existe uma conta cadastrada com este e-mail.");
        }
        if (repository.existsByDocumento(documentoDigitos)) {
            throw new ConflitoCadastroException("Já existe uma conta cadastrada com este CPF/CNPJ.");
        }

        String senhaHash = gerarHashSenha(request.senha());
        String whatsappNormalizado = ContatoNormalizer.normalizarWhatsapp(request.whatsapp());
        String cidade = normalizarTextoOpcional(request.cidade());
        String estado = normalizarEstadoOpcional(request.estado());

        Usuario novo = new Usuario(
                request.nome().trim(),
                emailNormalizado,
                senhaHash,
                request.tipoConta(),
                request.perfilDocumento(),
                documentoDigitos,
                whatsappNormalizado,
                cidade,
                estado);
        return repository.save(novo);
    }

    public Usuario autenticarPorCredenciais(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        Usuario usuario = repository.findByEmailIgnoreCase(email)
                .orElseThrow(CredenciaisInvalidasException::new);
        if (!verificarSenha(request.senha(), usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException();
        }
        return usuario;
    }

    public String gerarToken(Usuario usuario) {
        long exp = Instant.now().plus(DURACAO_SESSAO).getEpochSecond();
        String payloadJson = "{\"sub\":" + usuario.getId() + ",\"exp\":" + exp + "}";
        String payloadB64 = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        String assinaturaB64 = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(assinarHmac(payloadB64.getBytes(StandardCharsets.US_ASCII)));
        return payloadB64 + "." + assinaturaB64;
    }

    public Optional<Usuario> autenticarRequisicao(HttpServletRequest request) {
        String token = extrairToken(request);
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        Long usuarioId = validarEExtrairUsuarioId(token);
        if (usuarioId == null) {
            return Optional.empty();
        }
        return repository.findById(usuarioId);
    }

    private Long validarEExtrairUsuarioId(String token) {
        int ponto = token.indexOf('.');
        if (ponto <= 0 || ponto >= token.length() - 1) {
            return null;
        }
        String payloadB64 = token.substring(0, ponto);
        String assinaturaB64 = token.substring(ponto + 1);

        try {
            byte[] assinaturaInformada = Base64.getUrlDecoder().decode(assinaturaB64);
            byte[] assinaturaEsperada = assinarHmac(payloadB64.getBytes(StandardCharsets.US_ASCII));
            if (!MessageDigest.isEqual(assinaturaEsperada, assinaturaInformada)) {
                return null;
            }
            byte[] payloadBytes = Base64.getUrlDecoder().decode(payloadB64);
            JsonNode node = objectMapper.readTree(payloadBytes);
            long exp = node.path("exp").asLong(0);
            long sub = node.path("sub").asLong(0);
            if (sub <= 0 || exp < Instant.now().getEpochSecond()) {
                return null;
            }
            return sub;
        } catch (Exception ex) {
            return null;
        }
    }

    private String extrairToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return authHeader.substring(7).trim();
        }
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (COOKIE_NOME.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    private void validarCompatibilidadeDocumento(CadastroRequest request) {
        if (request.perfilDocumento().getTipoContaEsperado() != request.tipoConta()) {
            throw new IllegalArgumentException(
                    "O perfil selecionado não corresponde ao tipo de conta escolhido.");
        }
        String digitos = DocumentoValidator.extrairDigitos(request.documento());
        switch (request.perfilDocumento()) {
            case CNPJ_ME, CNPJ_EMPRESA -> {
                if (!DocumentoValidator.ehCnpjValido(digitos)) {
                    throw new IllegalArgumentException("Informe um CNPJ válido com 14 dígitos.");
                }
            }
            case CPF -> {
                if (!DocumentoValidator.ehCpfValido(digitos)) {
                    throw new IllegalArgumentException("Informe um CPF válido com 11 dígitos.");
                }
            }
            case MEI -> {
                if (!DocumentoValidator.ehCnpjValido(digitos) && !DocumentoValidator.ehCpfValido(digitos)) {
                    throw new IllegalArgumentException(
                            "Para conta MEI, informe um CNPJ (14 dígitos) ou CPF (11 dígitos) válido.");
                }
            }
        }
    }

    private String gerarHashSenha(String senha) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        byte[] hash = pbkdf2(senha, salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    private boolean verificarSenha(String senhaInformada, String hashSalvo) {
        if (senhaInformada == null || hashSalvo == null || !hashSalvo.contains(":")) {
            return false;
        }
        String[] partes = hashSalvo.split(":", 2);
        try {
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] esperado = Base64.getDecoder().decode(partes[1]);
            byte[] calculado = pbkdf2(senhaInformada, salt);
            return MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private byte[] pbkdf2(String senha, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, PBKDF2_ITERACOES, PBKDF2_BITS);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Erro ao processar hash de senha.", ex);
        }
    }

    private byte[] assinarHmac(byte[] dados) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(hmacSecret, "HmacSHA256"));
            return mac.doFinal(dados);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Erro ao assinar token de sessão.", ex);
        }
    }

    private byte[] sha256(byte[] dados) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(dados);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("SHA-256 indisponível.", ex);
        }
    }

    private String normalizarTextoOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private String normalizarEstadoOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim().toUpperCase(Locale.ROOT);
    }
}
