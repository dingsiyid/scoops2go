package Scoops2Go.scoops2goapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class Scoops2GoApiApplicationTests {

    @Autowired
    private Scoops2GoApiApplication application;

    // ============================================
    // VII. Application Basic Tests
    // ============================================

    @Test
    void shouldLoadApplicationContext() {
        assertNotNull(application);
    }

    @Test
    void applicationContextShouldLoadWithoutExceptions() {
        assertDoesNotThrow(() -> {
            Scoops2GoApiApplication context = new Scoops2GoApiApplication();
        });
    }
}