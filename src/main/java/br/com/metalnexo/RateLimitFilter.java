package br.com.metalnexo;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long JANELA_MS = 60_000L;
    private static final Set<String> METODOS_LIMITADOS = Set.of("POST", "PATCH", "DELETE");

    private final boolean habilitado;
    private final int maximoPorMinuto;
    private final Map<String, Deque<Long>> historicoPorIp = new ConcurrentHashMap<>();

    public RateLimitFilter(
            @Value("${metalnexo.ratelimit.enabled:true}") boolean habilitado,
            @Value("${metalnexo.ratelimit.max-requests-per-minute:30}") int maximoPorMinuto) {
        this.habilitado = habilitado;
        this.maximoPorMinuto = Math.max(1, maximoPorMinuto);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!habilitado) {
            return true;
        }
        String uri = request.getRequestURI();
        String method = request.getMethod();
        boolean ehAnuncioEscrita = uri.startsWith("/api/anuncios") && METODOS_LIMITADOS.contains(method);
        boolean ehAuthEscrita = "POST".equals(method)
                && ("/api/auth/login".equals(uri) || "/api/auth/cadastro".equals(uri));
        return !(ehAnuncioEscrita || ehAuthEscrita);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String ip = extrairIpCliente(request);
        long agora = System.currentTimeMillis();

        Deque<Long> timestamps = historicoPorIp.computeIfAbsent(ip, ignored -> new ArrayDeque<>());
        boolean permitido;
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && agora - timestamps.peekFirst() > JANELA_MS) {
                timestamps.pollFirst();
            }
            if (timestamps.size() < maximoPorMinuto) {
                timestamps.addLast(agora);
                permitido = true;
            } else {
                permitido = false;
            }
        }

        if (!permitido) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(
                    "{\"message\":\"Muitas solicitações em pouco tempo. Aguarde um minuto e tente novamente.\",\"errors\":{}}");
            return;
        }

        if (historicoPorIp.size() > 1000) {
            limparEntradasExpiradas(agora);
        }

        filterChain.doFilter(request, response);
    }

    private String extrairIpCliente(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void limparEntradasExpiradas(long agora) {
        historicoPorIp.entrySet().removeIf(entry -> {
            Deque<Long> fila = entry.getValue();
            synchronized (fila) {
                while (!fila.isEmpty() && agora - fila.peekFirst() > JANELA_MS) {
                    fila.pollFirst();
                }
                return fila.isEmpty();
            }
        });
    }
}
