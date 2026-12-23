package boutique.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import boutique.pages.ProduitsPage;
import boutique.support.AvecNavigateur;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.WebDriver;

@ExtendWith(AvecNavigateur.class)
@DisplayName("Recherche")
class RechercheTest {

    private ProduitsPage produits;

    @BeforeEach
    void ouvrirLesProduits(WebDriver driver) {
        produits = new ProduitsPage(driver).ouvrir();
    }

    @Test
    @DisplayName("sans recherche, les 4 produits sont affichés")
    void listeComplete() {
        assertEquals(List.of("Clavier", "Souris", "Écran", "Casque"), produits.noms());
    }

    @ParameterizedTest(name = "« {0} » trouve {1}")
    @CsvSource({ "clavier, Clavier", "SOUR, Souris", "asq, Casque" })
    void rechercheAvecResultat(String texte, String attendu) {
        assertEquals(List.of(attendu), produits.chercher(texte).noms());
    }

    @Test
    @DisplayName("une recherche sans résultat affiche un message")
    void rechercheSansResultat() {
        produits.chercher("imprimante");

        assertEquals(List.of(), produits.noms());
        assertEquals("Aucun produit trouvé.", produits.texteListe());
    }
}
