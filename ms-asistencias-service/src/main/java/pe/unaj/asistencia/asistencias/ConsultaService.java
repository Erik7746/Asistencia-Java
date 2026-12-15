package pe.unaj.asistencia.asistencias;

import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
class ConsultaService {
    private final RegistroService registro;
    private final SesionesFeign sesiones;
    private final MatriculasFeign matriculas;
    private final UsuariosFeign usuarios;
    private final JustificacionesFeign justificaciones;
    private final MarcaRepository marcas;
    private final CierreSesionRepository cierres;
    private final CircuitBreakerFactory<?, ?> circuitos;

    ConsultaService(RegistroService registro, SesionesFeign sesiones, MatriculasFeign matriculas,
                    UsuariosFeign usuarios, JustificacionesFeign justificaciones, MarcaRepository marcas,
                    CierreSesionRepository cierres, CircuitBreakerFactory<?, ?> circuitos) {
        this.registro = registro;
        this.sesiones = sesiones;
        this.matriculas = matriculas;
        this.usuarios = usuarios;
        this.justificaciones = justificaciones;
        this.marcas = marcas;
        this.cierres = cierres;
        this.circuitos = circuitos;
    }

    Resumen resumen(Long sesionId, String docente) {
        var sesion = registro.sesionDelDocente(sesionId, docente);
        Optional<CierreSesion> cierre = cierres.findById(sesionId);
        List<String> inscritos = matriculas.estudiantes(sesion.cursoId(), sesion.abiertaEn().toString());
        Map<String, Marca> porEstudiante = marcas.findBySesionId(sesionId).stream()
                .collect(Collectors.toMap(Marca::getEstudianteId, Function.identity()));
        Map<String, String> nombres = nombres(inscritos);
        Optional<Set<String>> aprobadas = aprobadas(sesionId, cierre.isPresent());

        List<Fila> filas = inscritos.stream().sorted().map(id ->
                new Fila(id, nombres.get(id), estado(porEstudiante.get(id), cierre.isPresent(), id, aprobadas)))
                .toList();
        return new Resumen(sesionId, cierre.isPresent() ? "CERRADA" : "ABIERTA",
                cierre.map(CierreSesion::getCerradaEn).orElse(null), aprobadas.isPresent(), filas);
    }

    Fila propia(Long sesionId, String estudiante) {
        Situacion situacion = situacion(sesionId, estudiante);
        String estado = situacion.estado();
        if ("AUSENTE".equals(estado)) {
            var aprobadas = aprobadas(sesionId, true);
            estado = estado(null, true, estudiante, aprobadas);
        }
        return new Fila(estudiante, nombres(List.of(estudiante)).get(estudiante), estado);
    }

    Situacion situacion(Long sesionId, String estudiante) {
        var sesion = sesiones.buscar(sesionId);
        registro.comprobarMatricula(sesion, estudiante);
        boolean cerrada = cierres.existsById(sesionId);
        Marca marca = marcas.findBySesionIdAndEstudianteId(sesionId, estudiante).orElse(null);
        return new Situacion(sesion.docenteId(), cerrada, estado(marca, cerrada, estudiante, Optional.of(Set.of())));
    }

    private Map<String, String> nombres(List<String> inscritos) {
        if (inscritos.isEmpty()) {
            return Map.of();
        }
        return circuitos.create("nombres").run(() -> usuarios.nombres(inscritos), fallo -> Map.of());
    }

    private Optional<Set<String>> aprobadas(Long sesionId, boolean cerrada) {
        if (!cerrada) {
            return Optional.of(Set.of());
        }
        return circuitos.create("justificaciones").run(
                () -> Optional.of(Set.copyOf(justificaciones.aprobadas(sesionId))),
                fallo -> Optional.empty());
    }

    private String estado(Marca marca, boolean cerrada, String estudiante, Optional<Set<String>> aprobadas) {
        if (marca != null) {
            return marca.getEstado().name();
        }
        if (!cerrada) {
            return "SIN_MARCA";
        }
        if (aprobadas.isEmpty()) {
            return "AUSENTE_JUSTIFICACION_NO_DISPONIBLE";
        }
        return aprobadas.get().contains(estudiante) ? "AUSENCIA_JUSTIFICADA" : "AUSENTE";
    }

    record Resumen(Long sesionId, String estadoSesion, Instant cerradaEn,
                   boolean justificacionesDisponibles, List<Fila> estudiantes) {}
    record Fila(String estudianteId, String nombre, String estado) {}
    record Situacion(String docenteId, boolean cerrada, String estado) {}
}
