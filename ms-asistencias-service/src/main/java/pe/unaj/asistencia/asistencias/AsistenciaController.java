package pe.unaj.asistencia.asistencias;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

import static pe.unaj.asistencia.comun.SoporteWeb.USUARIO;

@RestController
class AsistenciaController {
    private final RegistroService registro;
    private final ConsultaService consultas;

    AsistenciaController(RegistroService registro, ConsultaService consultas) {
        this.registro = registro;
        this.consultas = consultas;
    }

    @PutMapping("/asistencias/{sesionId}/{estudianteId}")
    Marca marcar(@PathVariable Long sesionId, @PathVariable String estudianteId,
                 @RequestHeader(USUARIO) String docente, @Valid @RequestBody NuevaMarca datos) {
        return registro.marcar(sesionId, estudianteId, docente, datos.estado());
    }

    @PatchMapping("/asistencias/sesiones/{sesionId}/cierre")
    CierreSesion cerrar(@PathVariable Long sesionId, @RequestHeader(USUARIO) String docente) {
        return registro.cerrar(sesionId, docente);
    }

    @GetMapping("/asistencias/sesiones/{sesionId}")
    ConsultaService.Resumen resumen(@PathVariable Long sesionId, @RequestHeader(USUARIO) String docente) {
        return consultas.resumen(sesionId, docente);
    }

    @GetMapping("/asistencias/mis-registros/{sesionId}")
    ConsultaService.Fila miAsistencia(@PathVariable Long sesionId, @RequestHeader(USUARIO) String estudiante) {
        return consultas.propia(sesionId, estudiante);
    }

    @GetMapping("/interno/asistencias/sesiones/{sesionId}/estudiantes/{estudianteId}")
    ConsultaService.Situacion situacion(@PathVariable Long sesionId, @PathVariable String estudianteId) {
        return consultas.situacion(sesionId, estudianteId);
    }

    record NuevaMarca(@NotNull Marca.Estado estado) {}
}
