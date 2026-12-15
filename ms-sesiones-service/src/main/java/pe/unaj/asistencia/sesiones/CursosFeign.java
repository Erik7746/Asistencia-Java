package pe.unaj.asistencia.sesiones;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-cursos-service", path = "/interno/cursos")
interface CursosFeign {
    @GetMapping("/{id}")
    Curso buscar(@PathVariable("id") Long id);

    record Curso(String docenteId) {}
}
