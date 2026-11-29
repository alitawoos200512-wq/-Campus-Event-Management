# Campus Event Management

**Course:** CSE336s – Software Design Patterns, Fall 2026
**Project:** Smart Campus Services – **Scenario B: Campus Event Management**

| | |
|---|---|
| **Members** | `Ali Ahmed Ayman`, `Amr Ahmed Nagy`, `Mohamed Ashraf Mohamed`,`Omar Ahmed Morshed` |
| **Assigned scenario** | B – Campus Event Management |
| **Language / Java version** | Java `<17>` (IntelliJ IDEA / NetBeans) |
| **Interface** | Console (scripted demo in `Main`) |

---

## 1. Project description

Campus events such as workshops, seminars and club activities have limited seating, and different types of participants (students, staff) have different registration privileges. Handling registrations manually leads to double bookings, overbooked events, unfair seat allocation and no record of who was told what.

This project is a Java console application that manages events and registrations. It:

- keeps a set of events (ID, title, date, capacity, available seats) and participants (students and staff);
- registers participants for events and cancels registrations;
- handles full events through a **waiting list**, and promotes waiting participants automatically when a seat is released;
- applies different **registration policies** per participant type;
- notifies independent components (participant notices and an audit log) whenever registrations change;
- rejects invalid operations with clear messages.

All data is held in memory (sample data is created in `Main`). No database, network, payment, QR-code or calendar integration is used.

---

## 2. Business rules

### Registration policies (interchangeable)

| Rule | Student policy | Staff policy |
|---|---|---|
| Maximum active registrations | 3 events | Unlimited |
| Duplicate registration for the same event | Rejected | Rejected |
| Waiting-list position when event is full | End of the list (FIFO) | Front of the list (priority) |

### Event behaviour by state

| State | Register | Cancel |
|---|---|---|
| **OPEN** (seats available) | Seat is confirmed; event becomes FULL when the last seat is taken | Seat is released |
| **FULL** (no seats) | Participant is added to the waiting list (if enabled), otherwise rejected | Seat is released and the first eligible waiting participant is promoted; leaving the waiting list is also allowed |
| **CLOSED** | Rejected | Rejected |

### Invalid operations that are rejected

| Case | Exception |
|---|---|
| Registering twice for the same event (or while already waitlisted) | `DuplicateRegistrationException` |
| Registering for a full event that has no waiting list | `EventFullException` |
| Cancelling a registration that does not exist | `RegistrationNotFoundException` |
| Registering or cancelling on a closed event | `EventClosedException` |
| Student exceeding the 3-event limit | `RegistrationLimitExceededException` |
| Unknown participant or event ID | `RegistrationException` |

### Notifications (Observer events)

`REGISTERED`, `WAITLISTED`, `CANCELLED`, `PROMOTED`

Each change is reported independently to the participant (notification message) and to the audit log (timestamped entry).

---

## 3. Design patterns used

Six patterns are integrated in one application: the three compulsory ones plus three additional ones (State and Command satisfy the breadth condition).

| # | Pattern | Design problem it solves | Roles → classes |
|---|---|---|---|
| 1 | **MVC** (compulsory) | Separate data/rules, display, and input handling | Model: `Event`, `Participant`, `Registration`, `ParticipantType`<br>View: `ConsoleView`<br>Controller: `EventController` |
| 2 | **Strategy** (compulsory) | Registration rules differ by participant type and must be swappable without `if (student)` logic | Strategy: `RegistrationPolicy`<br>Concrete: `StudentPolicy`, `StaffPolicy`<br>Context: `OpenState`, `FullState` (via `Event`) |
| 3 | **Observer** (compulsory) | Several independent components must react to a registration change | Subject: `Event`<br>Observer: `EventObserver`<br>Concrete: `ParticipantNotifier`, `AuditLogger` |
| 4 | **State** | An event behaves differently when open, full or closed | Context: `Event`<br>State: `EventState`<br>Concrete: `OpenState`, `FullState`, `ClosedState` |
| 5 | **Command** | Register and cancel must be treated as objects (uniform execution, history of successes and failures) | Command: `Command`<br>Concrete: `RegisterCommand`, `CancelCommand`<br>Invoker: `CommandHistory` |
| 6 | **Facade** | The controller should not know about policies, states, commands or observers | `EventRegistrationFacade` |

**Supporting helper (not counted as one of the six):** `PolicyFactory` is a Simple Factory that maps a `ParticipantType` to its `RegistrationPolicy`, keeping that decision in one place.

### How the patterns interact

