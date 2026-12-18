# Child Vaccine Schedule & Reminder System (Java Swing)

![Java](https://img.shields.io/badge/Java-8%2B-orange)
![GUI](https://img.shields.io/badge/GUI-Java%20Swing-blue)
![IDE](https://img.shields.io/badge/IDE-Eclipse-purple)
![Storage](https://img.shields.io/badge/Storage-CSV-green)

A desktop **Java Swing** application modeled on Bangladesh's **EPI (Expanded Programme on Immunization)** child vaccination schedule. Built as a university OOP project demonstrating the **4 Pillars of OOP**, `ArrayList`, CSV file persistence, and Swing GUI components (`JFrame`, `JTextField`, `JButton`, `JTable`).

---

## Features
- **Auto-Generate EPI Schedule:** Enter a Child ID, Name, and Birth Date (`YYYY-MM-DD`) to automatically generate standard Bangladesh EPI milestones (`BCG & OPV-0`, `Pentavalent`, `PCV`, `bOPV`, `fIPV`, `MR-1`, `MR-2 & TCV`).
- **Full CRUD Operations:** Add custom routine or booster vaccines, update completion status, and delete records with confirmation dialogs.
- **Smart Reminder Alerts:** Flags pending vaccines that are **overdue** or **due within 14 days** of today's date.
- **Search by Child ID:** Filters the `JTable` to show records for a specific child.
- **Automatic CSV Persistence:** Automatically saves and loads all records from `vaccines.csv` on startup and after every change.

---

## 4 Pillars of OOP Coverage
| Pillar | Where It's Used |
| :--- | :--- |
| **Encapsulation** | `private` fields with getters/setters in `VaccineRecord`, `RoutineVaccine`, and `BoosterVaccine`. |
| **Abstraction** | `abstract class VaccineRecord` with abstract methods `calculateDueDate()` and `getVaccineCategory()`. |
| **Inheritance** | `RoutineVaccine` and `BoosterVaccine` extend `VaccineRecord`. |
| **Polymorphism** | `ArrayList<VaccineRecord>` holds mixed subclasses and invokes `calculateDueDate()` dynamically (`plusDays` vs. `plusMonths`). |

---

## Project Structure
```text
Child-Vaccine-Schedule-Management/
├── .classpath
├── .gitignore
├── .project
├── README.md
├── screenshots/
└── src/
    ├── main/
    │   └── Main.java
    ├── model/
    │   ├── VaccineRecord.java
    │   ├── RoutineVaccine.java
    │   └── BoosterVaccine.java
    ├── service/
    │   └── VaccineService.java
    └── ui/
        └── VaccineManagementGUI.java
```

---

## How to Import & Run in Eclipse
1. Clone or extract this repository.
2. Open **Eclipse** -> **File -> Import... -> General -> Existing Projects into Workspace**.
3. Select the `Child-Vaccine-Schedule-Management` folder and click **Finish**.
4. Right-click `src/main/Main.java` -> **Run As -> Java Application**.

### Or Run via Terminal
```bash
javac -d bin src/model/*.java src/service/*.java src/ui/*.java src/main/*.java
java -cp bin main.Main
```

---

## Screenshots
> Add screenshots of your running `JFrame` window into the `screenshots/` folder and link them below:
```markdown
![Main GUI](screenshots/main-gui.png)
![Reminder Alert](screenshots/reminder-popup.png)
```
