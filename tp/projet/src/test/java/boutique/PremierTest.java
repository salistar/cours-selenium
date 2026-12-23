package boutique;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

class PremierTest {

    @Test
    void laPageDeConnexionSOuvre() {
        String site = System.getenv().getOrDefault("URL_SITE", "http://localhost:4300");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,900");
        WebDriver driver = new ChromeDriver(options);
        try {
            driver.get(site);
            assertEquals("Connexion | Boutique TP", driver.getTitle());
            assertEquals("Connexion", driver.findElement(By.tagName("h1")).getText());
        } finally {
            driver.quit();
        }
    }
}
