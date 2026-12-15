package pe.unaj.asistencia.cursos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
class CursoController {
    private final CarreraRepository carreras;
    private final CursoRepository cursos;
    private final UsuariosFeign usuarios;

    CursoController(CarreraRepository carreras, CursoRepository cursos, UsuariosFeign usuarios) {
        this.carreras = carreras;
        this.cursos = cursos;
        this.usuarios = usuarios;
    }

    @PostMapping("/carreras")
    @ResponseStatus(HttpStatus.CREATED)
    Carrera crearCarrera(@Valid @RequestBody NuevaCarrera datos) {
        return carreras.save(new Carrera(datos.nombre().strip()));
    }

    @GetMapping("/carreras")
    List<Carrera> listarCarreras() {
        return carreras.findAll();
    }

    @PostMapping("/cursos")
    @ResponseStatus(HttpStatus.CREATED)
    Curso crearCurso(@Valid @RequestBody NuevoCurso datos) {
        if (!carreras.existsById(datos.carreraId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La carrera no existe");
        }
        if (!"DOCENTE".equals(usuarios.buscar(datos.docenteId()).rol())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario indicado debe ser docente");
        }
        return cursos.save(new Curso(datos.nombre().strip(), datos.carreraId(), datos.semestre(),
                datos.periodo(), datos.docenteId()));
    }

    @GetMapping("/cursos")
    List<Curso> listarCursos() {
        return cursos.findAll();
    }

    @GetMapping({"/cursos/{id}", "/interno/cursos/{id}"})
    Curso buscar(@PathVariable Long id) {
        return cursos.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El curso no existe"));
    }

    record NuevaCarrera(@NotBlank @Size(max = 120) String nombre) {}

    record NuevoCurso(@NotBlank @Size(max = 120) String nombre,
                      @NotNull @Positive Long carreraId,
                      @NotNull Curso.Semestre semestre,
                      @NotBlank @Pattern(regexp = "[0-9]{4}-(I|II)") String periodo,
                      @NotBlank String docenteId) {}
}
