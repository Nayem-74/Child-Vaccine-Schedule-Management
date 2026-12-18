package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import model.BoosterVaccine;
import model.RoutineVaccine;
import model.VaccineRecord;

public class VaccineService {
    private ArrayList<VaccineRecord> records = new ArrayList<>();
    private final String filePath = "vaccines.csv";

    public VaccineService() {
        loadFromFile();
    }

    public boolean addRecord(VaccineRecord record) {
        for (VaccineRecord r : records) {
            if (r.getChildId().equalsIgnoreCase(record.getChildId())
                    && r.getVaccineName().equalsIgnoreCase(record.getVaccineName())) {
                return false;
            }
        }
        records.add(record);
        saveToFile();
        return true;
    }

    public int generateEpiSchedule(String childId, String childName, LocalDate birthDate) {
        int addedCount = 0;
        VaccineRecord[] defaultSchedule = {
            new RoutineVaccine(childId, childName, "BCG & OPV-0", birthDate, 0, "Pending"),
            new RoutineVaccine(childId, childName, "Pentavalent-1, PCV-1, bOPV-1, fIPV-1", birthDate, 42, "Pending"),
            new RoutineVaccine(childId, childName, "Pentavalent-2, PCV-2, bOPV-2", birthDate, 70, "Pending"),
            new RoutineVaccine(childId, childName, "Pentavalent-3, PCV-3, bOPV-3, fIPV-2", birthDate, 98, "Pending"),
            new BoosterVaccine(childId, childName, "MR-1", birthDate, 9, "Pending"),
            new BoosterVaccine(childId, childName, "MR-2 & TCV", birthDate, 15, "Pending")
        };

        for (VaccineRecord vr : defaultSchedule) {
            if (addRecord(vr)) {
                addedCount++;
            }
        }
        return addedCount;
    }

    public ArrayList<VaccineRecord> getAllRecords() {
        return records;
    }

    public VaccineRecord searchRecord(String childId, String vaccineName) {
        for (VaccineRecord r : records) {
            if (r.getChildId().equalsIgnoreCase(childId)
                    && r.getVaccineName().equalsIgnoreCase(vaccineName)) {
                return r;
            }
        }
        return null;
    }

    public boolean updateRecord(String childId, String childName, String vaccineName,
                                LocalDate birthDate, String status) {
        VaccineRecord r = searchRecord(childId, vaccineName);
        if (r != null) {
            r.setChildName(childName);
            r.setBirthDate(birthDate);
            r.setStatus(status);
            saveToFile();
            return true;
        }
        return false;
    }

    public boolean deleteRecord(String childId, String vaccineName) {
        VaccineRecord r = searchRecord(childId, vaccineName);
        if (r != null) {
            records.remove(r);
            saveToFile();
            return true;
        }
        return false;
    }

    public void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("Type,ChildId,ChildName,VaccineName,BirthDate,Offset,Status");
            writer.newLine();

            for (VaccineRecord r : records) {
                String type;
                int offset;

                if (r instanceof BoosterVaccine) {
                    type = "BOOSTER";
                    offset = ((BoosterVaccine) r).getMonthsAfterBirth();
                } else {
                    type = "ROUTINE";
                    offset = ((RoutineVaccine) r).getDaysAfterBirth();
                }

                String safeVaccineName = r.getVaccineName().replace(",", ";");
                String safeChildName = r.getChildName().replace(",", " ");

                writer.write(type + ","
                        + r.getChildId() + ","
                        + safeChildName + ","
                        + safeVaccineName + ","
                        + r.getBirthDate() + ","
                        + offset + ","
                        + r.getStatus());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving CSV file: " + e.getMessage());
        }
    }

    public void loadFromFile() {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }

        records.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length == 7) {
                    String type = parts[0].trim();
                    String childId = parts[1].trim();
                    String childName = parts[2].trim();
                    String vaccineName = parts[3].trim().replace(";", ",");
                    LocalDate birthDate = LocalDate.parse(parts[4].trim());
                    int offset = Integer.parseInt(parts[5].trim());
                    String status = parts[6].trim();

                    if ("BOOSTER".equalsIgnoreCase(type)) {
                        records.add(new BoosterVaccine(childId, childName, vaccineName, birthDate, offset, status));
                    } else {
                        records.add(new RoutineVaccine(childId, childName, vaccineName, birthDate, offset, status));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading CSV file: " + e.getMessage());
        }
    }
}
