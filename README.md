# Campus Event Management

> A Java console application for registering participants in limited-capacity campus events, built around six cooperating design patterns.

**Course:** CSE336s – Software Design Patterns, Fall 2026
**Project:** Smart Campus Services – **Scenario B: Campus Event Management**

| | |
|---|---|
| **Team ID** | `<TEAM-ID>` |
| **Members** | `<Name 1>`, `<Name 2>`, `<Name 3>`, `<Name 4>`, `<Name 5>` |
| **Scenario** | B – Campus Event Management |
| **Java version** | `<17>` |
| **IDE** | IntelliJ IDEA (NetBeans compatible) |
| **Interface** | Console, driven by a scripted demo in `Main` |

---

## Table of contents

1. [Project description](#1-project-description)
2. [Features and business rules](#2-features-and-business-rules)
3. [Design patterns and their roles](#3-design-patterns-and-their-roles)
4. [How the patterns work together](#4-how-the-patterns-work-together)
5. [Architecture](#5-architecture)
6. [How to run](#6-how-to-run)
7. [Demonstration sequence](#7-demonstration-sequence)
8. [Team contributions](#8-team-contributions)
9. [Scope limits](#9-scope-limits)

---

## 1. Project description

### The problem

Campus events such as workshops, seminars and club activities have limited seating, and different kinds of participants (students and staff) have different registration privileges. Managing this by hand leads to:

- double bookings and overbooked events,
- unfair seat allocation when an event is full,
- no automatic handling when a seat is released,
- no record of who was told what and when.

### The solution

This application manages events and registrations in memory. It enforces capacity, places participants on a **waiting list** when an event is full, **promotes** them automatically when a seat is released, applies **different policies** for students and staff, rejects invalid operations with clear messages, and **notifies independent components** (a participant notice and an audit log) whenever a registration changes.

The focus of the project is the quality of the object-oriented design, not the interface: every pattern solves a real design problem and is exercised by the running demo.

---

## 2. Features and business rules

### Features

- Maintain events with ID, title, date, capacity, available seats and a registration status (open, full, closed).
- Register participants and view events and available seats.
- Register for an event and cancel an existing registration.
- Waiting list for full events, with automatic promotion when a seat opens.
- Two interchangeable registration policies (student and staff).
- Two independent reactions to every registration change (notification and audit log).
- A history of every registration request, including the ones that failed.

### Registration policies

| Rule | Student policy | Staff policy |
|---|---|---|
| Maximum active registrations | 3 events | Unlimited |
| Duplicate registration for the same event | Rejected | Rejected |
| Waiting-list position when the event is full | End of the list (first come, first served) | Front of the list (priority) |

### Event behaviour by state

| State | Register | Cancel |
|---|---|---|
| **OPEN** (seats available) | Seat confirmed. The event becomes FULL when the last seat is taken | Seat released |
| **FULL** (no seats left) | Participant joins the waiting list (if enabled), otherwise rejected | Seat released, first eligible waiting participant promoted. Leaving the waiting list is also allowed |
| **CLOSED** | Rejected | Rejected |

### Invalid operations and their exceptions

| Invalid case | Exception |
|---|---|
| Registering twice for the same event, or while already on its waiting list | `DuplicateRegistrationException` |
| Registering for a full event that has no waiting list | `EventFullException` |
| Cancelling a registration that does not exist | `RegistrationNotFoundException` |
| Registering or cancelling on a closed event | `EventClosedException` |
| Student exceeding the 3-event limit | `RegistrationLimitExceededException` |
| Unknown participant or event ID | `RegistrationException` |

All of these extend `RegistrationException`, so the controller catches one type and shows the message through the view.

---

## 3. Design patterns and their roles

Six patterns are integrated in one application: the three compulsory ones (MVC, Strategy, Observer) and three additional ones (State, Command, Facade). State and Command satisfy the breadth condition.

| # | Pattern | Design problem it solves |
|---|---|---|
| 1 | MVC | Keep data and rules, display, and input handling separate |
| 2 | Strategy | Registration rules differ by participant type and must be swappable without `if (student)` logic |
| 3 | Observer | Several independent components must react to the same registration change |
| 4 | State | An event behaves differently when open, full or closed |
| 5 | Command | Register and cancel requests must be objects, so they can be run uniformly and recorded |
| 6 | Facade | The controller must not know about policies, states, commands or observers |

### 3.1 MVC (compulsory)

**Role in the application:** divides the program into three layers so each can change independently. The model never prints, and the view never contains rules.

| MVC role | Classes |
|---|---|
| Model | `Event`, `Participant`, `Registration`, `ParticipantType` |
| View | `ConsoleView` |
| Controller | `EventController` |

**How it works:** the controller receives a request (for example, "register P1 for E1"), calls the facade, and sends the outcome or the error message to the view. Observer notifications reach the screen through the view as well, because `ParticipantNotifier` is given `view::showNotification` as its output function instead of printing itself.

**What it helps:**
- **Facade:** the facade is the only thing the controller talks to, which keeps the controller free of business logic.
- **Observer:** the output-function approach is what keeps the model free of any dependency on the view.

### 3.2 Strategy (compulsory)

**Role in the application:** encapsulates the rules that vary by participant type, namely the eligibility check and the waiting-list placement, behind one interface.

| Strategy role | Classes |
|---|---|
| Strategy interface | `RegistrationPolicy` |
| Concrete strategies | `StudentPolicy`, `StaffPolicy` |
| Context | `OpenState`, `FullState` (through `Event`) |
| Selection helper | `PolicyFactory` (a Simple Factory, not counted among the six) |

**How it works:** the facade asks `PolicyFactory` for the policy that matches the participant's type and passes it with the request. A state then calls `policy.checkEligibility(...)` and, for a full event, `policy.addToWaitlist(...)`. Adding a new participant category means adding one class and one line in the factory, with no change to existing classes.

**What it helps:**
- **State:** `FullState` delegates the waiting-list position to the strategy, and `OpenState` and `FullState` delegate eligibility, so the states contain no participant-type logic.
- **Command:** the chosen policy travels inside the `RegisterCommand`.

### 3.3 Observer (compulsory)

**Role in the application:** lets independent components react to every registration change without the event knowing who they are.

| Observer role | Classes |
|---|---|
| Subject | `Subject` (interface), implemented by `Event` |
| Observer interface | `EventObserver` |
| Concrete observers | `ParticipantNotifier`, `AuditLogger` |
| Event types | `RegistrationEventType`: `REGISTERED`, `WAITLISTED`, `CANCELLED`, `PROMOTED` |

**How it works:** `Event.notifyObservers(type, participant)` calls `update(...)` on every attached observer. `ParticipantNotifier` turns the change into a message for the participant. `AuditLogger` records a timestamped line with the seat count. The two do not know about each other, which is the "two independent reactions" the specification asks for.

**What it helps:**
- **State:** the states call `notifyObservers` at each change, so every transition (including a promotion from the waiting list) is reported automatically.
- **MVC:** the notifier outputs through the view without the model depending on it.
- **Command:** the command history records every *request*, while the audit log records every *change that actually happened*, so together they show the full picture.

### 3.4 State

**Role in the application:** moves the open / full / closed behaviour out of `Event` into separate state classes, so `Event` contains no status `if` statements.

| State role | Classes |
|---|---|
| Context | `Event` |
| State interface | `EventState` |
| Concrete states | `OpenState`, `FullState`, `ClosedState` |

**How it works:** `Event.register(...)` and `Event.cancel(...)` simply delegate to the current state object. The states also decide the transitions:

```
OPEN ──(last seat taken)──► FULL
FULL ──(seat released and not refilled)──► OPEN
any ──(close())──► CLOSED
```

`FullState` also owns the waiting-list logic: queueing a new participant, and promoting the first eligible waiting participant when a seat is released.

**What it helps:**
- **Strategy:** the states are the context that uses the policies.
- **Observer:** the states trigger the notifications.
- **Command:** a command does not need to know whether the event is open or full, because it just calls `event.register(...)` and the current state responds.

### 3.5 Command

**Role in the application:** turns "register" and "cancel" into objects, so every request is executed through one path and recorded together with its result.

| Command role | Classes |
|---|---|
| Command interface | `Command` |
| Concrete commands | `RegisterCommand`, `CancelCommand` |
| Receiver | `Event` |
| Invoker | `CommandHistory` |
| Client | `EventRegistrationFacade` |

**How it works:** the facade builds a command and hands it to `CommandHistory.run(...)`. The invoker executes it and records `OK` or `FAILED` with the reason (a duplicate, a full event, an unknown registration) in the history. The receiver is `Event`, not the state classes: the command calls `Event`, and `Event` delegates to its current state.

**What it helps:**
- **Facade:** the facade stays tiny, because creating and running a command replaces any request-handling logic.
- **Observer:** failed requests appear in the command history even though they never trigger a notification, since nothing changed.
- An `undo()` can be added later by changing only the two commands and the history.

### 3.6 Facade

**Role in the application:** provides a single, simple entry point in front of the events, policies, commands and observers.

| Facade role | Class |
|---|---|
| Facade | `EventRegistrationFacade` |

**How it works:** the facade owns the maps of events and participants, looks objects up by ID, chooses the policy, creates the command and runs it through the invoker. It also creates the observers once and attaches them to every event it adds. For the controller it exposes only simple methods such as `register`, `cancel`, `listEvents` and `getAuditLog`.

**What it helps:**
- **MVC:** the controller depends on the facade only, so adding or changing a pattern behind it never touches the controller or the view.
- **Strategy, Command, Observer:** it is the single place where they are wired together.

---

## 4. How the patterns work together

### Pattern dependency map

| Pattern | Uses / is used by |
|---|---|
| MVC | Controller calls **Facade**. View displays what the **Observer** and **Command** layers report |
| Facade | Selects a **Strategy**, builds a **Command**, attaches **Observers** |
| Command | Calls `Event`, the **State** context |
| State | Applies the **Strategy**, fires the **Observer** |
| Strategy | Used by the **State** classes |
| Observer | Triggered by the **State** classes, outputs through the **View** |

### What happens when someone registers for a full event

```
Controller.register("P2", "E1")
  └─► Facade.register
        ├─ PolicyFactory.forType(STAFF)           → StaffPolicy          (Strategy)
        └─ CommandHistory.run(RegisterCommand)                            (Command)
              └─► Event.register(p, policy)
                    └─► FullState.register                                (State)
                          ├─ policy.checkEligibility(p, event)           (Strategy)
                          ├─ policy.addToWaitlist(waitlist, p)           (Strategy: staff goes first)
                          └─ event.notifyObservers(WAITLISTED, p)        (Observer)
                                ├─► ParticipantNotifier → View prints notice   (MVC)
                                └─► AuditLogger records the change
        ← CommandHistory records "OK REGISTER ..."
```

If anything throws, `CommandHistory` records `FAILED`, and the controller catches the exception and shows its message through the view.

---

## 5. Architecture

### Layered view

```
┌──────────────────────────────────────────┐
│ View         ConsoleView                 │  prints only
└────────────────────▲─────────────────────┘
                     │
┌────────────────────┴─────────────────────┐
│ Controller   EventController             │  translates requests, catches exceptions
└────────────────────┬─────────────────────┘
                     │
┌────────────────────▼─────────────────────┐
│ Facade   EventRegistrationFacade         │  single entry point
└───────┬─────────────────────────┬────────┘
        │                         │
┌───────▼────────┐        ┌───────▼──────────────┐
│ Command        │        │ PolicyFactory →      │
│ CommandHistory │        │ Strategy policies    │
└───────┬────────┘        └───────┬──────────────┘
        │                         │
┌───────▼─────────────────────────▼────────┐
│ Model: Event (State context,             │──► EventState: Open / Full / Closed
│        Observer subject, Command         │──► EventObserver: Notifier, AuditLogger
│        receiver), Participant,           │
│        Registration                      │
└──────────────────────────────────────────┘
```

Dependencies point downwards only. The model never calls the facade, the controller or the view.

### Package structure

```
src/
├── Main.java                 scripted demo
├── model/                    Event, Participant, Registration, ParticipantType
├── exception/                RegistrationException and its subclasses
├── policy/                   RegistrationPolicy, StudentPolicy, StaffPolicy, PolicyFactory
├── state/                    EventState, OpenState, FullState, ClosedState
├── observer/                 Subject, EventObserver, RegistrationEventType,
│                             ParticipantNotifier, AuditLogger
├── command/                  Command, RegisterCommand, CancelCommand, CommandHistory
├── facade/                   EventRegistrationFacade
├── view/                     ConsoleView
└── controller/               EventController
docs/
└── classes.puml              UML class diagram source (PlantUML)
```

### Key design decisions

- **`Event` is both the State context and the Observer subject.** Its `register` and `cancel` methods only delegate to the current state, so rules never leak into the facade or the controller.
- **Both sides of a registration stay in sync inside `Event`.** `addRegistration` and `removeRegistration` also update the participant's own list.
- **The model never prints.** `ParticipantNotifier` receives an output function, so the model does not depend on the view.
- **Only the facade creates commands and owns the observers and the history.** The controller knows only the facade and the view.
- **Errors are checked exceptions** thrown by the model, policies and states, and caught in the controller.
- **Read-only views are returned** for the logs and registrations (`Collections.unmodifiableList`), so only the owning class can change them.

### UML

The full class diagram is in `docs/classes.puml` (PlantUML). Render it with the PlantUML plugin in IntelliJ, or paste it at plantuml.com. The diagram colors each pattern and shows the role of every class.

---

## 6. How to run

1. Clone the repository:
   ```
   git clone <repository-url>
   ```
2. Open the project in IntelliJ IDEA (or NetBeans).
3. Mark `src` as **Sources Root** (right-click `src` → *Mark Directory as* → *Sources Root*).
4. Make sure the project SDK is Java `<17>` or newer.
5. Run `Main.java`.

From the command line, in the project root:

```
javac -d out $(find src -name "*.java")
java -cp out Main
```

On Windows PowerShell:

```
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out Main
```

---

## 7. Demonstration sequence

`Main` runs this sequence with sample data: events E1–E5, and participants Ali, Omar and Mona (students) and Dr. Sara (staff).

| Step | Action | Pattern shown |
|---|---|---|
| 0 | Print the initial events | MVC (View) |
| 1 | Register Ali for E1, then register him again | Duplicate rejected |
| 2 | Register Omar for E1, so the event becomes **FULL** | State (OPEN → FULL), Observer |
| 3 | Mona (student) and then Dr. Sara (staff) try to join the full E1. Sara jumps to the front of the waiting list | State, Strategy (waiting-list priority) |
| 4 | Ali registers for E2 and E3, and the request for E4 is rejected | Strategy (student limit of 3) |
| 5 | Ali cancels E1. Dr. Sara is promoted automatically. Cancelling again is rejected | State, Observer (`PROMOTED`), exception |
| 6 | Close E4 and try to register. E5 (no waiting list) fills up and rejects the next person | State (CLOSED), exception |
| 7 | Try an unknown participant and an unknown event | Exception |
| End | Print events, registrations, the **command history** and the **audit log** | Command, Observer (second observer) |

Every `[NOTIFY]` line comes from `ParticipantNotifier`, and the audit log at the end comes from `AuditLogger`, which shows the two independent reactions to the same changes. The command history shows both the successful and the failed requests.

---

## 8. Team contributions

| Member | Responsibility |
|---|---|
| `<Name 1>` | Model, exceptions, sample data |
| `<Name 2>` | Strategy and policies |
| `<Name 3>` | State and waiting-list logic |
| `<Name 4>` | Observer and Command |
| `<Name 5>` | Facade, MVC (view and controller), `Main` demo, UML |

All members reviewed each other's code and are prepared to explain the whole system.

---

## 9. Scope limits

No authentication, online payments, QR-code scanning, ticket printing, external calendar integration, database, or real email/SMS service is implemented. Data is held in memory and created by `Main`.
