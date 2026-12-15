package pe.unaj.asistencia.asistencias;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class CierreSesion {
    @Id
    private Long sesionId;
    @Column(nullable = false)
    private Instant cerradaEn;

    protected CierreSesion() {}

    public CierreSesion(Long sesionId) {
        this.sesionId = sesionId;
        this.cerradaEn = Instant.now();
    }

    public Long getSesionId() { return sesionId; }
    public Instant getCerradaEn() { return cerradaEn; }
}
