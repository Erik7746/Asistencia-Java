package pe.unaj.asistencia.matriculas;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

interface MatriculaRepository extends JpaRepository<Matricula, Long> {
    List<Matricula> findByCursoId(Long cursoId);

    List<Matricula> findByCursoIdAndRegistradaEnLessThanEqual(Long cursoId, Instant corte);

    boolean existsByCursoIdAndEstudianteIdAndRegistradaEnLessThanEqual(
            Long cursoId, String estudianteId, Instant corte);
}
