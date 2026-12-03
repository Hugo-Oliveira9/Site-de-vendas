package br.com.metalnexo;

/**
 * Normaliza números de telefone/WhatsApp brasileiros para o padrão numérico com DDI 55.
 */
public final class ContatoNormalizer {

    private ContatoNormalizer() {
    }

    public static String normalizarWhatsapp(String whatsapp) {
        if (whatsapp == null || whatsapp.isBlank()) {
            return null;
        }
        String digitos = whatsapp.replaceAll("\\D", "");
        if (digitos.length() == 10 || digitos.length() == 11) {
            return "55" + digitos;
        }
        return digitos;
    }
}
