package pe.unaj.asistencia.matriculas;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@RestController
class MatriculaController {
    private final MatriculaRepository matriculas;
    private final CursosFeign cursos;
    private final UsuariosFeign usuarios;

    MatriculaController(MatriculaRepository matriculas, CursosFeign cursos, UsuariosFeign usuarios) {
        this.matriculas = matriculas;
        this.cursos = cursos;
        this.usuarios = usuarios;
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    Matricula crear(@Valid @RequestBody NuevaMatricula datos) {
        cursos.buscar(datos.cursoId());
        if (!"ESTUDIANTE".equals(usuarios.buscar(datos.estudianteId()).rol())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario indicado debe ser estudiante");
        }
        return matriculas.save(new Matricula(datos.cursoId(), datos.estudianteId()));
    }

    @GetMapping("/matriculas")
    List<Matricula> listar(@RequestParam Long cursoId) {
        return matriculas.findByCursoId(cursoId);
    }

    @GetMapping("/interno/matriculas/{cursoId}")
    List<String> estudiantes(@PathVariable Long cursoId,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant corte) {
        return matriculas.findByCursoIdAndRegistradaEnLessThanEqual(cursoId, corte)
                .stream().map(Matricula::getEstudianteId).toList();
    }

    @GetMapping("/interno/matriculas/{cursoId}/{estudianteId}")
    boolean matriculado(@PathVariable Long cursoId, @PathVariable String estudianteId,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant corte) {
        return matriculas.existsByCursoIdAndEstudianteIdAndRegistradaEnLessThanEqual(
                cursoId, estudianteId, corte);
    }

    record NuevaMatricula(@NotNull @Positive Long cursoId, @NotBlank String estudianteId) {}
}
