# Campus Incident Notification and Response Management System

A console-based Java application for reporting campus incidents and notifying the
responders who subscribe to them. It demonstrates two classic design patterns:

- **Strategy Pattern** for swappable notification channels (Email, SMS, In-App).
- **Observer Pattern** for automatic status-change alerts to subscribed responders.

No external libraries are required. The project runs with Maven or with plain
`javac` / `java`.

---

## 1. Features

### Incident management
- Create incidents with an auto-generated ID (`INC-0001`, `INC-0002`, ...).
- Capture title, description, location, and priority (`LOW`, `MEDIUM`, `HIGH`).
- View all incidents with status, priority, location, subscribers, and timestamps.
- Advance status through the lifecycle: `REPORTED -> IN_PROGRESS -> RESOLVED`.
  Invalid transitions (for example, skipping a step or moving backwards) are rejected.
- Enum-based priority and status types.

### Notification strategies
- `NotificationStrategy` interface with `send(String recipient, String message)`.
- Concrete console simulations:
  - `EmailNotificationStrategy`
  - `SMSNotificationStrategy`
  - `InAppNotificationStrategy`
- `NotificationContext` (the notifier) holds the current strategy and exposes `setStrategy()`.
- The user selects a channel from the main menu. A registry-based
  `NotificationStrategyFactory` creates the strategy, so the console/management
  classes contain no `if/else` or `switch` on notification type.

### Observer subscriptions
- `Subject` and `Observer` interfaces.
- `Incident` is the concrete subject and owns its own subscriber list.
- Concrete observers:
  - `LaboratoryTechnician`
  - `ITSupportStaff`
  - `DepartmentCoordinator`
- Subscribe/unsubscribe each observer per incident from the menu.
- Status changes automatically call `update(...)` on **currently subscribed**
  observers only. Unsubscribed observers are excluded.
- `Incident` only calls `Observer.update(event)`; it never calls
  role-specific methods.
- Observers deliver messages through the shared `NotificationContext`, so the
  active strategy is resolved at runtime. Changing strategy does not require
  changing observer classes, and adding/removing observers does not require
  changing strategy classes.

### Demo
- Menu option **7) Run demo scenario** runs the required flow automatically:
  1. Create a `HIGH` priority incident (status `REPORTED`).
  2. Select the Email strategy.
  3. Execute the strategy with an incident summary.
  4. Subscribe all three responders.
  5. Advance to `IN_PROGRESS`; all three receive notifications.
  6. Unsubscribe the Laboratory Technician.
  7. Swap the strategy to SMS at runtime.
  8. Advance to `RESOLVED`; only the two remaining subscribers are notified.

---

## 2. Project structure

```
campus-incident-system/
|-- pom.xml
|-- README.md
|-- run.bat
|-- run.sh
|-- docs/
|   `-- uml-class-diagram.mmd
`-- src/main/java/com/campus/incident/
    |-- app/
    |   |-- Main.java                  # composition root
    |   |-- ConsoleApplication.java    # menu and input handling
    |   `-- DemoRunner.java            # automated end-to-end scenario
    |-- model/
    |   |-- Incident.java              # concrete Subject
    |   |-- IncidentPriority.java      # enum
    |   |-- IncidentStatus.java        # enum + transition rules
    |   `-- IncidentStatusChangedEvent.java
    |-- observer/
    |   |-- Subject.java
    |   |-- Observer.java
    |   |-- AbstractIncidentObserver.java
    |   |-- LaboratoryTechnician.java
    |   |-- ITSupportStaff.java
    |   `-- DepartmentCoordinator.java
    |-- service/
    |   `-- IncidentService.java
    |-- strategy/
    |   |-- NotificationStrategy.java
    |   |-- EmailNotificationStrategy.java
    |   |-- SMSNotificationStrategy.java
    |   |-- InAppNotificationStrategy.java
    |   |-- NotificationContext.java
    |   `-- NotificationStrategyFactory.java
    `-- util/
        `-- InputReader.java
