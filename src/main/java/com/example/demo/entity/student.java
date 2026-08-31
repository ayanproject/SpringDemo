package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
public class student {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String name;
    private String stdSection;
    private String stdRoll;
    @Column(unique = true)
    private String email;
    @Column(unique = true)
    private String password;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStdSection() {
        return stdSection;
    }

    public void setStdSection(String stdSection) {
        this.stdSection = stdSection;
    }

    public String getStdRoll() {
        return stdRoll;
    }

    public void setStdRoll(String stdRoll) {
        this.stdRoll = stdRoll;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
