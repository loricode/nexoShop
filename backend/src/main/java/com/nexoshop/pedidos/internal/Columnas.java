package com.nexoshop.pedidos.internal;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// En la base, los valores en minúsculas de V4 ('pendiente_pago', 'web'…); en Java, los enum
final class Columnas {

    private Columnas() {
    }

    @Converter(autoApply = true)
    static class DeEstado implements AttributeConverter<EstadoPedido, String> {
        public String convertToDatabaseColumn(EstadoPedido e) { return e == null ? null : e.valor; }
        public EstadoPedido convertToEntityAttribute(String v) { return v == null ? null : EstadoPedido.de(v); }
    }

    @Converter(autoApply = true)
    static class DeCanal implements AttributeConverter<Canal, String> {
        public String convertToDatabaseColumn(Canal c) { return c == null ? null : c.valor; }
        public Canal convertToEntityAttribute(String v) { return v == null ? null : Canal.de(v); }
    }
}
