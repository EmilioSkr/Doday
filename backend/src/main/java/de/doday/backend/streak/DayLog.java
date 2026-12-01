package de.doday.backend.streak;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Abschluss eines vergangenen Tages: wie viele von wie vielen Gewohnheiten erledigt waren und
 * wie viele für die Flamme nötig waren. So bleibt die Historie stabil, auch wenn die
 * Einstellung später geändert wird.
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DayLog {

    @Id
    private LocalDate logDate;

    private int completed;
    private int total;

    /** Damals gültige Einstellung. {@code null} bei alten Einträgen, dort gilt die aktuelle Einstellung. */
    private Integer required;

    public DayLog(LocalDate logDate, int completed, int total) {
        this(logDate, completed, total, null);
    }
}
