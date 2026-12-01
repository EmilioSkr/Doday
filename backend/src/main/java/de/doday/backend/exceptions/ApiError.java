package de.doday.backend.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

/**
 * Einheitliches Fehlerformat der API. Das Frontend liest {@code detail}.
 *
 * @param status HTTP-Statuscode
 * @param detail Meldung für den Nutzer
 * @param errors Meldung pro Feld, nur bei ungültiger Eingabe
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(int status, String detail, Map<String, String> errors) {

    public static ApiError of(int status, String detail) {
        return new ApiError(status, detail, null);
    }
}
