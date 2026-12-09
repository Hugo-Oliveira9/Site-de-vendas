package br.com.metalnexo.usuario;

import br.com.metalnexo.anuncio.AnuncioExpiracaoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/planos")
public class PlanoController {

    private final AnuncioExpiracaoService expiracaoService;
    private final String stripeCheckoutUrl;
    private final String precoPremiumMensal;

    public PlanoController(
            AnuncioExpiracaoService expiracaoService,
            @Value("${metalnexo.stripe.checkout-url:}") String stripeCheckoutUrl,
            @Value("${metalnexo.planos.preco-premium:29.90}") String precoPremiumMensal) {
        this.expiracaoService = expiracaoService;
        this.stripeCheckoutUrl = stripeCheckoutUrl == null ? "" : stripeCheckoutUrl.trim();
        this.precoPremiumMensal = precoPremiumMensal;
    }

    @GetMapping
    public PlanosInfoResponse obterPlanos() {
        return new PlanosInfoResponse(
                expiracaoService.getDiasBasico(),
                expiracaoService.getDiasPremium(),
                expiracaoService.getDiasAvisoPrevio(),
                expiracaoService.getDiasCarenciaExclusao(),
                precoPremiumMensal,
                !stripeCheckoutUrl.isEmpty(),
                stripeCheckoutUrl);
    }

    public record PlanosInfoResponse(
            int diasBasico,
            int diasPremium,
            int diasAvisoPrevio,
            int diasCarenciaExclusao,
            String precoPremiumMensal,
            boolean checkoutConfigurado,
            String checkoutUrl) {
    }
}
