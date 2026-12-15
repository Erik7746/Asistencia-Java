package pe.unaj.asistencia.usuarios;

import pe.unaj.asistencia.comun.SoporteWeb;
import org.springframework.context.annotation.Import;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Import(SoporteWeb.class)
public class MsUsuariosServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsUsuariosServiceApplication.class, args);
    }
}
