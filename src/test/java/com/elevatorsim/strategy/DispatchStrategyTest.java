package com.elevatorsim.strategy;

import com.elevatorsim.TestSupport;
import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.Direction;
import com.elevatorsim.model.HallCall;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DispatchStrategyTest {

    private static Elevator car(int id, int floor) {
        return new Elevator(id, 0, 9, floor);
    }

    @Test
    void nearestPicksTheClosestIdleCar() {
        Elevator low = car(1, 0);
        Elevator high = car(2, 7);
        TestSupport.controller(new NearestCarStrategy(10), low, high);

        var chosen = new NearestCarStrategy(10)
                .selectElevator(new HallCall(6, Direction.DOWN), List.of(low, high));
        assertSame(high, chosen.orElseThrow());
    }

    @Test
    void nearestPenalisesACarMovingAway() {
        Elevator away = car(1, 5);
        Elevator idle = car(2, 0);
        TestSupport.controller(new NearestCarStrategy(10), away, idle);
        away.addStop(9);
        away.tick();                         // E1 now at 6 going up, away from floor 3

        var chosen = new NearestCarStrategy(10)
                .selectElevator(new HallCall(3, Direction.UP), List.of(away, idle));
        assertSame(idle, chosen.orElseThrow());
    }

    @Test
    void leastBusyPicksTheCarWithFewestStops() {
        Elevator busy = car(1, 3);
        Elevator free = car(2, 9);
        TestSupport.controller(new LeastBusyStrategy(), busy, free);
        busy.addStop(7);
        busy.addStop(8);

        var chosen = new LeastBusyStrategy()
                .selectElevator(new HallCall(3, Direction.UP), List.of(busy, free));
        assertSame(free, chosen.orElseThrow());
    }

    @Test
    void energySavingPrefersACarAlreadyOnTheWay() {
        Elevator passing = car(1, 0);
        Elevator parkedNearby = car(2, 5);
        TestSupport.controller(new EnergySavingStrategy(), passing, parkedNearby);
        passing.addStop(9);
        passing.tick();                      // E1 at 1 going up, will pass floor 6

        var chosen = new EnergySavingStrategy()
                .selectElevator(new HallCall(6, Direction.UP), List.of(passing, parkedNearby));
        assertSame(passing, chosen.orElseThrow());
    }

    @Test
    void factoryKnowsEveryStrategyName() {
        for (String name : DispatchStrategies.NAMES) {
            assertEquals(name, DispatchStrategies.byName(name, 10).name());
        }
        assertThrows(IllegalArgumentException.class, () -> DispatchStrategies.byName("random", 10));
    }

    @Test
    void nearestDoesNotPenaliseACarAlreadyAtTheCallFloor() {
        Elevator atFloor = car(1, 5);
        Elevator idle = car(2, 6);
        TestSupport.controller(new NearestCarStrategy(10), atFloor, idle);
        atFloor.addStop(9);
        atFloor.tick();

        var chosen = new NearestCarStrategy(10)
                .selectElevator(new HallCall(5, Direction.DOWN), List.of(atFloor, idle));
        assertSame(atFloor, chosen.orElseThrow());
    }
}
