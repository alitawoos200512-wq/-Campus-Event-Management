<div align="center">

# 🎟️ Campus Event Management

**CSE336s: Software Design Patterns — Fall 2026**
Ain Shams University · Faculty of Engineering · Computer Engineering and Software Systems Program

![Java 25](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![University](https://img.shields.io/badge/Ain%20Shams%20University-Faculty%20of%20Engineering-0b3d91)
![Course](https://img.shields.io/badge/Course-CSE336s-orange)

</div>

---

## 📖 Project Overview

A Java console application for registering students and staff in limited-capacity campus events (Smart Campus Services, **Scenario B**). It combines **six design patterns** and runs as a scripted demo with no user input.

| Feature | Summary |
| --- | --- |
| **Registration** | Register for and cancel events, with capacity enforced and duplicates rejected. |
| **Event States** | Events are open, full or closed. Closed events reject registration and cancellation. |
| **Waiting List** | Optional per event. The first eligible person in the list is promoted when a seat opens. |
| **Policies** | Students are limited to 3 events and join the end of the list. Staff have no limit and join the front. |
| **Notifications** | Participants are notified of changes, and each change is written to an audit log. |
| **Command History** | Records successful and failed register/cancel requests. |

---

## 🧠 Design Patterns

| Pattern | Main Classes |
| --- | --- |
| **MVC** | `model`, `ConsoleView`, `EventController` |
| **Strategy** | `RegistrationPolicy`, `StudentPolicy`, `StaffPolicy` |
| **Observer** | `ParticipantNotifier`, `AuditLogger` |
| **State** | `OpenState`, `FullState`, `ClosedState` |
| **Command** | `RegisterCommand`, `CancelCommand`, `CommandHistory` |
| **Facade** | `EventRegistrationFacade` |

---

## 🚀 How to Run

Requires **JDK 25** and Git.

```bash
git clone https://github.com/alitawoos200512-wq/-Campus-Event-Management.git campus-event-management
cd campus-event-management
javac -d out $(find src -name "*.java")
java -cp out Main
```

On Windows PowerShell, replace the `javac` line with:

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

> **Note:** JDK 17 fails with `class, interface, enum, or record expected` because `Main.java` has no class declaration. To fix it, add `public class Main {` above `main` and a closing `}` at the end of the file.

---

## 🗂️ Repository Structure

```text
campus-event-management/
├── src/
│   ├── main/           # Demo entry point and sample data
│   ├── model/          # Events, participants, registrations
│   ├── view/           # Console output
│   ├── controller/     # Actions and error handling
│   ├── facade/         # Single entry point       (Facade)
│   ├── policy/         # Student and staff rules  (Strategy)
│   ├── state/          # Open, Full, Closed       (State)
│   ├── command/        # Requests and history     (Command)
│   ├── observer/       # Notifier and audit log   (Observer)
│   └── exception/      # Registration errors
├── docs/
│   └── classes.puml    # UML class diagram (PlantUML)
└── README.md
```

---

## 👥 Team Members & Responsibilities

| # | Name | ID | Responsibility |
| --- | --- | --- | --- |
| 1 | `Amr Ahmed Nagy` | `2300162` | Model, exceptions, sample data |
| 2 | `Mohamed Ashraf Mohamed` | `2300475` | Strategy,policies,UML,view |
| 3 | `Omar Ahmed Morshed` | `2300131` | State,waiting-list logic,controller |
| 4 | `Ali Ahmed Ayman` | `2300346` | Observer,Command,demo,Facade |
---

## 📎 Deliverables & Links

| Deliverable | Link |
| --- | --- |
| 💻 GitHub Repository | https://github.com/alitawoos200512-wq/-Campus-Event-Management |
| 📐 UML Class Diagram | [docs/classes.puml](docs/classes.puml) |

---

## 📄 License

No license file is included in this repository.
