package boutique.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import boutique.pages.PanierPage;
import boutique.pages.ProduitsPage;
import boutique.support.AvecNavigateur;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

@ExtendWith(AvecNavigateur.class)
@DisplayName("Panier")
class PanierTest {

    @Test
    @Tag("fumee")
    @DisplayName("ajouter un produit met à jour le message et le compteur")
    void ajout(WebDriver driver) {
        ProduitsPage produits = new ProduitsPage(driver).ouvrir().ajouter("Clavier");

        assertEquals("Clavier ajouté au panier.", produits.statut());
        assertEquals(1, produits.compteurPanier());
    }

    @Test
    @DisplayName("un produit épuisé ne peut pas être ajouté")
    void produitEpuise(WebDriver driver) {
        WebElement bouton = new ProduitsPage(driver).ouvrir().bouton("Casque");

        assertEquals("Épuisé", bouton.getText());
        assertFalse(bouton.isEnabled());
    }

    @Test
    @DisplayName("le total additionne les lignes et les quantités")
    void total(WebDriver driver) {
        new ProduitsPage(driver).ouvrir().ajouter("Clavier").ajouter("Souris").ajouter("Clavier");

        PanierPage panier = new PanierPage(driver).ouvrir();

        assertEquals(List.of("Clavier × 2", "Souris × 1"), panier.lignes());
        assertEquals("119,70 €", panier.total());
    }

    @Test
    @DisplayName("vider le panier remet tout à zéro")
    void panierVide(WebDriver driver) {
        new ProduitsPage(driver).ouvrir().ajouter("Souris");

        PanierPage panier = new PanierPage(driver).ouvrir().vider();

        assertEquals("Votre panier est vide.", panier.contenu());
        assertEquals(0, panier.compteurPanier());
    }
}
