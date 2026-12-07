package com.elevatorsim.observer;

import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.HallCall;

import java.util.Map;
import java.util.TreeMap;

/** ConcreteObserver: collects wait-time and travel statistics used to compare strategies. */
public class StatsCollector implements ElevatorObserver, DispatchListener {
    private final Map<Integer, Integer> floorsTravelled = new TreeMap<>();
    private int servedCalls;
    private long totalWait;
    private long maxWait;

    @Override
    public void onFloorChanged(Elevator e, int floor) {
        floorsTravelled.merge(e.getId(), 1, Integer::sum);
    }

    @Override
    public void onHallCallServed(HallCall call, Elevator e, long waitTicks) {
        servedCalls++;
        totalWait += waitTicks;
        maxWait = Math.max(maxWait, waitTicks);
    }

    public int getServedCalls() {
        return servedCalls;
    }

    public double getAverageWait() {
        return servedCalls == 0 ? 0 : (double) totalWait / servedCalls;
    }

    public long getMaxWait() {
        return maxWait;
    }

    public int getTotalFloorsTravelled() {
        return floorsTravelled.values().stream().mapToInt(Integer::intValue).sum();
    }

    public String report() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Hall calls served : %d%n", servedCalls));
        sb.append(String.format("Average wait      : %.2f ticks%n", getAverageWait()));
        sb.append(String.format("Longest wait      : %d ticks%n", maxWait));
        sb.append(String.format("Floors travelled  : %d %s", getTotalFloorsTravelled(), floorsTravelled));
        return sb.toString();
    }
}
