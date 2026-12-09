# Elevator Control Simulation – Design Document

**Course:** CSE351 Design Patterns – Term Project (Option 10)
**Group members and contributions** — Pending confirmation from the official group list and team.
**Source repository** — [ElevatorSystem-DP351](https://github.com/furkantosun1607/ElevatorSystem-DP351). The representative still needs to confirm the submitted revision and evaluator access.
**Presentation** — The representative will add the verified unlisted YouTube link.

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
- A **benchmark** command replays the same seeded button presses for every algorithm
  and reports merged presses, served and pending calls, service wait and travel.

### Distinct features
1. Maintenance mode with automatic reassignment and a waiting queue.
2. Three interchangeable dispatching algorithms, including an energy-saving one.
3. Built-in benchmark that explains how the same sequence of button presses produces different numbers of served calls.

### Main user interactions
`call`, `go`, `step`, `run`, `status`, `strategy`, `maintenance`, `log`,
`stats`, `benchmark`, and `demo`. See the [README command reference](../README.md#cli-komutları) for configuration, validation and completion messages.

## 2. Class diagram

![Class diagram](diagrams/class-diagram.png)

## 3. Design patterns

### 3.1 State

**Problem.** An elevator reacts differently to the same event depending on what it is
doing. On a tick an idle car may start moving, a moving car handles a current-floor
stop or moves one floor, a car with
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
- *Why State:* each state's rules are in one small class and transitions are explicit.
  New behaviours can be added in state classes, with changes at the relevant transition points.
- *Costs:* six classes plus the state interface. The states need package-private access to the elevator's
  internals (`changeState`, `moveOneFloor`, `stops`), which couples them to `Elevator`.
  Each door opening creates a `DoorsOpenState` with its own dwell timer.

![State sequence](diagrams/seq-state.png)

### 3.2 Mediator

**Problem.** Floor panels, elevators and the waiting queue all need to cooperate: a
panel needs some car, a car that arrives must clear the right calls, a car that breaks
down must hand its calls to another car. If they referenced each other directly, every
panel would know every elevator (many-to-many coupling).

**Solution.** `ElevatorMediator` is the **Mediator** interface and `ElevatorController`
the **ConcreteMediator**. `FloorPanel` and `Elevator` are **Colleagues**: they only send
messages (`hallCall`, `carCall`, `elevatorArrived`, `elevatorOutOfService`) to the
mediator. The controller tracks assigned and waiting hall calls by floor and direction,
preserves their original timestamps through reassignment, and clears each call when
its assigned car opens at the requested floor. A call that cannot be reassigned enters
the queue. Retries keep its timestamp and emit a queue event only when it enters.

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

**Problem.** Assignment can favour near pickups, distribute stops across cars, or
concentrate work on cars already in use. The user can switch priorities at run time
and measure how each rule behaves.

**Solution.** `DispatchStrategy` is the **Strategy** interface with
`selectElevator(call, candidates)`. `NearestCarStrategy`, `LeastBusyStrategy` and
`EnergySavingStrategy` are **ConcreteStrategies**. `ElevatorController` is the
**Context**; `setStrategy` swaps the algorithm without changing the controller.
Existing assignments stay with their cars. The current strategy handles new calls and
waiting or reassigned calls. Nearest uses distance with a building-height direction
penalty and gives distance zero to a car at the pickup floor. Least busy compares
pending stop counts, then distance. Energy first looks for same-direction cars on the
way, then the nearest busy car, then the nearest idle car. Remaining ties follow car
registration order (ascending car ID in `Building`).

**Trade-offs.**
- *Alternative considered:* a `switch(mode)` inside the controller, or subclasses of
  the controller per algorithm (Template Method). The switch grows with every algorithm;
  subclassing cannot be changed at run time.
- *Why Strategy:* algorithms are isolated, unit-testable, and swappable while running.
- *Costs:* one class per algorithm; the strategies need read access to elevator state
  (floor, direction, stops), so `Elevator` exposes getters.

### Measured result

Output from `benchmark 60 42` with 10 floors and 3 cars on Java 17.

| Strategy | Merged | Served | Pending | Avg wait (ticks) | Max wait (ticks) | Floors travelled | Status |
|---|---:|---:|---:|---:|---:|---:|---|
| nearest | 15 | 45 | 0 | 5.47 | 21 | 90 | complete |
| leastbusy | 19 | 41 | 0 | 6.59 | 19 | 126 | complete |
| energy | 29 | 31 | 0 | 16.68 | 37 | 36 | complete |

The seed produces identical floors, directions and gaps of zero to two ticks for each
strategy. Each press either merges into an open call, opens a new call that is served,
or opens one that is still pending at the cutoff. Wait is measured from the first
press to door opening, over served calls only. A row is `partial` if any call,
cab motion or door dwell remains after up to 10,000 drain ticks. A row with zero
served calls has zero recorded wait.

On this trace, `energy` travelled 36 floors and had the highest average request wait.
It also merged more presses and served fewer distinct calls. Travel measures movement
in floors. Assessing physical energy or wait per passenger would require a different
model. Treat the table as one reproducible workload and check the request counts
alongside distance and wait before drawing conclusions.

![Strategy sequence](diagrams/seq-strategy.png)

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
Each display tracks all open cars on its floor. Events run synchronously in registration
order. The controller publishes assignment before adding a stop, so a call to a car
with open doors always reports assignment before immediate service.

An `ElevatorObserver` can change its subscription or call `enterMaintenance()` on
the observed car during either callback. The maintenance transition applies immediately.
It can deliver a nested state notification before the outer notification finishes.
Callback arguments describe the event and the car exposes its current state. After
notification, the interrupted movement or door-opening logic only continues if its
state is still active. An interrupted door opening leaves the hall call active.
Advance simulation time, end maintenance and submit requests outside these callbacks.

**Trade-offs.**
- *Alternative considered:* the elevator calling the displays directly, or displays
  polling every car each tick. Direct calls couple the model to the UI; polling wastes
  work and misses short events like a door opening.
- *Why Observer:* new displays or loggers can be added without changing `Elevator`;
  the statistics used by the benchmark come for free.
- *Costs:* every move notifies every display. The cost grows with floor count, and
  synchronous callbacks couple event processing time to subscriber work.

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

- A car moves at most one floor per tick. An idle car can use a tick to enter a moving
  state. Doors stay open for two ticks, and a new request at an open door resets the timer.
- A hall call represents a latched button. Passengers, capacity and destination transfers
  are outside the model. A car opening at an assigned floor may serve either direction.
- Maintenance stops the car at its current floor and clears its cabin destinations.
  Its hall calls remain active. Cabin buttons are refused during maintenance.
- LOOK and the assignment rules are heuristics. Continuous streams can extend a
  directional sweep, especially when calls keep resetting door dwell. The run limit
  makes unfinished work visible.

## 6. Testing

The 77 JUnit 5 cases cover LOOK in both directions, door dwell, waiting and reassignment,
runtime strategy changes, Observer event order and maintenance during callbacks,
statistics, benchmark accounting and partial runs, invalid input and locale independence.
The audit ran `mvn clean package` and `mvn test` on Windows with Java 17 and exercised
the generated JAR with 10 floors / 3 cars, 5 / 2 and 2 / 1. See the
[audit evidence](../wiki/project-review.md).

## 7. Use of AI tools

Claude and Claude Code (Anthropic) assisted with the initial Java simulation, tests,
PlantUML diagrams and draft design document. OpenAI Codex assisted with assignment
analysis, repository documentation, technical reviews, debugging, regression tests,
Maven/JAR verification, and revisions to the diagrams and documentation. The
[AI-use record](../wiki/ai-workflow.md) gives dates and scope. The team still needs to
confirm each member's contributions and ability to explain the submitted design and code.
