package com.elevatorsim.building;

import com.elevatorsim.controller.ElevatorMediator;
import com.elevatorsim.model.Direction;

/**
 * MEDIATOR pattern – Colleague: the up/down call buttons on one floor.
 * It knows nothing about the elevators; it only notifies the mediator.
 */
public class FloorPanel {
    private final int floor;
    private final boolean hasUp;
    private final boolean hasDown;
    private final ElevatorMediator mediator;

    public FloorPanel(int floor, int topFloor, ElevatorMediator mediator) {
        this.floor = floor;
        this.hasUp = floor < topFloor;
        this.hasDown = floor > 0;
        this.mediator = mediator;
    }

    public boolean press(Direction direction) {
        if (direction == Direction.UP && !hasUp) {
            throw new IllegalArgumentException("Top floor has no UP button");
        }
        if (direction == Direction.DOWN && !hasDown) {
            throw new IllegalArgumentException("Ground floor has no DOWN button");
        }
        return mediator.hallCall(floor, direction);
    }

    public int getFloor() {
        return floor;
    }
}
