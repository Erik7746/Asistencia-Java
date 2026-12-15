package pe.unaj.asistencia.matriculas;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"curso_id", "estudiante_id"}))
public class Matricula {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "curso_id", nullable = false)
    private Long cursoId;
    @Column(name = "estudiante_id", nullable = false)
    private String estudianteId;
    @Column(nullable = false)
    private Instant registradaEn;

    protected Matricula() {}

    public Matricula(Long cursoId, String estudianteId) {
        this.cursoId = cursoId;
        this.estudianteId = estudianteId;
        this.registradaEn = Instant.now();
    }

    public Long getId() { return id; }
    public Long getCursoId() { return cursoId; }
    public String getEstudianteId() { return estudianteId; }
    public Instant getRegistradaEn() { return registradaEn; }
}
