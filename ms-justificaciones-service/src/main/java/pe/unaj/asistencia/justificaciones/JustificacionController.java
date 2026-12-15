package pe.unaj.asistencia.justificaciones;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static pe.unaj.asistencia.comun.SoporteWeb.USUARIO;

@RestController
class JustificacionController {
    private final JustificacionService servicio;
    private final JustificacionRepository justificaciones;

    JustificacionController(JustificacionService servicio, JustificacionRepository justificaciones) {
        this.servicio = servicio;
        this.justificaciones = justificaciones;
    }

    @PostMapping("/justificaciones")
    @ResponseStatus(HttpStatus.CREATED)
    Justificacion solicitar(@RequestHeader(USUARIO) String estudiante, @Valid @RequestBody NuevaSolicitud datos) {
        return servicio.solicitar(datos.sesionId(), estudiante, datos.motivo(), datos.evidencia());
    }

    @GetMapping("/justificaciones/mis-solicitudes")
    List<Justificacion> listarPropias(@RequestHeader(USUARIO) String estudiante) {
        return justificaciones.findByEstudianteIdOrderBySolicitadaEnDesc(estudiante);
    }

    @GetMapping("/justificaciones/pendientes")
    List<Justificacion> pendientes(@RequestHeader(USUARIO) String docente) {
        return justificaciones.findByDocenteIdAndEstadoOrderBySolicitadaEnAsc(docente, Justificacion.Estado.PENDIENTE);
    }

    @PatchMapping("/justificaciones/{id}/decision")
    Justificacion decidir(@PathVariable String id, @RequestHeader(USUARIO) String docente,
                          @Valid @RequestBody Decision datos) {
        return servicio.decidir(id, docente, datos.estado(), datos.observacion());
    }

    @GetMapping("/interno/justificaciones/sesiones/{sesionId}/aprobadas")
    List<String> aprobadas(@PathVariable Long sesionId) {
        return justificaciones.findBySesionIdAndEstado(sesionId, Justificacion.Estado.APROBADA)
                .stream().map(Justificacion::getEstudianteId).toList();
    }

    record NuevaSolicitud(@NotNull @Positive Long sesionId, @NotBlank @Size(max = 500) String motivo,
                           @Size(max = 1000) String evidencia) {}

    record Decision(@NotNull Justificacion.Estado estado, @Size(max = 500) String observacion) {}
}
