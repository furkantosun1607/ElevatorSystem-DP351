package com.elevatorsim.controller;

import com.elevatorsim.building.Building;
import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.Direction;
import com.elevatorsim.strategy.LeastBusyStrategy;
import com.elevatorsim.strategy.NearestCarStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class ElevatorControllerTest {
    private Building building;
    private ElevatorController controller;

    @BeforeEach
    void setUp() {
        building = new Building(10, 2, new NearestCarStrategy(10),
                new PrintStream(OutputStream.nullOutputStream()));
        controller = building.getController();
    }

    @Test
    void hallCallIsAssignedAndServed() {
        building.call(4, Direction.UP);
        assertEquals(1, controller.pendingHallCalls());

        building.runUntilQuiet(100);
        assertEquals(0, controller.pendingHallCalls());
        assertEquals(1, building.getStats().getServedCalls());
    }

    @Test
    void pressingTheSameButtonTwiceCreatesOneRequest() {
        building.call(4, Direction.UP);
        building.call(4, Direction.UP);
        assertEquals(1, controller.pendingHallCalls());
    }

    @Test
    void callsOfABrokenCarAreReassigned() {
        building.call(8, Direction.DOWN);
        Elevator assigned = controller.getElevators().stream()
                .filter(e -> e.getStops().contains(8)).findFirst().orElseThrow();

        assigned.enterMaintenance();

        Elevator other = controller.getElevators().stream()
                .filter(e -> e != assigned).findFirst().orElseThrow();
        assertTrue(other.getStops().contains(8));
        building.runUntilQuiet(100);
        assertEquals(1, building.getStats().getServedCalls());
    }

    @Test
    void callsWaitWhileEveryCarIsOutOfServiceThenGetServed() {
        controller.getElevators().forEach(Elevator::enterMaintenance);
        building.call(3, Direction.UP);
        building.tick();
        assertEquals(1, controller.pendingHallCalls());

        controller.findElevator(1).exitMaintenance();
        building.runUntilQuiet(100);
        assertEquals(0, controller.pendingHallCalls());
        assertEquals(1, building.getStats().getServedCalls());
    }

    @Test
    void strategyCanBeSwappedAtRunTime() {
        controller.setStrategy(new LeastBusyStrategy());
        assertEquals("leastbusy", controller.getStrategy().name());
    }

    @Test
    void carCallIsRefusedDuringMaintenance() {
        Elevator e = controller.findElevator(2);
        e.enterMaintenance();
        assertFalse(building.selectFloor(2, 5));
    }
}
