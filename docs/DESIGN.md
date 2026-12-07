# Elevator Control Simulation – Design Document

**Course:** CSE351 Design Patterns – Term Project (Option 10)
**Group members:** _Name 1 (State)_, _Name 2 (Mediator + Strategy)_, _Name 3 (Observer + CLI)_
**Repository / ZIP:** _link_
**Video:** _unlisted YouTube link_

## 1. Overview

Buildings with several elevators need a controller that decides which car answers
each call. A bad decision means long waits for passengers and wasted energy, and a
car that breaks down must not leave people waiting forever.

This project simulates such a building on the command line:

- Passengers press **hall buttons** (floor + up/down) and **cabin buttons** (target floor).
- A central **controller** assigns each hall call to one car using a **dispatching
  algorithm that can be changed at run time** (nearest car, least busy, energy saving).
- Each car runs a **LOOK** schedule: it keeps its direction while it has stops ahead,
  then reverses.
- Cars can be put into **maintenance**; their open calls are automatically handed to
  other cars, and calls wait in a queue if no car is in service.
- **Floor displays**, an **event log** and a **statistics collector** update whenever a
  car moves or changes state.
- A **benchmark** command runs the same random traffic with every algorithm and
  compares average wait, longest wait and floors travelled (energy).

### Distinct features
1. Maintenance mode with automatic reassignment and a waiting queue.
2. Three interchangeable dispatching algorithms, including an energy-saving one.
3. Built-in benchmark that compares the algorithms on identical traffic.

### Main user interactions
`call`, `go`, `step`, `run`, `status`, `strategy`, `maintenance`, `stats`,
`benchmark`, `demo` – see the README.

## 2. Class diagram

![Class diagram](diagrams/class-diagram.png)

## 3. Design patterns

### 3.1 State

**Problem.** An elevator reacts differently to the same event depending on what it is
doing. On a tick an idle car may start moving, a moving car moves one floor, a car with
open doors counts down, and a car in maintenance does nothing. A new stop is accepted
normally, keeps the doors open if it is for the current floor, or is refused in
maintenance. Written with `if/switch` on a status field, these rules would be spread
over every method of `Elevator`.

**Solution.** `Elevator` is the **Context** and holds a reference to an `ElevatorState`.
Each state (`IdleState`, `MovingUpState`, `MovingDownState`, `DoorsOpenState`,
`MaintenanceState`) implements `onTick`, `addStop`, `enterMaintenance` and
`exitMaintenance`, and decides the next state itself. Shared behaviour (adding a stop,
the LOOK "what next" decision, going into maintenance) lives in `AbstractElevatorState`.

**Trade-offs.**
- *Alternative considered:* an `enum Status` with `switch` statements in `Elevator`.
  Fewer classes, but every new state (e.g. a future `EmergencyState`) would require
  editing every method, and the transition rules would be hard to test separately.
- *Why State:* each state's rules are in one small class, transitions are explicit,
  adding a state does not touch the others (Open/Closed principle).
- *Costs:* six extra classes; the states need package-private access to the elevator's
  internals (`changeState`, `moveOneFloor`, `stops`), which couples them to `Elevator`.
  `DoorsOpenState` keeps its own timer, so a new state object is created on each
  transition instead of sharing singletons.

![State sequence](diagrams/seq-state.png)

### 3.2 Mediator

**Problem.** Floor panels, elevators and the waiting queue all need to cooperate: a
panel needs some car, a car that arrives must clear the right calls, a car that breaks
down must hand its calls to another car. If they referenced each other directly, every
panel would know every elevator (many-to-many coupling).

**Solution.** `ElevatorMediator` is the **Mediator** interface and `ElevatorController`
the **ConcreteMediator**. `FloorPanel` and `Elevator` are **Colleagues**: they only send
messages (`hallCall`, `carCall`, `elevatorArrived`, `elevatorOutOfService`) to the
mediator. The controller keeps the assigned and waiting calls, measures wait times and
redistributes calls.

**Trade-offs.**
- *Alternative considered:* panels calling elevators directly, or the Observer pattern
  between panels and cars. Both spread the coordination logic and make reassignment
  after a breakdown hard to implement in one place.
- *Why Mediator:* all coordination rules are in one class; panels and cars stay simple
  and reusable; a different controller can be plugged in through the interface.
- *Costs:* the controller can grow into a "god object". We limit this by moving the
  "which car" decision to the Strategy pattern and reporting to the Observer pattern.

![Mediator sequence](diagrams/seq-mediator.png)

### 3.3 Strategy

