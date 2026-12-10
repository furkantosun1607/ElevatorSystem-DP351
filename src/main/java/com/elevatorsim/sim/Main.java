package com.elevatorsim.sim;

import com.elevatorsim.building.Building;
import com.elevatorsim.model.Direction;
import com.elevatorsim.strategy.DispatchStrategies;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Command-line interface for the elevator simulation. */
public class Main {
    private static final int RUN_TICK_LIMIT = 1000;
    private static final String USAGE =
            "Usage: java -jar elevator-sim.jar [--floors N] [--elevators N] [--strategy NAME] [--help]";
    private static final String HELP = """
            Commands
              call <floor> <up|down>     press a hall button on a floor
              go <elevator> <floor>      press a cabin button inside an elevator
              step [n]                   advance the simulation n ticks (default 1)
              run                        run until quiet or 1000 ticks have elapsed
              status                     draw the building
              strategy <name>            switch dispatching: nearest | leastbusy | energy
              maintenance <elevator> <on|off>   take an elevator out of / back into service
              log <on|off>               show or hide event lines
              stats                      wait-time and travel statistics
              benchmark [presses] [seed] compare strategies (positive count; defaults: 60 and 42)
              demo                       run a separate scripted scenario for this building size
              help | quit
            Floors are numbered 0 (ground) to N-1. Elevators are numbered from 1.
            """;

    private final PrintStream out;
    private final int floors;
    private final int elevators;
    private final Building building;

    public Main(int floors, int elevators, String strategy, PrintStream out) {
        this.out = out;
        this.floors = floors;
        this.elevators = elevators;
        this.building = new Building(floors, elevators, DispatchStrategies.byName(strategy, floors), out);
    }

