package boutique.tests;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import boutique.pages.ConnexionPage;
import boutique.support.AvecNavigateur;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.openqa.selenium.WebDriver;

@ExtendWith(AvecNavigateur.class)
@DisplayName("Connexion")
class ConnexionTest {

    @Test
    @Tag("fumee")
    @DisplayName("un compte valide arrive sur les produits")
    void connexionReussie(WebDriver driver) {
        new ConnexionPage(driver).ouvrir().connecter("testeur@example.com", "Secret123");

        assertEquals("Produits | Boutique TP", driver.getTitle());
    }

    @ParameterizedTest(name = "refus : {2}")
    @CsvFileSource(resources = "/connexions-refusees.csv", numLinesToSkip = 1)
    void connexionRefusee(String email, String motDePasse, String cas, WebDriver driver) {
        ConnexionPage page = new ConnexionPage(driver).ouvrir().envoyer(email, motDePasse);

        assertEquals("E-mail ou mot de passe incorrect.", page.messageErreur());
        assertEquals("Connexion | Boutique TP", driver.getTitle());
    }

    @Test
    @DisplayName("champs vides : le navigateur bloque l'envoi")
    void champsVides(WebDriver driver) {
        ConnexionPage page = new ConnexionPage(driver).ouvrir().envoyer("", "");

        assertAll(
            () -> assertFalse(page.emailValide(), "l'e-mail vide doit être invalide"),
            () -> assertFalse(page.motDePasseValide(), "le mot de passe vide doit être invalide"),
            () -> assertTrue(page.aucuneErreurAffichee(), "le serveur ne doit pas être appelé"),
            () -> assertEquals("Connexion | Boutique TP", driver.getTitle()));
    }
}
