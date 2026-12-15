package pe.unaj.asistencia.configserver;

import org.springframework.cloud.config.server.EnableConfigServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableConfigServer
public class MsConfigServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsConfigServerApplication.class, args);
    }
}
