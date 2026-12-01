package de.doday.backend.task;

import jakarta.validation.constraints.NotNull;

/** Eingabe für {@code PATCH /api/tasks/{id}/status}. */
public record TaskStatusRequest(@NotNull(message = "Der Status fehlt.") TaskStatus status) {}
