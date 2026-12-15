package pe.unaj.asistencia.asistencias;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"sesion_id", "estudiante_id"}))
public class Marca {
    public enum Estado { PRESENTE, TARDANZA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "sesion_id", nullable = false)
    private Long sesionId;
    @Column(name = "estudiante_id", nullable = false)
    private String estudianteId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado;
    @Column(nullable = false)
    private Instant actualizadaEn;

    protected Marca() {}

    public Marca(Long sesionId, String estudianteId, Estado estado) {
        this.sesionId = sesionId;
        this.estudianteId = estudianteId;
        cambiarEstado(estado);
    }

    public void cambiarEstado(Estado nuevoEstado) {
        if (estado != nuevoEstado) {
            estado = nuevoEstado;
            actualizadaEn = Instant.now();
        }
    }

    public Long getId() { return id; }
    public Long getSesionId() { return sesionId; }
    public String getEstudianteId() { return estudianteId; }
    public Estado getEstado() { return estado; }
    public Instant getActualizadaEn() { return actualizadaEn; }
}
