package com.scotiabank.students.models;

import com.scotiabank.students.models.enums.Status;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("student")
public class Student {

    @Id
    private Long id;

    @Column("first_name")
    private String firstName;

    @Column("last_name")
    private String lastName;

    @Column("status")
    private Status status;

    @Column("age")
    private Integer age;

    public Student() {}

    public Student(Long id, String firstName, String lastName, Status status, Integer age) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.status = status;
        this.age = age;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public Status getStatus() { return status; }
    public Integer getAge() { return age; }

    public void setId(Long id) { this.id = id; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setStatus(Status status) { this.status = status; }
    public void setAge(Integer age) { this.age = age; }
}