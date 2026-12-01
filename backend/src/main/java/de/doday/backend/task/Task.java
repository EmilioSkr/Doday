package de.doday.backend.task;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    private TaskStatus status;

    /**
     * Alte Spalte {@code done} aus der Zeit vor dem Status. Sie bleibt erhalten, damit bestehende
     * Datenbanken ohne Migration weiterlaufen (die Spalte ist dort NOT NULL). Sie wird nur
     * gespiegelt und nie gelesen, außer um den Status älterer Zeilen zu füllen.
     */
    @JsonIgnore
    @Column(name = "done")
    private Boolean legacyDone;

    public Task(Long id, String title, LocalDate dueDate, Priority priority, TaskStatus status) {
        this.id = id;
        this.title = title;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = status;
    }

    /** Bleibt im JSON als {@code done}, damit die API abwärtskompatibel ist. */
    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    @PostLoad
    void fillStatusOfLegacyRows() {
        if (status == null) {
            status = Boolean.TRUE.equals(legacyDone) ? TaskStatus.DONE : TaskStatus.OPEN;
        }
    }

    @PrePersist
    @PreUpdate
    void mirrorLegacyDone() {
        if (status == null) {
            status = TaskStatus.OPEN;
        }
        legacyDone = status == TaskStatus.DONE;
    }
}
