package pe.unaj.asistencia.cursos;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        columnNames = {"carrera_id", "semestre", "periodo", "nombre"}))
public class Curso {
    public enum Semestre { I, II, III, IV, V, VI, VII, VIII, IX, X }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nombre;
    @Column(name = "carrera_id", nullable = false)
    private Long carreraId;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Semestre semestre;
    @Column(nullable = false)
    private String periodo;
    @Column(nullable = false)
    private String docenteId;

    protected Curso() {}

    public Curso(String nombre, Long carreraId, Semestre semestre, String periodo, String docenteId) {
        this.nombre = nombre;
        this.carreraId = carreraId;
        this.semestre = semestre;
        this.periodo = periodo;
        this.docenteId = docenteId;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Long getCarreraId() { return carreraId; }
    public Semestre getSemestre() { return semestre; }
    public String getPeriodo() { return periodo; }
    public String getDocenteId() { return docenteId; }
}
