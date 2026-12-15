package pe.unaj.asistencia.asistencias;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface MarcaRepository extends JpaRepository<Marca, Long> {
    Optional<Marca> findBySesionIdAndEstudianteId(Long sesionId, String estudianteId);

    List<Marca> findBySesionId(Long sesionId);
}
