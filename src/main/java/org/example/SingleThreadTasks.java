package org.example;
import java.sql.*;
import java.time.LocalDate;

public class SingleThreadTasks {

    public static void runTasks() throws SQLException {

        long start = System.currentTimeMillis();

        try (Connection conn = DatabaseConnection.getConnection();
              Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery("SELECT * FROM workers");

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

            System.out.println("Avg salary: " + (salarySum / records));
            System.out.println("Max salary: " + salaryMax + ", Min salary: " + salaryMin);
            System.out.println("Experience>4: " + experienceCount);
            System.out.println("Males: " + maleCount + ", Females: " + femaleCount);
            System.out.println("Worked hours: " + totalWorkedHours + ", Avg age: " + (records > 0 ? (ageSum / records) : 0));

        }

        long end = System.currentTimeMillis();
        System.out.println("Single-thread time: " + (end - start) + " ms");
    }
}