1. The **Controller** calls the **Facade**.
2. The Facade looks up the objects, chooses a policy through `PolicyFactory` (**Strategy**) and wraps the request in a **Command**.
3. `CommandHistory` executes the command, which calls `Event.register(...)` or `Event.cancel(...)`.
4. `Event` delegates to its current **State**, which applies the policy, changes seats/waiting list, and may switch the event to another state.
5. Each change makes `Event` (the **Observer** subject) notify `ParticipantNotifier` and `AuditLogger`.
6. Results and errors are shown through the **View** (MVC).

---

## 4. Project architecture

### Package structure

```
src/
├── Main.java                 Scripted demo
├── model/                    Event, Participant, Registration, ParticipantType
├── exception/                RegistrationException and specific subclasses
├── policy/                   RegistrationPolicy, StudentPolicy, StaffPolicy, PolicyFactory
├── state/                    EventState, OpenState, FullState, ClosedState
├── observer/                 RegistrationEventType, EventObserver, ParticipantNotifier, AuditLogger
├── command/                  Command, RegisterCommand, CancelCommand, CommandHistory
├── facade/                   EventRegistrationFacade
├── view/                     ConsoleView
└── controller/               EventController
```

### Layered view

```
   ┌──────────────────────────────┐
   │  View        ConsoleView     │  prints only
   └──────────────▲───────────────┘
                  │
   ┌──────────────┴───────────────┐
   │  Controller  EventController │  translates requests, catches exceptions
   └──────────────┬───────────────┘
                  │
   ┌──────────────▼───────────────┐
   │  Facade  EventRegistrationFacade
   └──────┬───────────────┬───────┘
          │               │
   ┌──────▼──────┐  ┌─────▼────────────┐
   │  Command    │  │ PolicyFactory →  │
   │  History    │  │ Strategy policy  │
   └──────┬──────┘  └─────┬────────────┘
          │               │
   ┌──────▼───────────────▼───────┐
   │  Model: Event (State context, │
   │  Observer subject)            │──► EventState (Open / Full / Closed)
   │  Participant, Registration    │──► EventObserver (Notifier, AuditLogger)
   └───────────────────────────────┘
```

### Key design decisions

- **`Event` is both the State context and the Observer subject.** Its `register` and `cancel` methods only delegate to the current state, so business rules never leak into the Facade or Controller.
- **Both sides of a registration stay in sync inside `Event`.** `addRegistration` / `removeRegistration` also update the participant's list.
- **The model never prints.** `ParticipantNotifier` receives an output function (`view::showNotification`), so the model does not depend on the View.
- **Only the Facade creates commands and owns the observers and history.** The Controller knows only the Facade and the View.
- **Errors are checked exceptions** thrown by the model/states and caught in the Controller, which sends the message to the View.

---

## 5. How to run

1. Clone the repository:
   ```
   git clone <repository-url>
   ```
2. Open the project in IntelliJ IDEA (or NetBeans).
3. Mark `src` as **Sources Root** (right-click `src` → *Mark Directory as* → *Sources Root*).
4. Make sure the project SDK is Java `<17>` or newer.
5. Run `Main.java`.

Or from the command line (from the project root):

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

## 6. Demonstration sequence

`Main` runs this sequence with sample data (events E1–E5, participants P1–P4: students Ali, Omar, Mona and staff Dr. Sara):

| Step | Action | Pattern shown |
|---|---|---|
| 0 | Print initial events | MVC (View) |
| 1 | Register Ali for E1, then register him again | Strategy / exception (duplicate rejected) |
| 2 | Register Omar for E1 – event becomes **FULL** | State (OPEN → FULL), Observer |
| 3 | Mona (student) then Dr. Sara (staff) try to join the full E1 – Sara jumps to the front of the waiting list | State, Strategy (waitlist priority) |
| 4 | Ali registers for E2, E3, then E4 – third extra event rejected (student limit of 3) | Strategy (student policy) |
| 5 | Ali cancels E1 – first waiting participant is promoted; cancelling again is rejected | State (FULL → OPEN), Observer (`PROMOTED`), exception |
| 6 | Close E4 and try to register; E5 (no waiting list) fills up and rejects the next person | State (CLOSED), exception |
| 7 | Print registrations, **command history** and **audit log** | Command, Observer (second observer), Facade |

Every `[NOTIFY]` line in the output comes from `ParticipantNotifier`, and the audit log at the end comes from `AuditLogger`, which shows the two independent reactions to the same events.

---

## 7. Team contributions

| Member | Responsibility |
|---|---|
| `<Name 1>` | Model, exceptions, sample data |
| `<Name 2>` | Strategy and policies |
| `<Name 3>` | State and waiting-list logic |
| `<Name 4>` | Observer and Command |
| `<Name 5>` | Facade, MVC (View/Controller), `Main` demo |

All members reviewed each other's code and are prepared to explain the whole system.

---

## 8. Scope limits

No authentication, online payments, QR-code scanning, ticket printing, external calendar integration, database or real email/SMS service is implemented.
