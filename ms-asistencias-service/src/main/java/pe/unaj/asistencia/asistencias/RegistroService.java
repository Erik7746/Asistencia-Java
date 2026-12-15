package pe.unaj.asistencia.asistencias;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class RegistroService {
    private final SesionesFeign sesiones;
    private final MatriculasFeign matriculas;
    private final MarcaRepository marcas;
    private final CierreSesionRepository cierres;
    private final JdbcTemplate jdbc;

    RegistroService(SesionesFeign sesiones, MatriculasFeign matriculas, MarcaRepository marcas,
                    CierreSesionRepository cierres, JdbcTemplate jdbc) {
        this.sesiones = sesiones;
        this.matriculas = matriculas;
        this.marcas = marcas;
        this.cierres = cierres;
        this.jdbc = jdbc;
    }

    @Transactional
    public Marca marcar(Long sesionId, String estudianteId, String docente, Marca.Estado estado) {
        var sesion = sesionDelDocente(sesionId, docente);
        comprobarMatricula(sesion, estudianteId);
        bloquearSesion(sesionId);

        if (cierres.existsById(sesionId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La sesión ya está cerrada");
        }

        Marca marca = marcas.findBySesionIdAndEstudianteId(sesionId, estudianteId)
                .orElseGet(() -> new Marca(sesionId, estudianteId, estado));
        marca.cambiarEstado(estado);
        return marcas.save(marca);
    }

    @Transactional
    public CierreSesion cerrar(Long sesionId, String docente) {
        sesionDelDocente(sesionId, docente);
        bloquearSesion(sesionId);
        return cierres.findById(sesionId).orElseGet(() -> cierres.save(new CierreSesion(sesionId)));
    }

    SesionesFeign.Sesion sesionDelDocente(Long sesionId, String docente) {
        var sesion = sesiones.buscar(sesionId);
        if (!docente.equals(sesion.docenteId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La sesión pertenece a otro docente");
        }
        return sesion;
    }

    void comprobarMatricula(SesionesFeign.Sesion sesion, String estudiante) {
        if (!matriculas.matriculado(sesion.cursoId(), estudiante, sesion.abiertaEn().toString())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "El estudiante no estaba matriculado al abrir la sesión");
        }
    }

    private void bloquearSesion(Long sesionId) {
        // Cerrar y marcar comparten este bloqueo hasta que termina la transacción.
        jdbc.query("select pg_advisory_xact_lock(?)", fila -> {}, sesionId);
    }
}
