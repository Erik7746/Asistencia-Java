package pe.unaj.asistencia.justificaciones;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-asistencias-service", path = "/interno/asistencias")
interface AsistenciasFeign {
    @GetMapping("/sesiones/{sesionId}/estudiantes/{estudianteId}")
    Situacion situacion(@PathVariable("sesionId") Long sesionId,
                        @PathVariable("estudianteId") String estudianteId);

    record Situacion(String docenteId, boolean cerrada, String estado) {}
}
