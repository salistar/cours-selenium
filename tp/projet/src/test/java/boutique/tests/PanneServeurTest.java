package boutique.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import boutique.pages.ProduitsPage;
import boutique.support.AvecNavigateur;
import boutique.support.FauxServeur;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;

@ExtendWith(AvecNavigateur.class)
@DisplayName("Panne du serveur")
class PanneServeurTest {

    @Test
    @DisplayName("une erreur 500 affiche « Produits indisponibles. »")
    void erreur500(WebDriver driver) {
        try (FauxServeur panne = new FauxServeur(driver, "/api/produits", 500)) {
            ProduitsPage produits = new ProduitsPage(driver).ouvrirSansAttendre();

            assertEquals("Produits indisponibles.", produits.messageErreur());
        }
    }
}
