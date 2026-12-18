package model;

import java.time.LocalDate;

public abstract class VaccineRecord {
    private String childId;
    private String childName;
    private String vaccineName;
    private LocalDate birthDate;
    private String status;

    public VaccineRecord(String childId, String childName, String vaccineName,
                         LocalDate birthDate, String status) {
        this.childId = childId;
        this.childName = childName;
        this.vaccineName = vaccineName;
        this.birthDate = birthDate;
        this.status = status;
    }

    public String getChildId() {
        return childId;
    }

    public String getChildName() {
        return childName;
    }

    public String getVaccineName() {
        return vaccineName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getStatus() {
        return status;
    }

    public void setChildName(String childName) {
        this.childName = childName;
    }

    public void setVaccineName(String vaccineName) {
        this.vaccineName = vaccineName;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public abstract LocalDate calculateDueDate();

    public abstract String getVaccineCategory();
}
