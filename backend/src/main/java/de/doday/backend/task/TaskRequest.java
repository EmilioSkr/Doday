package de.doday.backend.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Eingabe beim Erstellen und Ändern einer Aufgabe.
 *
 * <p>{@code status} ist optional. Fehlt er, gilt {@code done} (älterer Weg): {@code true} setzt
 * DONE, {@code false} holt eine erledigte Aufgabe zurück auf OPEN. Fehlen beide, bleibt der
 * Status unverändert (beim Anlegen OPEN).
 */
public record TaskRequest(
        @NotBlank(message = "Der Titel darf nicht leer sein.")
        @Size(max = 200, message = "Der Titel darf höchstens 200 Zeichen lang sein.")
        String title,
        @NotNull(message = "Das Fälligkeitsdatum fehlt.") LocalDate dueDate,
        @NotNull(message = "Die Priorität fehlt.") Priority priority,
        TaskStatus status,
        Boolean done) {

        /** Kurzform ohne Status, vor allem für Tests. */
        public TaskRequest(String title, LocalDate dueDate, Priority priority, Boolean done) {
                this(title, dueDate, priority, null, done);
        }
}
