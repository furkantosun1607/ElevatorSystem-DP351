package com.elevatorsim.sim;

import com.elevatorsim.building.Building;
import com.elevatorsim.model.Direction;
import com.elevatorsim.strategy.DispatchStrategies;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Command-line interface for the elevator simulation. */
public class Main {
    private static final String HELP = """
            Commands
              call <floor> <up|down>     press a hall button on a floor
              go <elevator> <floor>      press a cabin button inside an elevator
              step [n]                   advance the simulation n ticks (default 1)
              run                        run until every elevator is idle
              status                     draw the building
              strategy <name>            switch dispatching: nearest | leastbusy | energy
              maintenance <elevator> <on|off>   take an elevator out of / back into service
              log <on|off>               show or hide event lines
              stats                      wait-time and travel statistics
              benchmark [calls] [seed]   compare all strategies on the same random traffic
              demo                       run a scripted scenario
              help | quit
            Floors are numbered 0 (ground) to N-1. Elevators are numbered from 1.
            """;

    private final PrintStream out;
    private final int floors;
    private final int elevators;
    private Building building;

    public Main(int floors, int elevators, String strategy, PrintStream out) {
        this.out = out;
        this.floors = floors;
        this.elevators = elevators;
        this.building = new Building(floors, elevators, DispatchStrategies.byName(strategy, floors), out);
    }

    public static void main(String[] args) throws IOException {
        int floors = 10;
        int elevators = 3;
        String strategy = "nearest";
        for (int i = 0; i + 1 < args.length; i += 2) {
            switch (args[i]) {
                case "--floors" -> floors = Integer.parseInt(args[i + 1]);
                case "--elevators" -> elevators = Integer.parseInt(args[i + 1]);
                case "--strategy" -> strategy = args[i + 1];
                default -> { }
            }
        }
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        Main app = new Main(floors, elevators, strategy, out);
        out.printf("Elevator Control Simulation – %d floors, %d elevators. Type 'help'.%n", floors, elevators);
        out.print(app.building.render());

        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String line;
        out.print("> ");
        while ((line = in.readLine()) != null) {
            if (!app.execute(line)) {
                break;
            }
            out.print("> ");
        }
    }

    /** Executes one command. Returns false when the user wants to quit. */
    public boolean execute(String line) {
        String[] p = line.trim().split("\\s+");
        if (p[0].isEmpty()) {
            return true;
        }
        try {
            switch (p[0].toLowerCase()) {
                case "call" -> building.call(Integer.parseInt(p[1]), Direction.parse(p[2]));
                case "go" -> {
                    if (!building.selectFloor(Integer.parseInt(p[1]), Integer.parseInt(p[2]))) {
                        out.println("E" + p[1] + " is out of service, request refused.");
                    }
                }
                case "step" -> {
                    int n = p.length > 1 ? Integer.parseInt(p[1]) : 1;
                    for (int i = 0; i < n; i++) building.tick();
                    out.print(building.render());
                }
                case "run" -> {
                    int t = building.runUntilQuiet(1000);
                    out.println("Ran " + t + " ticks.");
                    out.print(building.render());
                }
                case "status" -> out.print(building.render());
                case "strategy" -> {
                    building.getController().setStrategy(DispatchStrategies.byName(p[1], floors));
                    out.println("Dispatch strategy is now '" + p[1] + "'.");
                }
                case "maintenance" -> {
                    var e = building.getController().findElevator(Integer.parseInt(p[1]));
                    if (p[2].equalsIgnoreCase("on")) e.enterMaintenance(); else e.exitMaintenance();
                    out.println(e);
                }
                case "log" -> building.getLogger().setEnabled(p[1].equalsIgnoreCase("on"));
                case "stats" -> out.println(building.getStats().report());
                case "benchmark" -> {
                    int calls = p.length > 1 ? Integer.parseInt(p[1]) : 60;
                    long seed = p.length > 2 ? Long.parseLong(p[2]) : 42;
                    out.print(Benchmark.run(floors, elevators, calls, seed));
                }
                case "demo" -> demo();
                case "help" -> out.print(HELP);
                case "quit", "exit" -> {
                    return false;
                }
                default -> out.println("Unknown command. Type 'help'.");
            }
        } catch (ArrayIndexOutOfBoundsException ex) {
            out.println("Missing argument. Type 'help'.");
        } catch (IllegalArgumentException ex) {
            out.println("Error: " + ex.getMessage());
        }
        return true;
    }

    private void demo() {
        building = new Building(floors, elevators,
                DispatchStrategies.byName("nearest", floors), out);
        out.println("== 1) Three people call elevators: each call goes to a different car ==");
        execute("call 5 down");
        execute("call 2 up");
        execute("call 8 down");
        execute("step 2");
        out.println("== 2) E3 breaks down: its call for floor 8 is handed to another car ==");
        execute("maintenance 3 on");
        out.println("== 3) Switch to the energy-saving strategy and add more calls ==");
        execute("strategy energy");
        execute("call 4 up");
        execute("go 1 0");
        execute("run");
        out.println("== 4) E3 is repaired ==");
        execute("maintenance 3 off");
        execute("stats");
    }

    Building building() {
        return building;
    }
}
