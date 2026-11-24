package br.com.metalnexo.anuncio;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;

@Component
public class CodigoGerenciamentoService {

    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();

    public String gerarCodigo() {
        return "MN-" + blocoAleatorio(4) + "-" + blocoAleatorio(4);
    }

    public String gerarHash(String codigo) {
        String normalizado = normalizar(codigo);
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        byte[] digest = sha256(salt, normalizado);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(digest);
    }

    public boolean corresponde(String codigoInformado, String hashSalvo) {
        if (codigoInformado == null || codigoInformado.isBlank() || hashSalvo == null || !hashSalvo.contains(":")) {
            return false;
        }
        String[] partes = hashSalvo.split(":", 2);
        try {
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] esperado = Base64.getDecoder().decode(partes[1]);
            byte[] calculado = sha256(salt, normalizar(codigoInformado));
            return MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private String blocoAleatorio(int tamanho) {
        StringBuilder sb = new StringBuilder(tamanho);
        for (int i = 0; i < tamanho; i++) {
            sb.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }

    private String normalizar(String codigo) {
        return codigo.trim().toUpperCase(Locale.ROOT);
    }

    private byte[] sha256(byte[] salt, String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            md.update(texto.getBytes(StandardCharsets.UTF_8));
            return md.digest();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível.", ex);
        }
    }
}
