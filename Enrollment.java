public class Enrollment {
    private final Student student;
    private final Subject subject;
    private Integer grade; // null means not graded yet

    public Enrollment(Student student, Subject subject) {
        if (student == null || subject == null) {
            throw new IllegalArgumentException("Student and subject are required");
        }
        this.student = student;
        this.subject = subject;
    }

    public Student getStudent() { return student; }
    public Subject getSubject() { return subject; }
    public Integer getGrade() { return grade; }

    public void setGrade(int grade) {
        // Albanian university scale: 4 (fail) to 10
        if (grade < 4 || grade > 10) {
            throw new IllegalArgumentException("Grade must be between 4 and 10");
        }
        this.grade = grade;
    }

    @Override
    public String toString() {
        return student.getName() + " | " + subject.getTitle() + " | "
                + (grade == null ? "not graded" : grade);
    }
}
