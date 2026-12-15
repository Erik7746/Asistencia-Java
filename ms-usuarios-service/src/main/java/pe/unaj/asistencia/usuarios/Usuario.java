package pe.unaj.asistencia.usuarios;

import jakarta.persistence.*;

@Entity
public class Usuario {
    public enum Rol { DOCENTE, ESTUDIANTE }

    @Id
    private String id;
    @Column(nullable = false)
    private String nombre;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;
    @Version
    private Long version;

    protected Usuario() {}

    public Usuario(String id, String nombre, Rol rol) {
        this.id = id;
        this.nombre = nombre;
        this.rol = rol;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public Rol getRol() { return rol; }
}
