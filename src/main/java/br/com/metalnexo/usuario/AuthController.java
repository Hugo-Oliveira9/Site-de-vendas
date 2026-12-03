package br.com.metalnexo.usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse cadastrar(
            @Valid @RequestBody CadastroRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        Usuario usuario = authService.cadastrar(request);
        String token = authService.gerarToken(usuario);
        adicionarCookieSessao(httpRequest, httpResponse, token, AuthService.DURACAO_SESSAO.toSeconds());
        return new AuthResponse(true, UsuarioResponse.from(usuario), token);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        Usuario usuario = authService.autenticarPorCredenciais(request);
        String token = authService.gerarToken(usuario);
        adicionarCookieSessao(httpRequest, httpResponse, token, AuthService.DURACAO_SESSAO.toSeconds());
        return new AuthResponse(true, UsuarioResponse.from(usuario), token);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        adicionarCookieSessao(httpRequest, httpResponse, "", 0);
    }

    @GetMapping("/me")
    public AuthResponse sessaoAtual(HttpServletRequest httpRequest) {
        return authService.autenticarRequisicao(httpRequest)
                .map(usuario -> new AuthResponse(true, UsuarioResponse.from(usuario), null))
                .orElseGet(() -> new AuthResponse(false, null, null));
    }

    private void adicionarCookieSessao(
            HttpServletRequest request,
            HttpServletResponse response,
            String valor,
            long maxAgeSeconds) {
        boolean ehHttps = request.isSecure()
                || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
        ResponseCookie cookie = ResponseCookie.from(AuthService.COOKIE_NOME, valor)
                .httpOnly(true)
                .secure(ehHttps)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAgeSeconds)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
