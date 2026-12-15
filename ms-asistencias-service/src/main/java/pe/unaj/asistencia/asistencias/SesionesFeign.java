package pe.unaj.asistencia.asistencias;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.Instant;

@FeignClient(name = "ms-sesiones-service", path = "/interno/sesiones")
interface SesionesFeign {
    @GetMapping("/{id}")
    Sesion buscar(@PathVariable("id") Long id);

    record Sesion(Long id, Long cursoId, String docenteId, Instant abiertaEn) {}
}