**Problem.** There is no single best dispatching algorithm: nearest-car minimises wait
time, least-busy balances the load, energy-saving avoids starting parked cars. The user
must be able to switch at run time, and we want to compare them.

**Solution.** `DispatchStrategy` is the **Strategy** interface with
`selectElevator(call, candidates)`. `NearestCarStrategy`, `LeastBusyStrategy` and
`EnergySavingStrategy` are **ConcreteStrategies**. `ElevatorController` is the
**Context**; `setStrategy` swaps the algorithm without changing the controller.
`Benchmark` runs the same traffic with each strategy.

**Trade-offs.**
- *Alternative considered:* a `switch(mode)` inside the controller, or subclasses of
  the controller per algorithm (Template Method). The switch grows with every algorithm;
  subclassing cannot be changed at run time.
- *Why Strategy:* algorithms are isolated, unit-testable, and swappable while running.
- *Costs:* one class per algorithm; the strategies need read access to elevator state
  (floor, direction, stops), so `Elevator` exposes getters.

Example benchmark output (10 floors, 3 cars, 60 calls, seed 42):

| strategy | avg wait (ticks) | max wait | floors travelled |
|---|---|---|---|
| nearest | 4.27 | 21 | 77 |
| leastbusy | 6.09 | 17 | 128 |
| energy | 16.68 | 37 | 36 |

Energy saving travels less than half the floors of nearest-car, at the cost of much
longer waits: the trade-off is now measurable.

![Strategy sequence](diagrams/seq-strategy.png)

### 3.4 Observer

**Problem.** Many parts must react when a car moves or changes state: one display per
floor, the console log and the statistics. The controller's events (call assigned,
served) are also needed by the log and the statistics. The elevator should not know
these classes.

**Solution.** `Elevator` is a **Subject** for `ElevatorObserver`
(`onFloorChanged`, `onStateChanged`); `ElevatorController` is a **Subject** for
`DispatchListener` (`onHallCallAssigned`, `onHallCallQueued`, `onHallCallServed`).
**ConcreteObservers:** `FloorDisplay` (one per floor), `ConsoleLogger`, `StatsCollector`.

**Trade-offs.**
- *Alternative considered:* the elevator calling the displays directly, or displays
  polling every car each tick. Direct calls couple the model to the UI; polling wastes
  work and misses short events like a door opening.
- *Why Observer:* new displays or loggers can be added without changing `Elevator`;
  the statistics used by the benchmark come for free.
- *Costs:* notification order is not guaranteed by design; with many floors every move
  notifies every display (N × events); debugging the event flow is less direct.

![Observer sequence](diagrams/seq-observer.png)

## 4. Pattern mapping table

| Pattern | Problem it solves | Role | Class(es) |
|---|---|---|---|
| State | Elevator behaviour depends on its current mode | Context | `Elevator` |
| | | State | `ElevatorState` (+ `AbstractElevatorState`) |
| | | ConcreteState | `IdleState`, `MovingUpState`, `MovingDownState`, `DoorsOpenState`, `MaintenanceState` |
| Mediator | Panels and cars must cooperate without knowing each other | Mediator | `ElevatorMediator` |
| | | ConcreteMediator | `ElevatorController` |
| | | Colleague | `FloorPanel`, `Elevator` |
| Strategy | Dispatching algorithm must be swappable and comparable | Strategy | `DispatchStrategy` |
| | | ConcreteStrategy | `NearestCarStrategy`, `LeastBusyStrategy`, `EnergySavingStrategy` |
| | | Context | `ElevatorController` |
| Observer | Displays, log and stats must react to events | Subject | `Elevator`, `ElevatorController` |
| | | Observer | `ElevatorObserver`, `DispatchListener` |
| | | ConcreteObserver | `FloorDisplay`, `ConsoleLogger`, `StatsCollector` |

## 5. Assumptions and limitations

- Time is discrete: one tick = one floor; doors stay open for 2 ticks.
- No passenger capacity limit; a car stops for a hall call even if the call's direction
  differs from its travel direction.
- A car entering maintenance stops at its current floor.

## 6. Testing

20 JUnit 5 tests (`mvn test`) cover state transitions and the LOOK order, maintenance
behaviour, each dispatching strategy, reassignment and queueing in the controller, and
observer notifications.

## 7. Use of AI tools

_Fill in honestly, as required by the assignment._ Example: Claude (Anthropic) was used
to discuss the design, generate an initial code skeleton, unit tests, PlantUML diagrams
and a first draft of this document. All group members reviewed, modified and tested the
code and can explain every part of it.
