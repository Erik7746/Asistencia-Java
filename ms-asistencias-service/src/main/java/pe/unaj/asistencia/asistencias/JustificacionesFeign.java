package pe.unaj.asistencia.asistencias;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "ms-justificaciones-service", path = "/interno/justificaciones")
interface JustificacionesFeign {
    @GetMapping("/sesiones/{sesionId}/aprobadas")
    List<String> aprobadas(@PathVariable("sesionId") Long sesionId);
}
