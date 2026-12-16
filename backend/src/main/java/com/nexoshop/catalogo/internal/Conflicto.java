package com.nexoshop.catalogo.internal;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// 409: la solicitud está bien escrita, pero choca con el estado de los datos (un nombre repetido, algo en uso)
class Conflicto extends ResponseStatusException {

    Conflicto(String detalle) {
        super(HttpStatus.CONFLICT, detalle);
    }
}
