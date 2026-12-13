package university.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import university.exception.ValidationException;
import university.model.Enrollee;
import university.model.ExternalAuditor;
import university.model.GraduateStudent;
import university.model.InternationalExchangeStudent;
import university.model.RegularUndergrad;
import university.model.TeachingAssistant;

public class RecordService {
    private final List<Enrollee> records = new ArrayList<Enrollee>();

    // same 5 people from the old main()
    public void loadSampleData() {
        register(new RegularUndergrad("2026-001", "Maria Santos", "BS Information Technology"));
        register(new GraduateStudent("2026-002", "Juan Dela Cruz", "AI in Distributed Systems"));
        register(new InternationalExchangeStudent("2026-003", "Kenji Takahashi", "Tokyo Tech", "ACTIVE"));
        register(new TeachingAssistant("2026-004", "Elena Reyes", "CS101 - Intro to Programming"));
        register(new ExternalAuditor("2026-005", "Carlos Mendoza", "Department of Science and Tech"));
    }

    public void register(Enrollee record) {
        if (record == null) {
            throw new ValidationException("Record must not be empty.");
        }
        for (Enrollee existing : records) {
            if (existing.getId().equalsIgnoreCase(record.getId())) {
                throw new ValidationException("ID " + record.getId() + " is already registered to "
                        + existing.getFullName() + ".");
            }
        }
        records.add(record);
    }

    // gives an error instead of crashing on a bad index
    public Enrollee getByIndex(int index) {
        if (index < 0 || index >= records.size()) {
            throw new ValidationException("Invalid index. Enter a number from 0 to " + (records.size() - 1) + ".");
        }
        return records.get(index);
    }

    public List<Enrollee> getAll() {
        return Collections.unmodifiableList(records);
    }

    public int size() {
        return records.size();
    }

    public boolean isEmpty() {
        return records.isEmpty();
    }
}
