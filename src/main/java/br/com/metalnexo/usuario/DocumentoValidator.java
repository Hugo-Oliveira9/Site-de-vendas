package br.com.metalnexo.usuario;

/**
 * Utilitário para normalização, validação de dígitos verificadores e formatação de CPF e CNPJ.
 */
public final class DocumentoValidator {

    private DocumentoValidator() {
    }

    public static String extrairDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    public static boolean ehCpfValido(String valor) {
        String digitos = extrairDigitos(valor);
        if (digitos.length() != 11 || todosDigitosIguais(digitos)) {
            return false;
        }
        int d1 = calcularDigitoCpf(digitos, 9, 10);
        int d2 = calcularDigitoCpf(digitos, 10, 11);
        return (digitos.charAt(9) - '0') == d1 && (digitos.charAt(10) - '0') == d2;
    }

    public static boolean ehCnpjValido(String valor) {
        String digitos = extrairDigitos(valor);
        if (digitos.length() != 14 || todosDigitosIguais(digitos)) {
            return false;
        }
        int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int d1 = calcularDigitoCnpj(digitos, pesos1);
        int d2 = calcularDigitoCnpj(digitos, pesos2);
        return (digitos.charAt(12) - '0') == d1 && (digitos.charAt(13) - '0') == d2;
    }

    public static String formatar(String digitos) {
        if (digitos == null) {
            return "";
        }
        if (digitos.length() == 11) {
            return digitos.replaceFirst("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
        }
        if (digitos.length() == 14) {
            return digitos.replaceFirst("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
        }
        return digitos;
    }

    private static boolean todosDigitosIguais(String digitos) {
        char primeiro = digitos.charAt(0);
        for (int i = 1; i < digitos.length(); i++) {
            if (digitos.charAt(i) != primeiro) {
                return false;
            }
        }
        return true;
    }

    private static int calcularDigitoCpf(String digitos, int tamanho, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (digitos.charAt(i) - '0') * (pesoInicial - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    private static int calcularDigitoCnpj(String digitos, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (digitos.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
