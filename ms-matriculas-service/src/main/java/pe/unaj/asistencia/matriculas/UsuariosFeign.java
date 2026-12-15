package pe.unaj.asistencia.matriculas;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-usuarios-service", path = "/interno/usuarios")
interface UsuariosFeign {
    @GetMapping("/{id}")
    Perfil buscar(@PathVariable("id") String id);

    record Perfil(String rol) {}
}
