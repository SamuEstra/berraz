package api.scrapping.tiv_tecngest.service;

import api.scrapping.tiv_tecngest.config.DriverConfig;
import api.scrapping.tiv_tecngest.config.EnvConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class TivAuthService {

    private final DriverConfig driverConfig;
    private final EnvConfig envConfig;
    private WebDriver driver;

    public TivAuthService(DriverConfig driverConfig, EnvConfig envConfig) {
        this.driverConfig = driverConfig;
        this.envConfig = envConfig;
    }

    public WebDriver getAuthenticatedDriver() {
        if (this.driver == null) {
            System.out.println("🔄 Iniciando navegador...");
            this.driver = driverConfig.createDriver();
            login();
        } else {
            try {
                driver.getTitle();
            } catch (Exception e) {
                System.out.println("⚠️ Sesión cerrada. Reiniciando...");
                this.driver = driverConfig.createDriver();
                login();
            }
        }
        return this.driver;
    }

    private void login() {
        try {
            String url = envConfig.getTivLoginUrl();
            System.out.println("🔐 Navegando a: " + url);
            
            driver.get(url);

            // 1. Espera inicial de estabilidad (Ya la tenías)
            System.out.println("😴 Esperando 3 segundos para estabilidad...");
            Thread.sleep(3000); 

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

            System.out.println("👀 Buscando input usuario...");
            
            WebElement userField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginUsername")));
            WebElement passField = driver.findElement(By.id("loginPassword"));
            WebElement btnIngresar = driver.findElement(By.id("btnSubmit"));

            // --- SECUENCIA DE LOGIN CON DELAYS ---
            
            userField.click();
            userField.clear();
            userField.sendKeys(envConfig.getTivUser());
            
            // DELAY 1: 1.5 seg después del usuario
            Thread.sleep(1500); 

            passField.click();
            passField.clear();
            passField.sendKeys(envConfig.getTivPass());
            
            // DELAY 2: 1.5 seg después de la password
            Thread.sleep(1500); 

            System.out.println("🚀 Ingresando...");
            btnIngresar.click();

            // --- ESPERA DE REDIRECCIÓN ---
            // Usamos la lógica robusta que vimos antes
            wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/home/"),
                ExpectedConditions.urlContains("principal")
            ));
            System.out.println("✅ Login Exitoso.");

            // DELAY 3: 3 seg en el home antes de que el scraper tome el control
            System.out.println("☕ Tomando un café de 3 segundos en el Home...");
            Thread.sleep(3000);

        } catch (Exception e) {
            System.err.println("❌ Error Login: " + e.getMessage());
            if (driver != null) System.out.println("📍 URL Final: " + driver.getCurrentUrl());
            closeDriver();
            throw new RuntimeException("Fallo en login", e);
        }
    }

    public void closeDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}