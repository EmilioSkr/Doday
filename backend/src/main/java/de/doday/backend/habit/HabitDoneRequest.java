package de.doday.backend.habit;

import jakarta.validation.constraints.NotNull;

/** Eingabe für {@code PATCH /api/habits/{id}/done}. */
public record HabitDoneRequest(@NotNull(message = "Die Angabe „done“ fehlt.") Boolean done) {}
