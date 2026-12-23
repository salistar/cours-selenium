package boutique.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import boutique.pages.PanierPage;
import boutique.pages.ProduitsPage;
import boutique.support.Navigateurs;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/** À NE PAS IMITER : un navigateur statique, partagé par tous les tests. Casse en parallèle. */
@Tag("demo")
@DisplayName("Démonstration : navigateur statique")
class DriverStatiqueTest {

    static WebDriver driver;

    @BeforeEach
    void ouvrir() { driver = Navigateurs.ouvrir(); }

    @AfterEach
    void fermer() { driver.quit(); }

    @Test
    @DisplayName("un clavier coûte 49,90 €")
    void clavier() { verifier("Clavier", "49,90 €"); }

    @Test
    @DisplayName("une souris coûte 19,90 €")
    void souris() { verifier("Souris", "19,90 €"); }

    @Test
    @DisplayName("un écran coûte 189,00 €")
    void ecran() { verifier("Écran", "189,00 €"); }

    private void verifier(String produit, String total) {
        new ProduitsPage(driver).ouvrir().ajouter(produit);
        assertEquals(total, new PanierPage(driver).ouvrir().total());
    }
}
