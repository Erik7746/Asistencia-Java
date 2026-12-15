package pe.unaj.asistencia.justificaciones;

import pe.unaj.asistencia.comun.SoporteWeb;
import org.springframework.context.annotation.Import;
import pe.unaj.asistencia.comun.SoporteFeign;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableFeignClients(defaultConfiguration = SoporteFeign.class)
@Import(SoporteWeb.class)
public class MsJustificacionesServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsJustificacionesServiceApplication.class, args);
    }
}
