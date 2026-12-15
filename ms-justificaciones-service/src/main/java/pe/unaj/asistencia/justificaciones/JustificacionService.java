package pe.unaj.asistencia.justificaciones;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
class JustificacionService {
    private final JustificacionRepository justificaciones;
    private final AsistenciasFeign asistencias;
    private final MongoTemplate mongo;

    JustificacionService(JustificacionRepository justificaciones, AsistenciasFeign asistencias, MongoTemplate mongo) {
        this.justificaciones = justificaciones;
        this.asistencias = asistencias;
        this.mongo = mongo;
    }

    Justificacion solicitar(Long sesionId, String estudiante, String motivo, String evidencia) {
        var situacion = asistencias.situacion(sesionId, estudiante);
        if (!situacion.cerrada() || !"AUSENTE".equals(situacion.estado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se justifican ausencias de sesiones cerradas");
        }
        return justificaciones.insert(new Justificacion(sesionId, estudiante, situacion.docenteId(), motivo, evidencia));
    }

    Justificacion decidir(String id, String docente, Justificacion.Estado decision, String observacion) {
        Justificacion actual = justificaciones.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "La justificación no existe"));
        if (!docente.equals(actual.getDocenteId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La justificación pertenece a otro docente");
        }
        if (decision == Justificacion.Estado.PENDIENTE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La decisión debe ser APROBADA o RECHAZADA");
        }

        Query pendiente = Query.query(Criteria.where("_id").is(id)
                .and("estado").is(Justificacion.Estado.PENDIENTE));
        Update cambios = new Update().set("estado", decision)
                .set("observacion", observacion).set("resueltaEn", Instant.now());
        Justificacion resuelta = mongo.findAndModify(pendiente, cambios,
                FindAndModifyOptions.options().returnNew(true), Justificacion.class);
        if (resuelta == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La justificación ya tiene una decisión");
        }
        return resuelta;
    }
}
