package com.elevatorsim.elevator;

import com.elevatorsim.TestSupport;
import com.elevatorsim.model.Direction;
import com.elevatorsim.strategy.NearestCarStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ElevatorStateTest {
    private Elevator elevator;

    @BeforeEach
    void setUp() {
        elevator = new Elevator(1, 0, 9, 0);
        TestSupport.controller(new NearestCarStrategy(10), elevator);
    }

    @Test
    void startsIdle() {
        assertInstanceOf(IdleState.class, elevator.getState());
        assertTrue(elevator.isIdle());
    }

    @Test
    void movesUpOpensDoorsThenReturnsToIdle() {
        elevator.addStop(3);
        elevator.tick();
        assertInstanceOf(MovingUpState.class, elevator.getState());

        TestSupport.ticks(elevator, 3);
        assertEquals(3, elevator.getCurrentFloor());
        assertInstanceOf(DoorsOpenState.class, elevator.getState());

        TestSupport.ticks(elevator, DoorsOpenState.DOOR_OPEN_TICKS);
        assertInstanceOf(IdleState.class, elevator.getState());
        assertEquals(Direction.IDLE, elevator.getDirection());
    }

    @Test
    void keepsDirectionWhileStopsRemainAhead() {
        elevator.addStop(5);
        TestSupport.ticks(elevator, 3);           // now at floor 2 going up
        elevator.addStop(1);                       // behind the car
        elevator.addStop(4);                       // ahead of the car
        TestSupport.ticks(elevator, 2);            // reaches 4 first (LOOK)
        assertEquals(4, elevator.getCurrentFloor());
        assertInstanceOf(DoorsOpenState.class, elevator.getState());
        assertEquals(java.util.Set.of(1, 5), elevator.getStops());
    }

    @Test
    void reversesWhenNothingIsLeftAhead() {
        elevator.addStop(2);
        TestSupport.ticks(elevator, 3);            // doors open at 2
        elevator.addStop(0);
        TestSupport.ticks(elevator, DoorsOpenState.DOOR_OPEN_TICKS);
        assertInstanceOf(MovingDownState.class, elevator.getState());
    }

    @Test
    void maintenanceRefusesStopsAndDoesNotMove() {
        elevator.addStop(6);
        elevator.tick();
        elevator.enterMaintenance();
        assertInstanceOf(MaintenanceState.class, elevator.getState());
        assertTrue(elevator.getStops().isEmpty());
        assertFalse(elevator.addStop(3));

        int floor = elevator.getCurrentFloor();
        TestSupport.ticks(elevator, 5);
        assertEquals(floor, elevator.getCurrentFloor());

        elevator.exitMaintenance();
        assertInstanceOf(IdleState.class, elevator.getState());
        assertTrue(elevator.addStop(3));
    }

    @Test
    void rejectsFloorsOutsideTheBuilding() {
        assertThrows(IllegalArgumentException.class, () -> elevator.addStop(10));
        assertThrows(IllegalArgumentException.class, () -> elevator.addStop(-1));
    }

    @Test
    void servesACurrentFloorStopBeforeMovingUp() {
        elevator.addStop(5);
        TestSupport.ticks(elevator, 3);
        assertInstanceOf(MovingUpState.class, elevator.getState());
        assertEquals(2, elevator.getCurrentFloor());

        elevator.addStop(2);
        elevator.tick();

        assertEquals(2, elevator.getCurrentFloor());
        assertInstanceOf(DoorsOpenState.class, elevator.getState());
        assertEquals(java.util.Set.of(5), elevator.getStops());
    }

    @Test
    void servesACurrentFloorStopBeforeMovingDown() {
        Elevator upper = new Elevator(1, 0, 9, 5);
        TestSupport.controller(new NearestCarStrategy(10), upper);
        upper.addStop(0);
        TestSupport.ticks(upper, 3);
        assertInstanceOf(MovingDownState.class, upper.getState());
        assertEquals(3, upper.getCurrentFloor());

        upper.addStop(3);
        upper.tick();

        assertEquals(3, upper.getCurrentFloor());
        assertInstanceOf(DoorsOpenState.class, upper.getState());
        assertEquals(java.util.Set.of(0), upper.getStops());
    }
}
