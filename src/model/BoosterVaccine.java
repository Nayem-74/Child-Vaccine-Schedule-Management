package model;

import java.time.LocalDate;

public class BoosterVaccine extends VaccineRecord {
    private int monthsAfterBirth;

    public BoosterVaccine(String childId, String childName, String vaccineName,
                          LocalDate birthDate, int monthsAfterBirth, String status) {
        super(childId, childName, vaccineName, birthDate, status);
        this.monthsAfterBirth = monthsAfterBirth;
    }

    public int getMonthsAfterBirth() {
        return monthsAfterBirth;
    }

    public void setMonthsAfterBirth(int monthsAfterBirth) {
        this.monthsAfterBirth = monthsAfterBirth;
    }

    @Override
    public LocalDate calculateDueDate() {
        return getBirthDate().plusMonths(monthsAfterBirth);
    }

    @Override
    public String getVaccineCategory() {
        return "Follow-up / Booster (" + monthsAfterBirth + " months)";
    }
}
