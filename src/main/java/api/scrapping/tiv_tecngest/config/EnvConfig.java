package api.scrapping.tiv_tecngest.config;

import io.github.cdimascio.dotenv.Dotenv;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración para cargar variables del archivo .env
 */
@Getter // <--- ESTO genera los getTivLoginUrl(), getTivUser(), etc.
@Configuration
public class EnvConfig {

    // --- 1. TU LÓGICA DE DOTENV (INTACTA) ---
    static {
        // Cargar el archivo .env desde la raíz del proyecto
        Dotenv dotenv = Dotenv.configure()
                .directory(".")
                .ignoreIfMissing()
                .load();

        // Transferir todas las variables del .env a las propiedades del sistema
        dotenv.entries().forEach(entry -> {
            System.setProperty(entry.getKey(), entry.getValue());
        });
    }

    // --- 2. LOS CAMPOS QUE FALTABAN (Para que funcionen los Getters) ---
    
    // Spring inyecta aquí el valor que tu Dotenv cargó en System Properties
    // Asegúrate de que en application.properties tengas: app.tiv.url=${TIV_LOGIN_URL}
    // O usa directamente @Value("${TIV_LOGIN_URL}") si prefieres.
    
    @Value("${app.tiv.url}") 
    private String tivLoginUrl; 

    @Value("${app.tiv.user}")
    private String tivUser;

    @Value("${app.tiv.pass}")
    private String tivPass;
}