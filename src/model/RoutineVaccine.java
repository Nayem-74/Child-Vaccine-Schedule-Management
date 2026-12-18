package model;

import java.time.LocalDate;

public class RoutineVaccine extends VaccineRecord {
    private int daysAfterBirth;

    public RoutineVaccine(String childId, String childName, String vaccineName,
                          LocalDate birthDate, int daysAfterBirth, String status) {
        super(childId, childName, vaccineName, birthDate, status);
        this.daysAfterBirth = daysAfterBirth;
    }

    public int getDaysAfterBirth() {
        return daysAfterBirth;
    }

    public void setDaysAfterBirth(int daysAfterBirth) {
        this.daysAfterBirth = daysAfterBirth;
    }

    @Override
    public LocalDate calculateDueDate() {
        return getBirthDate().plusDays(daysAfterBirth);
    }

    @Override
    public String getVaccineCategory() {
        return "Routine EPI (" + daysAfterBirth + " days)";
    }
}
