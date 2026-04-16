package Scoops2Go.scoops2goapi;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class Scoops2GoApiApplicationTests {

    @Test
    void shouldLoadApplicationContext() {
        assertTrue(true, "Application context should load successfully");
    }

    @Test
    void applicationClassShouldExist() {
        assertDoesNotThrow(() -> {
            Class.forName("Scoops2Go.scoops2goapi.Scoops2GoApiApplication");
        }, "Scoops2GoApiApplication class should exist");
    }
}
