package pe.unaj.asistencia.comun;

import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class ErroresWeb {
    @ExceptionHandler(FeignException.class)
    ProblemDetail errorRemoto(FeignException error) {
        if (error.status() == 404) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                    "El recurso relacionado no existe");
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo consultar un servicio requerido");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflicto() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "El registro ya existe o entra en conflicto con otro registro");
    }
}
