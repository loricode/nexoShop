package com.nexoshop.usuarios.internal;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.nio.charset.StandardCharsets;

// bcrypt solo usa los primeros 72 bytes, y Spring Security 7 lanza una excepción si son más (un 500).
// @Size cuenta caracteres: "ñ" o "é" ocupan 2 bytes en UTF-8, así que 64 caracteres pueden ser 128 bytes.
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = HastaBytes.Validador.class)
@interface HastaBytes {

    int value();

    String message() default "es demasiado larga";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validador implements ConstraintValidator<HastaBytes, String> {

        private int maximo;

        @Override
        public void initialize(HastaBytes anotacion) {
            maximo = anotacion.value();
        }

        @Override
        public boolean isValid(String texto, ConstraintValidatorContext contexto) {
            return texto == null || texto.getBytes(StandardCharsets.UTF_8).length <= maximo;
        }
    }
}
