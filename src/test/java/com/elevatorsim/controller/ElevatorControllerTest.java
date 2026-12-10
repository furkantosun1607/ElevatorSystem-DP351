package com.elevatorsim.controller;

import com.elevatorsim.building.Building;
import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.Direction;
import com.elevatorsim.model.HallCall;
import com.elevatorsim.observer.DispatchListener;
import com.elevatorsim.strategy.LeastBusyStrategy;
import com.elevatorsim.strategy.NearestCarStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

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
        assertTrue(building.call(4, Direction.UP));
        assertFalse(building.call(4, Direction.UP));
        assertEquals(1, controller.pendingHallCalls());
    }

    @Test
    void bothDirectionsAreCountedAndTheButtonCanBePressedAgainAfterService() {
        Building singleCar = new Building(4, 1, new NearestCarStrategy(4),
                new PrintStream(OutputStream.nullOutputStream()));
        assertTrue(singleCar.call(2, Direction.UP));
        assertTrue(singleCar.call(2, Direction.DOWN));
        assertEquals(2, singleCar.getController().pendingHallCalls());
        singleCar.runUntilQuiet(20);
        assertEquals(2, singleCar.getStats().getServedCalls());
        assertEquals(2, singleCar.getStats().getTotalFloorsTravelled());
        assertTrue(singleCar.call(2, Direction.UP));
        singleCar.runUntilQuiet(20);
        assertEquals(3, singleCar.getStats().getServedCalls());
        assertEquals(2, singleCar.getStats().getTotalFloorsTravelled());
    }

    @Test
    void bothCallsFinishBeforeAServedListenerTakesTheCarOutOfService() {
        Building singleCar = new Building(3, 1, new NearestCarStrategy(3),
                new PrintStream(OutputStream.nullOutputStream()));
        var dispatcher = singleCar.getController();
        dispatcher.addListener(new DispatchListener() {
            @Override
            public void onHallCallServed(HallCall call, Elevator elevator, long waitTicks) {
                elevator.enterMaintenance();
            }
        });
        singleCar.call(1, Direction.UP);
        singleCar.call(1, Direction.DOWN);
        singleCar.runUntilQuiet(20);

        assertEquals(2, singleCar.getStats().getServedCalls());
        assertEquals(0, dispatcher.pendingHallCalls());
        assertFalse(dispatcher.findElevator(1).isInService());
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

    @Test
    void queueNotificationOccursOnceForEachCallEnteringTheQueue() {
        List<String> events = new ArrayList<>();
        controller.addListener(new DispatchListener() {
            @Override
            public void onHallCallQueued(HallCall call) {
                events.add("queued " + call.floor());
            }

            @Override
            public void onHallCallServed(HallCall call, Elevator elevator, long waitTicks) {
                events.add("served " + call.floor() + " after " + waitTicks);
            }
        });
        Elevator first = controller.findElevator(1);
        controller.findElevator(2).enterMaintenance();
        building.call(1, Direction.UP);
        building.tick();
        first.enterMaintenance();
        building.call(1, Direction.UP);
        building.call(0, Direction.UP);
        building.tick();
        building.tick();
        assertEquals(2, controller.pendingHallCalls());
        assertEquals(List.of("queued 1", "queued 0"), events);

        first.exitMaintenance();
        building.runUntilQuiet(20);
        assertEquals(List.of("queued 1", "queued 0", "served 0 after 3", "served 1 after 7"), events);
        assertTrue(controller.isQuiet());
    }

    @Test
    void retrySkipsACallAlreadyServedDuringNestedReassignment() {
        Elevator first = controller.findElevator(1);
        Elevator second = controller.findElevator(2);
        first.enterMaintenance();
        second.enterMaintenance();
        building.call(1, Direction.UP);
        building.call(0, Direction.UP);
        first.exitMaintenance();
        second.exitMaintenance();
        building.selectFloor(2, 0);
        second.tick(); // E2 is open when the dispatcher retries the waiting calls.
        controller.addListener(new DispatchListener() {
            @Override
            public void onHallCallAssigned(HallCall call, Elevator elevator) {
                if (call.floor() == 1 && elevator == first) {
                    first.enterMaintenance();
                    first.exitMaintenance();
                }
            }
        });

        building.runUntilQuiet(20);

        assertEquals(2, building.getStats().getServedCalls());
        assertTrue(first.isIdle());
        assertEquals(1, building.getStats().getTotalFloorsTravelled());
    }

    @Test
    void invalidDirectHallCallDoesNotLeaveAnAssignmentBehind() {
        assertThrows(IllegalArgumentException.class, () -> controller.hallCall(10, Direction.DOWN));
        assertThrows(IllegalArgumentException.class, () -> controller.hallCall(2, null));
        assertEquals(0, controller.pendingHallCalls());
        assertTrue(controller.isQuiet());
    }

    @Test
    void cabinOnlyStopsAreCancelledButHallCallsAtTheSameFloorAreReassigned() {
        building.call(8, Direction.DOWN);
        building.selectFloor(1, 8);
        building.selectFloor(1, 6);
        controller.findElevator(1).enterMaintenance();
        assertEquals(java.util.Set.of(8), controller.findElevator(2).getStops());

        controller.findElevator(1).exitMaintenance();
        assertTrue(controller.findElevator(1).isIdle());
        building.runUntilQuiet(100);
        assertEquals(1, building.getStats().getServedCalls());
        assertTrue(controller.isQuiet());
    }

    @Test
    void strategyChangeAffectsFutureAssignmentsAndKeepsExistingOnes() {
        building.call(8, Direction.DOWN);
        controller.setStrategy(new LeastBusyStrategy());
        building.call(7, Direction.UP);

        assertEquals(java.util.Set.of(8), controller.findElevator(1).getStops());
        assertEquals(java.util.Set.of(7), controller.findElevator(2).getStops());
        building.runUntilQuiet(100);
        assertEquals(2, building.getStats().getServedCalls());
    }
}
