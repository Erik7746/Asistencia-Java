package pe.unaj.asistencia.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.web.server.SecurityWebFilterChain;

import java.security.Principal;

@Configuration
@EnableWebFluxSecurity
class SeguridadGateway {
    @Bean
    SecurityWebFilterChain permisos(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(Customizer.withDefaults())
                .authorizeExchange(rutas -> rutas
                        .pathMatchers("/usuarios/**", "/carreras/**", "/cursos/**", "/matriculas/**")
                            .hasRole("ADMIN")
                        .pathMatchers("/sesiones/**", "/asistencias/sesiones/**")
                            .hasRole("DOCENTE")
                        .pathMatchers(HttpMethod.PUT, "/asistencias/*/*")
                            .hasRole("DOCENTE")
                        .pathMatchers(HttpMethod.GET, "/asistencias/mis-registros/**")
                            .hasRole("ESTUDIANTE")
                        .pathMatchers(HttpMethod.POST, "/justificaciones")
                            .hasRole("ESTUDIANTE")
                        .pathMatchers(HttpMethod.GET, "/justificaciones/mis-solicitudes")
                            .hasRole("ESTUDIANTE")
                        .pathMatchers(HttpMethod.GET, "/justificaciones/pendientes")
                            .hasRole("DOCENTE")
                        .pathMatchers(HttpMethod.PATCH, "/justificaciones/*/decision")
                            .hasRole("DOCENTE")
                        .anyExchange().denyAll())
                .build();
    }

    @Bean
    MapReactiveUserDetailsService cuentas(
            @Value("${asistencia.cuentas.admin}") String admin,
            @Value("${asistencia.cuentas.docente}") String docente,
            @Value("${asistencia.cuentas.ana}") String ana,
            @Value("${asistencia.cuentas.luis}") String luis,
            @Value("${asistencia.cuentas.carla}") String carla) {
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        return new MapReactiveUserDetailsService(
                User.withUsername("admin").password(encoder.encode(admin)).roles("ADMIN").build(),
                User.withUsername("docente").password(encoder.encode(docente)).roles("DOCENTE").build(),
                User.withUsername("ana").password(encoder.encode(ana)).roles("ESTUDIANTE").build(),
                User.withUsername("luis").password(encoder.encode(luis)).roles("ESTUDIANTE").build(),
                User.withUsername("carla").password(encoder.encode(carla)).roles("ESTUDIANTE").build());
    }

    @Bean
    GlobalFilter identidadInterna(@Value("${asistencia.clave-interna}") String clave) {
        if (clave.isBlank()) {
            throw new IllegalArgumentException("La clave interna debe estar configurada");
        }

        return (exchange, chain) -> exchange.getPrincipal().map(Principal::getName).flatMap(usuario -> {
            var request = exchange.getRequest().mutate().headers(headers -> {
                headers.remove(HttpHeaders.AUTHORIZATION);
                headers.set("X-Usuario", usuario);
                headers.set("X-Clave-Interna", clave);
            }).build();
            return chain.filter(exchange.mutate().request(request).build());
        });
    }
}
