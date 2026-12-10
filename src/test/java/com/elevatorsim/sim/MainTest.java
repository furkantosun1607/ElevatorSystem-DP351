package com.elevatorsim.sim;

import com.elevatorsim.model.Direction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
    private final Main app = new Main(5, 2, "nearest", out);

    @ParameterizedTest
    @ValueSource(strings = {"call 1", "call 4 up", "call 0 down", "call 1 sideways",
            "go 9 0", "go 1 9", "go 1 0 extra", "step -1", "step 1 extra", "run extra",
            "status extra", "strategy", "strategy unknown", "log typo", "stats extra",
            "maintenance 1 typo", "benchmark 0", "benchmark -2", "benchmark 1 bad",
            "benchmark 1 42 extra", "demo extra", "help extra", "quit extra"})
    void rejectsInvalidInputsWithoutChangingTheSimulation(String command) {
        app.execute("maintenance 1 on");
        String before = app.building().render();
        output.reset();

        assertTrue(app.execute(command));

        assertTrue(output.toString(StandardCharsets.UTF_8).startsWith("Error:"), command);
        assertEquals(before, app.building().render());
        assertTrue(app.building().getLogger().isEnabled());
        assertEquals(0, app.building().getController().pendingHallCalls());
    }

    @Test
    void supportsUppercaseCommandsUnderTurkishLocale() {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        try {
            app.execute("MAINTENANCE 1 ON");
            assertFalse(app.building().getController().findElevator(1).isInService());
            app.execute("STRATEGY LEASTBUSY");
            assertEquals("leastbusy", app.building().getController().getStrategy().name());
            app.execute("QUIT extra");
            assertFalse(app.execute("QUIT"));
        } finally {
            Locale.setDefault(original);
        }
    }

    @ParameterizedTest
    @CsvSource({"10,3", "5,2", "2,1"})
    void demoCompletesWithoutReplacingTheInteractiveSession(int floors, int elevators) {
        Main demo = new Main(floors, elevators, "leastbusy", out);
        var interactive = demo.building();
        demo.execute("log off");
        interactive.call(0, Direction.UP);

        demo.execute("demo");

        String result = output.toString(StandardCharsets.UTF_8);
        assertFalse(result.contains("Error:"), result);
        assertTrue(result.contains("Simulation complete"), result);
        assertTrue(result.contains("Hall calls served : 2"), result);
        assertTrue(result.contains("MAINTENANCE -> IDLE"), result);
        assertTrue(result.endsWith(System.lineSeparator()), result);
        assertSame(interactive, demo.building());
        assertEquals("leastbusy", interactive.getController().getStrategy().name());
        assertEquals(1, interactive.getController().pendingHallCalls());
        assertFalse(interactive.getLogger().isEnabled());
    }

    @Test
    void runDistinguishesUnfinishedWorkFromCompletion() {
        app.execute("log off");
        app.execute("maintenance 1 on");
        app.execute("maintenance 2 on");
        app.execute("call 0 up");
        app.execute("run");
        String blocked = output.toString(StandardCharsets.UTF_8);
        assertTrue(blocked.contains("Tick limit (1000) reached"), blocked);
        assertTrue(blocked.contains("1 pending hall call"), blocked);
        assertFalse(blocked.contains("Simulation complete"), blocked);

        output.reset();
        app.execute("maintenance 2 off");
        app.execute("run");
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Simulation complete"));
        assertTrue(app.building().getController().isQuiet());
        assertEquals(1, app.building().getStats().getServedCalls());
    }

    @ParameterizedTest
    @ValueSource(strings = {"--wat 5", "--floors", "--floors --elevators 2", "--floors 1",
            "--elevators 0", "--elevators bad", "--strategy unknown", "--floors 5 --floors 6",
            "--floors 5 extra"})
    void rejectsInvalidStartupArguments(String arguments) throws IOException {
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        int code = Main.launch(arguments.split(" "), new ByteArrayInputStream(new byte[0]),
                out, new PrintStream(errors, true, StandardCharsets.UTF_8));

        assertEquals(2, code);
        assertEquals(0, output.size());
        assertTrue(errors.toString(StandardCharsets.UTF_8).startsWith("Error:"));
        assertTrue(errors.toString(StandardCharsets.UTF_8).contains("Usage:"));
    }

    @Test
    void startsWithExplicitConfigurationAndAcceptsZeroSteps() throws IOException {
        var input = new ByteArrayInputStream("step 0\nstatus\nexit\n".getBytes(StandardCharsets.UTF_8));
        assertEquals(0, Main.launch(new String[]{"--floors", "2", "--elevators", "1", "--strategy", "ENERGY"},
                input, out, out));
        String result = output.toString(StandardCharsets.UTF_8);
        assertTrue(result.contains("2 floors, 1 elevators"));
        assertEquals(3, result.lines().filter(line -> line.contains("t=0  strategy=energy")).count());
        assertFalse(result.contains("Error:"));
    }
}
