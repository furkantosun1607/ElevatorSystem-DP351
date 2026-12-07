package com.elevatorsim.strategy;

import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.Direction;
import com.elevatorsim.model.HallCall;

/** Small helpers shared by the strategies. */
final class Routes {
    private Routes() { }

    static int distance(Elevator e, int floor) {
        return Math.abs(e.getCurrentFloor() - floor);
    }

    /** True if the elevator is already travelling towards the call, in the call's direction. */
    static boolean isOnTheWay(Elevator e, HallCall call) {
        if (e.getDirection() != call.direction()) {
            return false;
        }
        return e.getDirection() == Direction.UP
                ? call.floor() >= e.getCurrentFloor()
                : call.floor() <= e.getCurrentFloor();
    }
}
