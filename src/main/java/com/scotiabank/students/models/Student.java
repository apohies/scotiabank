package com.scotiabank.students.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;

public class Student implements Persistable<Long> {

    @Id
    private Long id;
    private String firstName;
    private String lastName;
    private String status;
    private Integer age;

    @Transient
    private boolean isNew = true;

    public void setNew(boolean isNew) {
        this.isNew = isNew;
    }

    public Student() {}

    public Student(Long id, String firstName, String lastName, String status, Integer age) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.status = status;
        this.age = age;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getStatus() { return status; }
    public Integer getAge() { return age; }

    public void setId(Long id) { this.id = id; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setStatus(String status) { this.status = status; }
    public void setAge(Integer age) { this.age = age; }
}