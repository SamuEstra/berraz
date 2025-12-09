package api.scrapping.tiv_tecngest.property.service;

import api.scrapping.tiv_tecngest.property.model.dto.PropertyDTO;
import api.scrapping.tiv_tecngest.property.repository.PropertyRepository;
import api.scrapping.tiv_tecngest.service.TivAuthService;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TivScraperWebService {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private TivAuthService tivAuthService;

    private static final String SEARCH_URL = "https://crm.tiv.com.ar/buscador/";

    public List<PropertyDTO> executeScraping(Integer filterType) {
        List<PropertyDTO> scrapedProperties = new ArrayList<>();
        int limit = 25;

        WebDriver driver = null;
        try {
            // Obtener el driver autenticado del TivAuthService
            driver = tivAuthService.getAuthenticatedDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

            // NAVEGAR
            navegarAlBuscador(driver, wait);
            aplicarFiltro(driver, wait, filterType != null ? filterType : 1);

            // GRID
            activarVistaGrilla(driver, wait);

            // ITERAR
            System.out.println("🏁 Iniciando iteración de las primeras " + limit + " propiedades...");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gridListadoInmueble")));
            List<WebElement> cards = driver.findElements(By.cssSelector(".grid-item"));
            System.out.println("-> Tarjetas detectadas: " + cards.size());

            String originalWindow = driver.getWindowHandle();

            // --- INICIO DEL BUCLE ---
            for (int i = 0; i < Math.min(cards.size(), limit); i++) {
                try {
                    // Re-localizamos el contenedor en cada vuelta para evitar
                    // StaleElementReferenceException
                    WebElement container = driver.findElement(By.id("gridListadoInmueble"));
                    WebElement card = container.findElements(By.cssSelector(".grid-item")).get(i);
                    WebElement btnFicha = card.findElement(By.cssSelector(".btn-ver-ficha"));
                    String tivId = btnFicha.getAttribute("data-value");
                    String detailUrl = btnFicha.getAttribute("href");

                    if (propertyRepository.existsByTivId(tivId)) {
                        System.out.println("⏭️ Propiedad " + tivId + " ya existe en BD. Saltando.");
                        continue;
                    }

                    System.out.println("🔎 (" + (i + 1) + "/" + limit + ") Ficha: " + tivId);
                    btnFicha.click();

                    wait.until(ExpectedConditions.numberOfWindowsToBe(2));
                    for (String handle : driver.getWindowHandles()) {
                        if (!handle.equals(originalWindow))
                            driver.switchTo().window(handle);
                    }

                    System.out.println("⏳ (Ficha Nueva) Cargando...");
                    sleep(4000);

                    PropertyDTO dto = extraerDetalleFicha(driver, tivId, detailUrl);
                    scrapedProperties.add(dto);

                    System.out.println("✅ OK. Cerrando Pestaña.");
                    driver.close(); // Cierra SOLO la pestaña actual
                    driver.switchTo().window(originalWindow); // Regresa a la lista
                    sleep(2000);

                } catch (Exception e) {
                    System.err.println("⚠️ Error en item " + i + ": " + e.getMessage());
                    // Importante: Si falla una ficha, intentamos volver a la ventana principal para
                    // seguir
                    try {
                        if (driver.getWindowHandles().size() > 1) {
                            driver.close();
                            driver.switchTo().window(originalWindow);
                        }
                    } catch (Exception ex) {
                        /* Ignorar */ }
                }
            } // --- FIN DEL BUCLE --- (Aquí es donde debía terminar antes)

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // --- AHORA SÍ: ESTO SE EJECUTA AL FINAL DE TODO EL PROCESO ---
            System.out.println("🛑 Scraping finalizado (Todas las iteraciones). Cerrando navegador.");
            tivAuthService.closeDriver();
        }

        return scrapedProperties;
    }

    // ==========================================
    // LÓGICA DE EXTRACCIÓN (FIX PRECIO Y TAGS)
    // ==========================================
    private PropertyDTO extraerDetalleFicha(WebDriver driver, String tivId, String url) {
        PropertyDTO dto = new PropertyDTO();
        dto.setTivId(tivId);

        try {
            // Ancla de seguridad
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.presenceOfElementLocated(By.tagName("h2")));

            // --- 1. TÍTULO Y CÓDIGOS ---
            try {
                WebElement h2 = driver.findElement(By.cssSelector("h2.block-title"));
                String rawTitle = h2.getText();

                String code = "";
                String netCode = "";
                try {
                    code = h2.findElement(By.cssSelector(".label-warning")).getText();
                    dto.setCode(cleanString(code));
                } catch (Exception e) {
                }
                try {
                    netCode = h2.findElement(By.cssSelector(".label-default")).getText();
                    dto.setNetworkCode(cleanString(netCode));
                } catch (Exception e) {
                }

                String subtitleRaw = "";
                try {
                    subtitleRaw = cleanString(
                            driver.findElement(By.xpath("//a[contains(@href,'emprendimiento')]")).getText());
                } catch (Exception e) {
                }

                String cleanTitle = rawTitle.replace(code != null ? code : "", "")
                        .replace(netCode != null ? netCode : "", "")
                        .replace(subtitleRaw != null ? subtitleRaw : "", "")
                        .replaceAll("[\n\r]", " ")
                        .trim();

                if (cleanTitle.startsWith("-"))
                    cleanTitle = cleanTitle.substring(1).trim();
                if (cleanTitle.isEmpty() && subtitleRaw != null)
                    cleanTitle = subtitleRaw;
                else if (subtitleRaw != null && !cleanTitle.contains(subtitleRaw))
                    cleanTitle += " " + subtitleRaw;

                dto.setTitle(cleanString(cleanTitle.isEmpty() ? "Propiedad " + tivId : cleanTitle));
            } catch (Exception e) {
                dto.setTitle("Propiedad " + tivId);
            }

            // --- 2. ADDRESS ---
            try {
                WebElement addressBlock = driver.findElement(By.tagName("address"));
                String fullText = addressBlock.getText();
                String[] lines = fullText.split("\n");

                if (lines.length > 0)
                    dto.setType(cleanString(lines[0]));
                if (lines.length > 1)
                    dto.setLocation(cleanString(lines[1]));

                for (WebElement tt : addressBlock.findElements(By.cssSelector("[data-toggle='tooltip']"))) {
                    String label = tt.getAttribute("data-original-title").toLowerCase();
                    String val = cleanString(tt.getText());
                    if (label.contains("antigüedad"))
                        dto.setAntiquity(val);
                    else if (label.contains("estado"))
                        dto.setCondition(val);
                    else if (label.contains("orientación"))
                        dto.setOrientation(val);
                    else if (label.contains("expensas"))
                        dto.setExpenses(val);
                    else if (label.contains("zonificación"))
                        dto.setZoning(val);
                }
                try {
                    dto.setDescription(cleanString(addressBlock.findElement(By.tagName("blockquote")).getText()));
                } catch (Exception e) {
                }

                List<String> tags = new ArrayList<>();
                try {
                    for (WebElement t : driver.findElements(By.cssSelector(".tagsinput .tag span"))) {
                        tags.add(cleanString(t.getText()));
                    }
                } catch (Exception e) {
                }
                dto.setTags(tags);
            } catch (Exception e) {
            }

            // --- 3. PRECIOS (LÓGICA REGEX - INTACTA) ---
            try {
                WebElement pPrice = driver.findElement(By.cssSelector(".table-borderless p.font-w600"));
                String priceRaw = pPrice.getText().trim();

                // Regex Moneda
                Pattern pCurrency = Pattern.compile("^([^0-9]+)");
                Matcher mCurrency = pCurrency.matcher(priceRaw);
                if (mCurrency.find())
                    dto.setCurrency(cleanString(mCurrency.group(1)));

                // Regex Valor
                String amountStr = priceRaw.replaceAll("[^0-9.,]", "").replace(".", "").replace(",", ".");
                if (!amountStr.isEmpty())
                    dto.setPrice(new BigDecimal(amountStr));

                try {
                    dto.setOperationType(cleanString(
                            driver.findElement(By.xpath("//small[contains(@class,'pull-right')]")).getText()));
                } catch (Exception e) {
                }
            } catch (Exception e) {
                System.out.println("⚠️ Error Precio: " + e.getMessage());
            }

            // --- 4. SUPERFICIES (BARRIDO TOTAL DE FILAS) ---
            try {
                // CAMBIO: Buscamos TODAS las filas <tr> de la página.
                // No importa dónde estén. Si dicen "Sup", nos sirven.
                List<WebElement> allRows = driver.findElements(By.tagName("tr"));
                Map<String, String> otherAreas = new HashMap<>();

                for (WebElement row : allRows) {
                    // Sacamos las celdas
                    List<WebElement> cols = row.findElements(By.tagName("td"));

                    // Solo nos interesan filas con exactamente 2 columnas (Label - Valor)
                    if (cols.size() == 2) {
                        // Usamos innerText para evitar problemas de visibilidad
                        String label = cols.get(0).getAttribute("innerText").toLowerCase()
                                .replace(".", "").replace(":", "").trim();
                        String valRaw = cleanString(cols.get(1).getAttribute("innerText"));

                        // FILTRO MÁGICO: Solo si el label contiene "sup" (de Superficie)
                        if (valRaw != null && label.contains("sup")) {
                            if (label.contains("total"))
                                dto.setTotalArea(valRaw);
                            else if (label.contains("cubierta") && !label.contains("semi"))
                                dto.setCoveredArea(valRaw);
                            else if (label.contains("lote") || label.contains("terreno"))
                                dto.setLandArea(valRaw);
                            else
                                otherAreas.put(label, valRaw);
                        }
                    }
                }
                dto.setOtherAreas(otherAreas);
            } catch (Exception e) {
                System.out.println("⚠️ Error Superficies: " + e.getMessage());
            }

            // --- 5. ICONOS HABITABILIDAD ---
            try {
                List<WebElement> iconContainers = driver
                        .findElements(By.cssSelector(".block-content .row.items-push > div[data-toggle='tooltip']"));
                for (WebElement container : iconContainers) {
                    String label = container.getAttribute("data-original-title").toLowerCase();
                    String valStr = container.getAttribute("innerText").replaceAll("[^0-9]", "");
                    Integer val = (!valStr.isEmpty()) ? Integer.parseInt(valStr) : null;

                    if (label.contains("ambientes"))
                        dto.setRooms(val);
                    else if (label.contains("dormitorios"))
                        dto.setBedrooms(val);
                    else if (label.contains("baños"))
                        dto.setBathrooms(val);
                    else if (label.contains("cocheras"))
                        dto.setGarages(val);
                    else if (label.contains("pax"))
                        dto.setPax(val);
                }
            } catch (Exception e) {
            }

            // --- 6. ADICIONALES (CHECK UNIVERSAL) ---
            List<String> amenities = new ArrayList<>();
            try {
                List<WebElement> checkIcons = driver.findElements(By.cssSelector("i.fa-check, i.si-check"));
                for (WebElement icon : checkIcons) {
                    try {
                        WebElement parent = icon.findElement(By.xpath(".."));
                        String txt = cleanString(parent.getAttribute("innerText"));
                        if (txt != null && txt.length() > 2 && !txt.toLowerCase().contains("publicado")) {
                            if (!amenities.contains(txt))
                                amenities.add(txt);
                        }
                    } catch (Exception ex) {
                    }
                }
            } catch (Exception e) {
            }
            dto.setAmenities(amenities);

            // --- 7. DETALLES ---
            Map<String, String> details = new HashMap<>();
            try {
                List<WebElement> groups = driver.findElements(By.cssSelector(".form-material"));
                for (WebElement g : groups) {
                    try {
                        String k = g.findElement(By.tagName("label")).getText().trim();
                        String v = cleanString(g.findElement(By.cssSelector(".form-control")).getText());
                        if (v != null)
                            details.put(k, v);
                    } catch (Exception ex) {
                    }
                }
            } catch (Exception e) {
            }
            dto.setDetails(details);

        } catch (Exception e) {
            System.err.println("❌ Error FATAL extrayendo ficha: " + e.getMessage());
            e.printStackTrace();
        }
        return dto;
    }

    // --- MÉTODOS DE SOPORTE ---
    private void navegarAlBuscador(WebDriver driver, WebDriverWait wait) {
        System.out.println("🔵 Yendo al Buscador...");
        driver.get(SEARCH_URL);
        sleep(1500);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.className("block-options-simple")));
    }

    private void aplicarFiltro(WebDriver driver, WebDriverWait wait, int filterVal) {
        System.out.println("🔵 Aplicando filtro: " + filterVal);
        By activoSelector = By.cssSelector("input.chk-estado-operacion[value='" + filterVal + "']");
        WebElement check = wait.until(ExpectedConditions.presenceOfElementLocated(activoSelector));
        if (!check.isSelected())
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", check);
        sleep(1000);
        WebElement btnBuscar = driver.findElement(By.cssSelector("button.btn-nueva-busqueda"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnBuscar);
        System.out.println("🔎 Buscando... (Esperando 5s)");
        sleep(5000);
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("tableListadoInmueble")));
        } catch (Exception e) {
        }
    }

    private void activarVistaGrilla(WebDriver driver, WebDriverWait wait) {
        System.out.println("🔵 Activando Grilla (Modo Cirugía)...");
        try {
            String showGrid = "var grid = document.getElementById('gridListadoInmueble'); if(grid) { grid.classList.remove('hidden'); grid.style.display = 'block'; }";
            String hideList = "var list = document.getElementById('tableListadoInmueble'); if(list) { list.style.display = 'none'; }";
            ((JavascriptExecutor) driver).executeScript(showGrid);
            ((JavascriptExecutor) driver).executeScript(hideList);
            sleep(1000);
            System.out.println("✅ Grilla visible a la fuerza.");
        } catch (Exception e) {
            System.out.println("❌ Falló la cirugía: " + e.getMessage());
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (Exception e) {
        }
    }

    private String cleanString(String input) {
        if (input == null)
            return null;
        String cleaned = input.replaceAll("[\\u00A0\\s]+", " ").trim();
        return cleaned.isEmpty() || cleaned.equals("-") ? null : cleaned;
    }
}