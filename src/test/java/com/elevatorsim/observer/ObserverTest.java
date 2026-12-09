package com.elevatorsim.observer;

import com.elevatorsim.TestSupport;
import com.elevatorsim.building.Building;
import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.Direction;
import com.elevatorsim.model.HallCall;
import com.elevatorsim.strategy.NearestCarStrategy;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ObserverTest {

    @Test
    void observersReceiveFloorAndStateEvents() {
        Elevator e = new Elevator(1, 0, 9, 0);
        TestSupport.controller(new NearestCarStrategy(10), e);
        List<String> events = new ArrayList<>();
        e.addObserver(new ElevatorObserver() {
            @Override
            public void onFloorChanged(Elevator el, int floor) {
                events.add("floor " + floor);
            }

            @Override
            public void onStateChanged(Elevator el, String oldState, String newState) {
                events.add(newState);
            }
        });

        e.addStop(2);
        TestSupport.ticks(e, 3);

        assertEquals(List.of("MOVING_UP", "floor 1", "floor 2", "DOORS_OPEN"), events);
    }

    @Test
    void statsCountFloorsTravelled() {
        Elevator e = new Elevator(1, 0, 9, 0);
        TestSupport.controller(new NearestCarStrategy(10), e);
        StatsCollector stats = new StatsCollector();
        e.addObserver(stats);

        e.addStop(5);
        TestSupport.ticks(e, 10);
        assertEquals(5, stats.getTotalFloorsTravelled());
    }

    @Test
    void floorDisplayShowsOpenDoorsAndNearestCar() {
        Elevator e = new Elevator(1, 0, 9, 0);
        TestSupport.controller(new NearestCarStrategy(10), e);
        FloorDisplay display = new FloorDisplay(2);
        display.track(e);
        e.addObserver(display);

        assertEquals("nearest E1 at 0■", display.render());
        e.addStop(2);
        TestSupport.ticks(e, 3);
        assertEquals("E1 doors open", display.render());
    }

    @Test
    void closingOneOfTwoDoorsKeepsTheOtherDoorVisible() {
        Building building = new Building(5, 2, new NearestCarStrategy(5),
                new PrintStream(OutputStream.nullOutputStream()));
        building.selectFloor(1, 0);
        building.selectFloor(2, 0);
        building.tick();
        building.tick();
        assertAll(
                () -> assertTrue(building.render().contains("E1, E2 doors open")),
                () -> {
                    building.selectFloor(1, 0);
                    building.tick();
                    assertTrue(building.render().contains("E1 doors open"));
                }
        );
    }

    @Test
    void assignmentPrecedesImmediateServiceAtAnOpenDoor() {
        Building building = new Building(3, 1, new NearestCarStrategy(3),
                new PrintStream(OutputStream.nullOutputStream()));
        List<String> events = new ArrayList<>();
        building.getController().addListener(new DispatchListener() {
            @Override
            public void onHallCallAssigned(HallCall call, Elevator elevator) {
                events.add("assigned");
            }

            @Override
            public void onHallCallServed(HallCall call, Elevator elevator, long waitTicks) {
                events.add("served " + waitTicks);
            }
        });
        building.selectFloor(1, 0);
        building.tick();
        building.tick(); // The first door timer is already halfway through.
        building.call(0, Direction.UP);

        assertEquals(List.of("assigned", "served 0"), events);
        assertEquals(0, building.getController().pendingHallCalls());
        assertEquals(1, building.getStats().getServedCalls());
        building.tick();
        assertFalse(building.getController().isQuiet());
        building.tick();
        assertTrue(building.getController().isQuiet());
    }

    @Test
    void observerCanUnsubscribeDuringItsCallback() {
        Elevator e = new Elevator(1, 0, 9, 0);
        TestSupport.controller(new NearestCarStrategy(10), e);
        List<String> events = new ArrayList<>();
        e.addObserver(new ElevatorObserver() {
            @Override
            public void onStateChanged(Elevator elevator, String oldState, String newState) {
                events.add(newState);
                elevator.removeObserver(this);
            }
        });
        StatsCollector stats = new StatsCollector();
        e.addObserver(stats);
        e.addObserver(new ElevatorObserver() {
            @Override
            public void onStateChanged(Elevator elevator, String oldState, String newState) {
                events.add("remaining observer: " + newState);
            }
        });
        e.addStop(2);
        TestSupport.ticks(e, 5);
        assertEquals(List.of("MOVING_UP", "remaining observer: MOVING_UP",
                "remaining observer: DOORS_OPEN", "remaining observer: IDLE"), events);
        assertEquals(2, stats.getTotalFloorsTravelled());
    }
}
