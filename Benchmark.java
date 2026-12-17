// Timing test for section 9: not part of the app. Run it to measure search, lookup and sorting.
public class Benchmark {
    static long timeNs(Runnable r, int reps) {
        for (int i = 0; i < reps; i++) r.run();            // warm-up
        long start = System.nanoTime();
        for (int i = 0; i < reps; i++) r.run();
        return (System.nanoTime() - start) / reps;
    }
    public static void main(String[] a) {
        int[] sizes = {1_000, 10_000, 100_000};
        System.out.println("n,search_ms,findById_us,sortByName_ms");
        for (int n : sizes) {
            UniversityService s = new UniversityService();
            java.util.Random rnd = new java.util.Random(42);
            for (int i = 0; i < n; i++) s.addStudent("S" + i, "Student" + rnd.nextInt(1_000_000) + " Name");
            int reps = n >= 100_000 ? 30 : 200;
            long search = timeNs(() -> s.searchStudentsByName("zzz"), reps);
            long find = timeNs(() -> s.findStudentById("S" + (n / 2)), 20000);
            long sort = timeNs(() -> s.getStudentsSortedByName(), reps);
            System.out.printf("%d,%.3f,%.3f,%.3f%n", n, search / 1e6, find / 1e3, sort / 1e6);
        }
    }
}
