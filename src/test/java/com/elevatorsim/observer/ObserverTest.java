package com.elevatorsim.observer;

import com.elevatorsim.TestSupport;
import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.strategy.NearestCarStrategy;
import org.junit.jupiter.api.Test;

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
}
