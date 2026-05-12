import java.util.Objects;

public class Student {
    private String id;
    private String name;
    private double math;
    private double science;
    private double english;
    private double total;
    private double percentage;
    private String grade;
    private int rank;

    public Student(String id, String name, double math, double science, double english) {
        this.id = id;
        this.name = name;
        this.math = math;
        this.science = science;
        this.english = english;
        calculateResult();
    }

    private void calculateResult() {
        this.total = math + science + english;
        this.percentage = (total / 300.0) * 100;
        this.grade = computeGrade(percentage);
    }

    private String computeGrade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getMath() { return math; }
    public void setMath(double math) { this.math = math; calculateResult(); }

    public double getScience() { return science; }
    public void setScience(double science) { this.science = science; calculateResult(); }

    public double getEnglish() { return english; }
    public void setEnglish(double english) { this.english = english; calculateResult(); }

    public double getTotal() { return total; }
    public double getPercentage() { return percentage; }
    public String getGrade() { return grade; }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return Objects.equals(id, student.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
