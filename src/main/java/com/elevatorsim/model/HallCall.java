package com.elevatorsim.model;

/**
 * A request made from a floor panel: "I am on floor X and want to go UP/DOWN".
 * Two hall calls are equal when they have the same floor and direction, so a
 * repeated button press does not create a duplicate request.
 */
public record HallCall(int floor, Direction direction) {
    public HallCall {
        if (direction == null || direction == Direction.IDLE) {
            throw new IllegalArgumentException("A hall call needs UP or DOWN");
        }
    }

    @Override
    public String toString() {
        return "floor " + floor + " " + direction.symbol();
    }
}
