package pe.unaj.asistencia.usuarios;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
class UsuarioController {
    private final UsuarioRepository usuarios;

    UsuarioController(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    Usuario crear(@Valid @RequestBody NuevoUsuario datos) {
        if (usuarios.existsById(datos.id())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        }
        return usuarios.save(new Usuario(datos.id(), datos.nombre(), datos.rol()));
    }

    @GetMapping("/usuarios")
    List<Usuario> listar() {
        return usuarios.findAll();
    }

    @GetMapping({"/usuarios/{id}", "/interno/usuarios/{id}"})
    Usuario buscar(@PathVariable String id) {
        return usuarios.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe"));
    }

    @PostMapping("/interno/usuarios/nombres")
    Map<String, String> nombres(@RequestBody List<String> ids) {
        return usuarios.findAllById(ids).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNombre));
    }

    record NuevoUsuario(@NotBlank @Pattern(regexp = "[a-z][a-z0-9._-]{1,49}") String id,
                        @NotBlank @Size(max = 120) String nombre,
                        @NotNull Usuario.Rol rol) {}
}
