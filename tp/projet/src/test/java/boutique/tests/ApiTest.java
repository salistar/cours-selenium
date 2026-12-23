package boutique.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import boutique.support.Config;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Selenium pilote un navigateur, pas une API : on utilise ici le client HTTP de Java. */
@Tag("api")
@DisplayName("API")
class ApiTest {

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    @DisplayName("GET /api/produits renvoie 200 et du JSON")
    void listeDesProduits() throws Exception {
        URI adresse = URI.create(Config.SITE + "/api/produits");
        HttpRequest requete = HttpRequest.newBuilder(adresse).build();
        HttpResponse<String> reponse = client.send(requete, BodyHandlers.ofString());

        assertEquals(200, reponse.statusCode());
        String type = reponse.headers().firstValue("content-type").orElse("");
        assertTrue(type.startsWith("application/json"), "type reçu : " + type);
        assertTrue(reponse.body().contains("\"nom\":\"Clavier\",\"prix\":49.9"));
    }

    @Test
    @DisplayName("POST /api/connexion accepte le bon compte")
    void connexionAcceptee() throws Exception {
        assertEquals(200, connexion("testeur@example.com", "Secret123").statusCode());
    }

    @Test
    @DisplayName("POST /api/connexion refuse un mauvais mot de passe")
    void connexionRefusee() throws Exception {
        HttpResponse<String> reponse = connexion("testeur@example.com", "faux");

        assertEquals(401, reponse.statusCode());
        assertEquals("{\"erreur\":\"Identifiants incorrects\"}", reponse.body());
    }

    private HttpResponse<String> connexion(String email, String mdp) throws Exception {
        String json = "{\"email\":\"%s\",\"mdp\":\"%s\"}".formatted(email, mdp);
        HttpRequest requete = HttpRequest.newBuilder(URI.create(Config.SITE + "/api/connexion"))
            .header("content-type", "application/json")
            .POST(BodyPublishers.ofString(json))
            .build();
        return client.send(requete, BodyHandlers.ofString());
    }
}
