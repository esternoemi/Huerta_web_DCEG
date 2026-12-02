package cl.huertohogar.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Locale;

public enum Rol {
    ADMINISTRADOR,
    VENDEDOR,
    CLIENTE;

    @JsonCreator
    public static Rol fromJson(String value) {
        return value == null ? null : Rol.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}
