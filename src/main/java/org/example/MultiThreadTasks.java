package org.example;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class MultiThreadTasks {

    public static void runTasks() throws Exception {

        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("Кількість ядер: " + cores);

        ExecutorService executor = Executors.newFixedThreadPool(cores);

        long start = System.currentTimeMillis();

        int totalRecords = 1_000_000;
        int batchSize = totalRecords / cores;

        List<Future<Void>> futures = new ArrayList<>();

        for (int i = 0; i < cores; i++) {
            int offset = i * batchSize;
            int limit = batchSize;

            futures.add(executor.submit(() -> {
                try (Connection conn = DatabaseConnection.getConnection();
                      Statement stmt = conn.createStatement()) {

                    ResultSet rs = stmt.executeQuery("SELECT * FROM workers LIMIT " + limit + " OFFSET " + offset);

                    double salarySum = 0;
                    double salaryMax = Double.MIN_VALUE;
                    double salaryMin = Double.MAX_VALUE;
                    int experienceCount = 0;
                    int maleCount = 0;
                    int femaleCount = 0;
                    int totalWorkedHours = 0;
                    int ageSum = 0;
                    int records = 0;

                    LocalDate startDate = LocalDate.now().minusYears(5);
                    LocalDate endDate = LocalDate.now();

                    while (rs.next()) {
                        double salary = rs.getDouble("salary");
                        salarySum += salary;
                        salaryMax = Math.max(salaryMax, salary);
                        salaryMin = Math.min(salaryMin, salary);

                        if (rs.getInt("experience") > 4) experienceCount++;

                        String gender = rs.getString("gender");
                        if ("Male".equalsIgnoreCase(gender)) maleCount++;
                        else femaleCount++;

                        Date employmentDate = rs.getDate("employment_date");
                        if (!employmentDate.toLocalDate().isBefore(startDate) && !employmentDate.toLocalDate().isAfter(endDate)) {
                            totalWorkedHours += rs.getInt("worked_hours");
                            ageSum += LocalDate.now().getYear() - rs.getDate("birth_date").toLocalDate().getYear();
                        }

                        records++;
                    }

                    System.out.println("Thread finished. Avg salary: " + (salarySum / records));
                    System.out.println("Max salary: " + salaryMax + ", Min salary: " + salaryMin);
                    System.out.println("Experience>4: " + experienceCount);
                    System.out.println("Males: " + maleCount + ", Females: " + femaleCount);
                    System.out.println("Worked hours: " + totalWorkedHours + ", Avg age: " + (records > 0 ? (ageSum / records) : 0));

                } catch (SQLException e) {
                    e.printStackTrace();
                }
                return null;
            }));
        }

        for (Future<Void> f : futures) f.get();

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.HOURS);

        long end = System.currentTimeMillis();
        System.out.println("⏱ Total Time: " + (end - start) + " ms");
    }
}
