public class Subject {
    private final String code;
    private String title;
    private int credits;

    public Subject(String code, String title, int credits) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Code cannot be empty");
        }
        this.code = code;
        update(title, credits);
    }

    // Checks both values first, so a subject is never half updated
    public void update(String title, int credits) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        if (credits <= 0) {
            throw new IllegalArgumentException("Credits must be positive");
        }
        this.title = title;
        this.credits = credits;
    }

    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getCredits() { return credits; }

    @Override
    public String toString() {
        return code + " - " + title + " (" + credits + " credits)";
    }
}
