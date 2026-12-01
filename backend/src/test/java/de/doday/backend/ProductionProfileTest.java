package de.doday.backend;

import static org.assertj.core.api.Assertions.assertThat;

import de.doday.backend.config.DataSeeder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

/** Ohne Profil "dev" (also in der Produktion) werden keine Beispieldaten angelegt. */
@SpringBootTest
class ProductionProfileTest {

    @Autowired
    private ApplicationContext context;

    @Test
    void seederIsNotActiveWithoutDevProfile() {
        assertThat(context.getBeansOfType(DataSeeder.class)).isEmpty();
    }
}
