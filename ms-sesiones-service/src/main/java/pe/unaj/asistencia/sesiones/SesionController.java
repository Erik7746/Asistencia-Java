package pe.unaj.asistencia.sesiones;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static pe.unaj.asistencia.comun.SoporteWeb.USUARIO;

@RestController
class SesionController {
    private final SesionRepository sesiones;
    private final CursosFeign cursos;

    SesionController(SesionRepository sesiones, CursosFeign cursos) {
        this.sesiones = sesiones;
        this.cursos = cursos;
    }

    @PostMapping("/sesiones")
    @ResponseStatus(HttpStatus.CREATED)
    Sesion abrir(@RequestHeader(USUARIO) String docente, @Valid @RequestBody NuevaSesion datos) {
        if (!docente.equals(cursos.buscar(datos.cursoId()).docenteId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El curso pertenece a otro docente");
        }
        return sesiones.save(new Sesion(datos.cursoId(), docente, datos.tema()));
    }

    @GetMapping("/sesiones")
    List<Sesion> listar(@RequestHeader(USUARIO) String docente) {
        return sesiones.findByDocenteIdOrderByAbiertaEnDesc(docente);
    }

    @GetMapping("/sesiones/{id}")
    Sesion buscarPropia(@PathVariable Long id, @RequestHeader(USUARIO) String docente) {
        Sesion sesion = buscar(id);
        if (!docente.equals(sesion.getDocenteId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La sesión pertenece a otro docente");
        }
        return sesion;
    }

    @GetMapping("/interno/sesiones/{id}")
    Sesion buscar(@PathVariable Long id) {
        return sesiones.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "La sesión no existe"));
    }

    record NuevaSesion(@NotNull @Positive Long cursoId, @Size(max = 150) String tema) {}
}
