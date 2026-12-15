package pe.unaj.asistencia.sesiones;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface SesionRepository extends JpaRepository<Sesion, Long> {
    List<Sesion> findByDocenteIdOrderByAbiertaEnDesc(String docenteId);
}
