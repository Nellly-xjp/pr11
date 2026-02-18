package org.example;
import com.github.javafaker.Faker;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.Random;

public class DataGenerator {

    public static void generateData() throws Exception {
        Connection connection = DatabaseConnection.getConnection();
        connection.setAutoCommit(false);

        String sql = "INSERT INTO workers(first_name,last_name,gender,birth_date,education,salary,experience,worked_hours,employment_date) VALUES (?,?,?,?,?,?,?,?,?)";
        PreparedStatement ps = connection.prepareStatement(sql);

        Faker faker = new Faker();
        Random random = new Random();

        for (int i = 1; i <= 1_000_000; i++) {

            ps.setString(1, faker.name().firstName());
            ps.setString(2, faker.name().lastName());
            ps.setString(3, random.nextBoolean() ? "Male" : "Female");
            ps.setDate(4, Date.valueOf(LocalDate.now().minusYears(random.nextInt(60))));
            ps.setString(5, faker.options().option("Bachelor", "Master", "PhD", "Secondary"));
            ps.setDouble(6, 5000 + random.nextDouble() * 50000);
            ps.setInt(7, random.nextInt(40));
            ps.setInt(8, random.nextInt(200));
            ps.setDate(9, Date.valueOf(LocalDate.now().minusYears(random.nextInt(20))));

            ps.addBatch();

            if (i % 10000 == 0) {
                ps.executeBatch();
                System.out.println("Inserted: " + i);
            }
        }

        ps.executeBatch();
        connection.commit();
        connection.close();

        System.out.println("1 000 000 записів додано");
    }
}
