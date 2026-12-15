package pe.unaj.asistencia.asistencias;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(name = "ms-usuarios-service", path = "/interno/usuarios")
interface UsuariosFeign {
    @PostMapping("/nombres")
    Map<String, String> nombres(@RequestBody List<String> ids);
}
