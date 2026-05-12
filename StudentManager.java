import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class StudentManager {
    private List<Student> students;

    public StudentManager() {
        this.students = new ArrayList<>();
    }

    public void addStudent(Student student) throws Exception {
        if (findStudentById(student.getId()).isPresent()) {
            throw new Exception("Student with ID " + student.getId() + " already exists.");
        }
        students.add(student);
        updateRanks();
    }

    public void updateStudent(Student updatedStudent) throws Exception {
        Optional<Student> existing = findStudentById(updatedStudent.getId());
        if (existing.isPresent()) {
            Student s = existing.get();
            s.setName(updatedStudent.getName());
            s.setMath(updatedStudent.getMath());
            s.setScience(updatedStudent.getScience());
            s.setEnglish(updatedStudent.getEnglish());
            updateRanks();
        } else {
            throw new Exception("Student not found.");
        }
    }

    public void deleteStudent(String id) throws Exception {
        boolean removed = students.removeIf(s -> s.getId().equals(id));
        if (!removed) {
            throw new Exception("Student not found.");
        }
        updateRanks();
    }

    public Optional<Student> findStudentById(String id) {
        return students.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst();
    }

    public List<Student> searchStudents(String query) {
        String lowerQuery = query.toLowerCase();
        List<Student> results = new ArrayList<>();
        for (Student s : students) {
            if (s.getId().toLowerCase().contains(lowerQuery) || s.getName().toLowerCase().contains(lowerQuery)) {
                results.add(s);
            }
        }
        return results;
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public void updateRanks() {
        if (students.isEmpty()) return;
        
        List<Student> sorted = new ArrayList<>(students);
        sorted.sort(Comparator.comparingDouble(Student::getPercentage).reversed());
        
        for (int i = 0; i < sorted.size(); i++) {
            sorted.get(i).setRank(i + 1);
        }
    }
}
