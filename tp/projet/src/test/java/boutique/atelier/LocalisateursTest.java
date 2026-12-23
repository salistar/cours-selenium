package boutique.atelier;

import static org.openqa.selenium.support.locators.RelativeLocator.with;
import static org.junit.jupiter.api.Assertions.assertEquals;

import boutique.pages.ProduitsPage;
import boutique.support.AvecNavigateur;
import boutique.support.Config;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Vérifie les localisateurs montrés dans le module 4. */
@Tag("atelier")
@ExtendWith(AvecNavigateur.class)
@DisplayName("Localisateurs")
class LocalisateursTest {

    @ParameterizedTest(name = "CSS {0} : {1} résultat(s)")
    @CsvSource(delimiter = '|', textBlock = """
        [data-testid='produit']                 | 4
        [data-testid='produit'] h2              | 4
        button[aria-label^='Ajouter']           | 4
        button:not([disabled])                  | 3
        article:nth-child(2) h2                 | 1
        article:has(button[disabled])           | 1
        nav > a                                 | 3
        a[href$='panier']                       | 1
        """)
    void css(String selecteur, int attendu, WebDriver driver) {
        new ProduitsPage(driver).ouvrir();
        assertEquals(attendu, driver.findElements(By.cssSelector(selecteur)).size());
    }

    @ParameterizedTest(name = "XPath {0} : {1} résultat(s)")
    @CsvSource(delimiter = '|', textBlock = """
        //button[normalize-space()='Ajouter']                            | 3
        //h2[normalize-space()='Souris']/following-sibling::button       | 1
        //article[h2[normalize-space()='Casque']]//button[@disabled]     | 1
        //h2[contains(.,'cran')]/ancestor::article                       | 1
        (//article)[2]                                                   | 1
        """)
    void xpath(String chemin, int attendu, WebDriver driver) {
        new ProduitsPage(driver).ouvrir();
        assertEquals(attendu, driver.findElements(By.xpath(chemin)).size());
    }

    @Test
    @DisplayName("un point garde la recherche dans l'élément")
    void pointDevantXPath(WebDriver driver) {
        new ProduitsPage(driver).ouvrir();
        WebElement souris = driver.findElement(By.cssSelector("article:nth-child(2)"));
        System.out.println("Sans point : " + souris.findElement(By.xpath("//h2")).getText());
        System.out.println("Avec point : " + souris.findElement(By.xpath(".//h2")).getText());
        assertEquals("Souris", souris.findElement(By.xpath(".//h2")).getText());
    }

    @Test
    @DisplayName("localisateur relatif : le champ sous l'e-mail")
    void relatif(WebDriver driver) {
        driver.get(Config.SITE);
        WebElement champ = driver.findElement(with(By.tagName("input")).below(By.id("email")));
        assertEquals("mdp", champ.getDomAttribute("id"));
    }
}
