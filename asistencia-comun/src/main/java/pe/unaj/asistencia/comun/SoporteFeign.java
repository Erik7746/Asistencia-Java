package pe.unaj.asistencia.comun;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class SoporteFeign {
    @Bean
    RequestInterceptor autenticacionInterna(@Value("${asistencia.clave-interna}") String clave) {
        return request -> request.header(SoporteWeb.CLAVE_INTERNA, clave);
    }
}
