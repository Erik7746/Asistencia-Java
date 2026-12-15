package pe.unaj.asistencia.comun;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Configuration
@Import(ErroresWeb.class)
public class SoporteWeb {
    public static final String CLAVE_INTERNA = "X-Clave-Interna";
    public static final String USUARIO = "X-Usuario";

    @Bean
    OncePerRequestFilter accesoInterno(@Value("${asistencia.clave-interna}") String clave) {
        if (clave.isBlank()) {
            throw new IllegalArgumentException("La clave interna debe estar configurada");
        }

        byte[] esperada = clave.getBytes(StandardCharsets.UTF_8);
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                            FilterChain chain) throws IOException, ServletException {
                String enviada = request.getHeader(CLAVE_INTERNA);
                if (enviada == null || !MessageDigest.isEqual(esperada, enviada.getBytes(StandardCharsets.UTF_8))) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                chain.doFilter(request, response);
            }
        };
    }
}
