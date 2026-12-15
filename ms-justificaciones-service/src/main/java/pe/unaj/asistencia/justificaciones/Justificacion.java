package pe.unaj.asistencia.justificaciones;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("justificaciones")
public class Justificacion {
    public enum Estado { PENDIENTE, APROBADA, RECHAZADA }

    @Id
    private String id;
    private Long sesionId;
    private String estudianteId;
    private String docenteId;
    private String motivo;
    private String evidencia;
    private Estado estado;
    private Instant solicitadaEn;
    private Instant resueltaEn;
    private String observacion;

    protected Justificacion() {}

    public Justificacion(Long sesionId, String estudianteId, String docenteId, String motivo, String evidencia) {
        this.id = sesionId + ":" + estudianteId;
        this.sesionId = sesionId;
        this.estudianteId = estudianteId;
        this.docenteId = docenteId;
        this.motivo = motivo;
        this.evidencia = evidencia;
        this.estado = Estado.PENDIENTE;
        this.solicitadaEn = Instant.now();
    }

    public String getId() { return id; }
    public Long getSesionId() { return sesionId; }
    public String getEstudianteId() { return estudianteId; }
    public String getDocenteId() { return docenteId; }
    public String getMotivo() { return motivo; }
    public String getEvidencia() { return evidencia; }
    public Estado getEstado() { return estado; }
    public Instant getSolicitadaEn() { return solicitadaEn; }
    public Instant getResueltaEn() { return resueltaEn; }
    public String getObservacion() { return observacion; }
}
