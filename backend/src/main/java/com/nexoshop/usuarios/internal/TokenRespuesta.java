package com.nexoshop.usuarios.internal;

// El token y cuánto dura, para que el frontend sepa cuándo pedir otro
record TokenRespuesta(String token, String tipo, long expiraEn) {
}
