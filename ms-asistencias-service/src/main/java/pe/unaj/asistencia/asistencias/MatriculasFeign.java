package pe.unaj.asistencia.asistencias;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "ms-matriculas-service", path = "/interno/matriculas")
interface MatriculasFeign {
    @GetMapping("/{cursoId}")
    List<String> estudiantes(@PathVariable("cursoId") Long cursoId, @RequestParam("corte") String corte);

    @GetMapping("/{cursoId}/{estudianteId}")
    boolean matriculado(@PathVariable("cursoId") Long cursoId, @PathVariable("estudianteId") String estudianteId,
                        @RequestParam("corte") String corte);
}
