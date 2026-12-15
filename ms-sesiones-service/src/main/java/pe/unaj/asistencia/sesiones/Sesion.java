package pe.unaj.asistencia.sesiones;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class Sesion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long cursoId;
    @Column(nullable = false)
    private String docenteId;
    @Column(nullable = false)
    private Instant abiertaEn;
    private String tema;

    protected Sesion() {}

    public Sesion(Long cursoId, String docenteId, String tema) {
        this.cursoId = cursoId;
        this.docenteId = docenteId;
        this.tema = tema;
        this.abiertaEn = Instant.now();
    }

    public Long getId() { return id; }
    public Long getCursoId() { return cursoId; }
    public String getDocenteId() { return docenteId; }
    public Instant getAbiertaEn() { return abiertaEn; }
    public String getTema() { return tema; }
}
