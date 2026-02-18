package org.example;
import java.sql.Date;

public class Worker {
    public int id;
    public String firstName;
    public String lastName;
    public String gender;
    public Date birthDate;
    public String education;
    public double salary;
    public int experience;
    public int workedHours;
    public Date employmentDate;

    public Worker(int id, String firstName, String lastName, String gender, Date birthDate,
          String education, double salary, int experience, int workedHours, Date employmentDate) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.birthDate = birthDate;
        this.education = education;
        this.salary = salary;
        this.experience = experience;
        this.workedHours = workedHours;
        this.employmentDate = employmentDate;
    }
}

