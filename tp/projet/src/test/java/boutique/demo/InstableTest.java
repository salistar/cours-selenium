package boutique.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import boutique.pages.ProduitsPage;
import boutique.support.AvecNavigateur;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;

/** Démonstration d'un test instable. Exclu par défaut (étiquette "demo"). */
@Tag("demo")
@ExtendWith(AvecNavigateur.class)
@DisplayName("Démonstration : instable et stable")
class InstableTest {

    @RepeatedTest(10)
    @DisplayName("MAUVAIS : pause fixe")
    void pauseFixe(WebDriver driver) throws InterruptedException {
        ProduitsPage produits = new ProduitsPage(driver).ouvrirSansAttendre();
        Thread.sleep(370); // Durée réglée exprès à la limite : parfois assez, parfois non.
        assertEquals(4, produits.noms().size());
    }

    @RepeatedTest(10)
    @DisplayName("BON : attente explicite")
    void attenteExplicite(WebDriver driver) {
        ProduitsPage produits = new ProduitsPage(driver).ouvrir(); // attend que la liste soit remplie
        assertEquals(4, produits.noms().size());
    }
}
