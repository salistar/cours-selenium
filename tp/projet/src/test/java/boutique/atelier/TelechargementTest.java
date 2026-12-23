package boutique.atelier;

import static org.junit.jupiter.api.Assertions.assertTrue;

import boutique.support.Config;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Le téléchargement demande des options à l'ouverture : ce test crée son propre navigateur. */
@Tag("atelier")
@DisplayName("Téléchargement")
class TelechargementTest {

    @Test
    @DisplayName("la facture arrive dans le dossier choisi")
    void facture(@TempDir Path dossier) throws IOException {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,900");
        options.setExperimentalOption("prefs", Map.of(
            "download.default_directory", dossier.toAbsolutePath().toString(),
            "download.prompt_for_download", false));
        WebDriver driver = new ChromeDriver(options);
        try {
            driver.get(Config.SITE + "/atelier");
            driver.findElement(By.id("facture")).click();
            Path fichier = dossier.resolve("facture.csv");
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> Files.exists(fichier));
            assertTrue(Files.readString(fichier).startsWith("produit;quantite;total"));
        } finally {
            driver.quit();
        }
    }
}