```

Pattern-implementation comments are marked in the source with
`OBSERVER PATTERN` and `STRATEGY PATTERN`.

---

## 3. Requirements

- **JDK 17 or newer** (the project was compiled and tested with JDK 21).
- Maven 3.8+ is optional; plain `javac` works because there are no runtime dependencies.

---

## 4. Compile and run

### Option A: Maven

```bash
cd campus-incident-system
mvn clean package
java -jar target/campus-incident-system-1.0.0.jar
```

Or run directly without packaging:

```bash
mvn compile exec:java
```

### Option B: Plain Java (Windows)

From the project root in Command Prompt:

```bat
run.bat
```

Or manually in PowerShell:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$files = Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out com.campus.incident.app.Main
```

### Option C: Plain Java (macOS / Linux / Git Bash)

```bash
chmod +x run.sh
./run.sh
```

Or manually:

```bash
mkdir -p out
find src/main/java -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out com.campus.incident.app.Main
```

### Quick demo run

Start the app and choose **7**, or pipe the demo choice on a shell that supports it:

```bash
printf '7\n8\n' | java -cp out com.campus.incident.app.Main
```

---

## 5. Menu map

| Option | Action |
|---|---|
| 1 | Create an incident |
| 2 | View all incidents |
| 3 | Update incident status (one valid step at a time) |
| 4 | Subscribe/unsubscribe responders for a selected incident |
| 5 | Send an incident summary using the current strategy |
| 6 | Change the notification strategy (Email / SMS / In-App) |
| 7 | Run the automated demo scenario |
| 8 | Exit |

Suggested manual walkthrough:

1. Option **6** - select a notification strategy.
2. Option **1** - create an incident.
3. Option **4** - subscribe two or three responders.
4. Option **5** - send an immediate summary through the selected strategy.
5. Option **3** - advance to `IN_PROGRESS` and observe the notifications.
6. Option **4** - unsubscribe one responder.
7. Option **3** - advance to `RESOLVED`; only remaining subscribers are notified.

---

## 6. UML class diagram

The Mermaid class diagram is in [`docs/uml-class-diagram.mmd`](docs/uml-class-diagram.mmd).
It shows both interfaces, all concrete strategies/observers, `Incident`,
`IncidentService`, the UI/demo classes, and their relationships.

To render it:
- GitHub/GitLab renders `.mmd`/Mermaid blocks automatically in Markdown.
- Or paste the file contents into <https://mermaid.live>.

---

## 7. Design notes

### Strategy Pattern
- `NotificationStrategy` is the abstraction. `EmailNotificationStrategy`,
  `SMSNotificationStrategy`, and `InAppNotificationStrategy` are interchangeable
  implementations.
- `NotificationContext` is the context/notifier. `ConsoleApplication` and
  `DemoRunner` only call `setStrategy(...)`; they never branch on a channel type.
- `NotificationStrategyFactory` owns the channel registry and creation logic.
  A new channel can be added by registering another supplier, without touching
  the menu or management classes.

### Observer Pattern
- `Incident implements Subject` and maintains a `List<Observer>` of subscribers.
- `Incident.changeStatus(...)` validates the transition, builds an immutable
  `IncidentStatusChangedEvent`, and calls `notifyObservers(event)`.
- Each observer extends `AbstractIncidentObserver`, formats a role-specific
  message, and sends it through its injected `NotificationContext`.
- Subscribe/unsubscribe operations are per incident. An unsubscribed observer
  receives no subsequent notifications.
- The concrete observers are not referenced by `Incident`; the service and
  composition root wire them in.

### Assumptions
- Notification channels are simulations that print formatted console output.
- Contact strings (`lab.technician@campus.edu`, etc.) are simulated addresses;
  the same recipient string is passed to whichever channel is active.
- Status transitions are intentionally forward-only and one step at a time.
- Incidents and subscriptions live in memory for the duration of the program.
#   c a m p u s - i n c i d e n - s y s t e m  
 