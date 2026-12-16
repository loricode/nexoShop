package com.nexoshop.errores;

import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// El control de calidad en la puerta: todos los errores de la API con la misma forma, ProblemDetail (RFC 9457),
// en application/problem+json. Ningún módulo lo importa: Spring lo encuentra solo.
// ResponseEntityExceptionHandler ya responde los errores de Spring MVC (404 de ruta, 405, 415…) y los
// ResponseStatusException (NoEncontrado, Conflicto) con su código. Aquí solo se cambia lo que el cliente necesita leer.
@RestControllerAdvice
class ManejadorDeErrores extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ManejadorDeErrores.class);

    // @Valid falló: 400 con cada campo y su mensaje, para que el formulario los marque
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        Map<String, String> errores = new TreeMap<>();
        ex.getFieldErrors().forEach(e -> errores.putIfAbsent(e.getField(), e.getDefaultMessage()));
        ProblemDetail problema = ex.getBody();
        problema.setTitle("Datos no válidos");
        problema.setDetail("Revisa los campos de 'errores'");
        problema.setProperty("errores", errores);
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    // JSON roto o un tipo equivocado ("precio": "barato"): 400 sin el mensaje interno de Jackson
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status,
                "El cuerpo no se pudo leer: debe ser JSON y cada campo, del tipo correcto");
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    // Lo que nadie previó (la base caída, un error de programación) es culpa del servidor: 500.
    // El detalle va al registro, no al cliente: ni SQL, ni tablas, ni la traza.
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    ProblemDetail inesperado(Exception ex) {
        log.error("Error inesperado en la API", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error inesperado. Quedó registrado; intenta de nuevo más tarde");
    }
}
