package br.com.metalnexo.usuario;

public record AuthResponse(
        boolean autenticado,
        UsuarioResponse usuario,
        String token) {
}
