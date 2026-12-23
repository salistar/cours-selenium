package boutique.support;

import java.util.concurrent.CompletableFuture;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.module.Network;
import org.openqa.selenium.bidi.network.AddInterceptParameters;
import org.openqa.selenium.bidi.network.InterceptPhase;
import org.openqa.selenium.bidi.network.ProvideResponseParameters;

/** Répond à la place du serveur pour une adresse choisie, grâce à WebDriver BiDi. */
public final class FauxServeur implements AutoCloseable {

    private final Network reseau;
    private final String interception;

    public FauxServeur(WebDriver driver, String chemin, int statut) {
        reseau = new Network(driver);
        // 1. À chaque requête retenue, on fournit nous-mêmes la réponse.
        //    runAsync est indispensable : répondre depuis le fil qui reçoit
        //    les événements bloquerait ce fil, donc le navigateur.
        reseau.onBeforeRequestSent(evenement -> {
            if (!evenement.isBlocked()) return;
            String id = evenement.getRequest().getRequestId();
            CompletableFuture.runAsync(() ->
                reseau.provideResponse(new ProvideResponseParameters(id).statusCode(statut)));
        });
        // 2. On ne retient que l'adresse voulue : le reste passe normalement.
        interception = reseau.addIntercept(
            new AddInterceptParameters(InterceptPhase.BEFORE_REQUEST_SENT)
                .urlStringPattern(Config.SITE + chemin));
    }

    /** Fin de la panne : le vrai serveur répond de nouveau. */
    @Override
    public void close() {
        reseau.removeIntercept(interception);
        reseau.close();
    }
}
