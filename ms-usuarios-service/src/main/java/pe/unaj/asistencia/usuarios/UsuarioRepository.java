package pe.unaj.asistencia.usuarios;

import org.springframework.data.jpa.repository.JpaRepository;

interface UsuarioRepository extends JpaRepository<Usuario, String> {}
