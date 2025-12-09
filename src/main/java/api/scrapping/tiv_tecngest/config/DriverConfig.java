package api.scrapping.tiv_tecngest.config;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.context.annotation.Configuration;

@Configuration // Le dice a Spring que esto es configuración
public class DriverConfig {

    public WebDriver createDriver() {
        WebDriverManager.chromedriver().setup();
        
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        // options.addArguments("--headless"); // Descomentar para producción en MAGI
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
        options.addArguments("--start-maximized");
        // options.addArguments("--disable-blink-features=AutomationControlled"); // Truco anti-bot

        return new ChromeDriver(options);
    }
}