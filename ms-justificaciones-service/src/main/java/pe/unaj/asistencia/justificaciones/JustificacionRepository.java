package pe.unaj.asistencia.justificaciones;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

interface JustificacionRepository extends MongoRepository<Justificacion, String> {
    List<Justificacion> findByEstudianteIdOrderBySolicitadaEnDesc(String estudianteId);
    List<Justificacion> findByDocenteIdAndEstadoOrderBySolicitadaEnAsc(String docenteId, Justificacion.Estado estado);
    List<Justificacion> findBySesionIdAndEstado(Long sesionId, Justificacion.Estado estado);
}
