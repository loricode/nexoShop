package com.nexoshop.catalogo.internal;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// 404 con un mensaje: Spring lo responde como ProblemDetail (RFC 9457), sin código extra en el manejador
class NoEncontrado extends ResponseStatusException {

    NoEncontrado(String que, long id) {
        super(HttpStatus.NOT_FOUND, que + " " + id + " no existe");
    }
}