    public static void main(String[] args) throws IOException {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        int exitCode = launch(args, System.in, out, err);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    static int launch(String[] args, InputStream input, PrintStream out, PrintStream err) throws IOException {
        if (args.length == 1 && "--help".equals(args[0])) {
            out.println(USAGE);
            out.print(HELP);
            return 0;
        }
        Main app;
        try {
            app = parseStartup(args, out);
        } catch (IllegalArgumentException ex) {
            err.println("Error: " + ex.getMessage());
            err.println(USAGE);
            return 2;
        }
        out.printf("Elevator Control Simulation – %d floors, %d elevators. Type 'help'.%n",
                app.floors, app.elevators);
        out.print(app.building.render());

        BufferedReader in = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        String line;
        out.print("> ");
        while ((line = in.readLine()) != null) {
            if (!app.execute(line)) {
                break;
            }
            out.print("> ");
        }
        return 0;
    }

    private static Main parseStartup(String[] args, PrintStream out) {
        int floors = 10;
        int elevators = 3;
        String strategy = "nearest";
        Set<String> options = new HashSet<>();
        for (int i = 0; i < args.length; i += 2) {
            String option = args[i];
            if (!options.add(option)) {
                throw new IllegalArgumentException("Duplicate option " + option);
            }
            if (i + 1 == args.length || args[i + 1].startsWith("--")) {
                throw new IllegalArgumentException("Missing value for " + option);
            }
            String value = args[i + 1];
            switch (option) {
                case "--floors" -> floors = Integer.parseInt(value);
                case "--elevators" -> elevators = Integer.parseInt(value);
                case "--strategy" -> strategy = value;
                default -> throw new IllegalArgumentException("Unknown option " + option);
            }
        }
        return new Main(floors, elevators, strategy, out);
    }

    /** Executes one command. Returns false when the user wants to quit. */
    public boolean execute(String line) {
        String[] p = line.trim().split("\\s+");
        if (p[0].isEmpty()) {
            return true;
        }
        try {
            String command = p[0].toLowerCase(Locale.ROOT);
            checkArgumentCount(command, p.length - 1);
            switch (command) {
                case "call" -> building.call(Integer.parseInt(p[1]), Direction.parse(p[2]));
                case "go" -> {
                    if (!building.selectFloor(Integer.parseInt(p[1]), Integer.parseInt(p[2]))) {
                        out.println("E" + p[1] + " is out of service, request refused.");
                    }
                }
                case "step" -> {
                    int n = p.length > 1 ? Integer.parseInt(p[1]) : 1;
                    if (n < 0) {
                        throw new IllegalArgumentException("Step count must be nonnegative");
                    }
                    for (int i = 0; i < n; i++) building.tick();
                    out.print(building.render());
                }
                case "run" -> runSimulation(building);
                case "status" -> out.print(building.render());
                case "strategy" -> {
                    building.getController().setStrategy(DispatchStrategies.byName(p[1], floors));
                    out.println("Dispatch strategy is now '" + p[1] + "'.");
                }
                case "maintenance" -> {
                    boolean on = parseOnOff(p[2]);
                    var e = building.getController().findElevator(Integer.parseInt(p[1]));
                    if (on) {
                        e.enterMaintenance();
                    } else {
                        e.exitMaintenance();
                    }
                    out.println(e);
                }
                case "log" -> building.getLogger().setEnabled(parseOnOff(p[1]));
                case "stats" -> out.println(building.getStats().report());
                case "benchmark" -> {
                    int presses = p.length > 1 ? Integer.parseInt(p[1]) : 60;
                    long seed = p.length > 2 ? Long.parseLong(p[2]) : 42;
                    out.print(Benchmark.run(floors, elevators, presses, seed));
                }
                case "demo" -> demo();
                case "help" -> out.print(HELP);
                case "quit", "exit" -> {
                    return false;
                }
                default -> out.println("Unknown command. Type 'help'.");
            }
        } catch (IllegalArgumentException ex) {
            out.println("Error: " + ex.getMessage());
        }
        return true;
    }

    private static void checkArgumentCount(String command, int count) {
        boolean valid = switch (command) {
            case "call", "go", "maintenance" -> count == 2;
            case "strategy", "log" -> count == 1;
            case "step" -> count <= 1;
            case "benchmark" -> count <= 2;
            case "run", "status", "stats", "demo", "help", "quit", "exit" -> count == 0;
            default -> true;
        };
        if (!valid) {
            throw new IllegalArgumentException("Invalid argument count for '" + command + "'. Type 'help'.");
        }
    }

    private static boolean parseOnOff(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "on" -> true;
            case "off" -> false;
            default -> throw new IllegalArgumentException("Expected 'on' or 'off': " + value);
        };
    }

    private void runSimulation(Building simulation) {
        int ticks = simulation.runUntilQuiet(RUN_TICK_LIMIT);
        var controller = simulation.getController();
        if (controller.isQuiet()) {
            out.printf("Simulation complete after %d ticks.%n", ticks);
        } else {
            long busy = controller.getElevators().stream().filter(e -> e.isInService() && !e.isIdle()).count();
            out.printf("Tick limit (%d) reached: %d pending hall call(s), %d active elevator(s).%n",
                    RUN_TICK_LIMIT, controller.pendingHallCalls(), busy);
        }
        out.print(simulation.render());
    }

    private void demo() {
        Building demo = new Building(floors, elevators,
                DispatchStrategies.byName("nearest", floors), out);
        int pickup = Math.min(floors - 1, 8);
        out.printf("== 1) Call from floor %d using nearest ==%n", pickup);
        demo.call(pickup, Direction.DOWN);
        demo.tick();
        var first = demo.getController().findElevator(1);
        out.println("== 2) E1 enters maintenance ==");
        first.enterMaintenance();

        out.println("== 3) Switch to energy and call from the ground floor ==");
        demo.getController().setStrategy(DispatchStrategies.byName("energy", floors));
        demo.call(0, Direction.UP);
        if (elevators == 1) {
            demo.tick();
            out.println("E1 returns to service so it can handle the queued calls.");
            first.exitMaintenance();
        }
        runSimulation(demo);
        if (!first.isInService()) {
            out.println("== 4) E1 returns to service ==");
            first.exitMaintenance();
        }
        out.println(demo.getStats().report());
    }

    Building building() {
        return building;
    }
}
