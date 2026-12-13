package gim.microservicio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Excluimos el usuario por defecto: la autenticación es stateless con JWT.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class MicroservicioRutinaApplication {

    public static void main(String[] args) {
        SpringApplication.run(MicroservicioRutinaApplication.class, args);
    }

}
