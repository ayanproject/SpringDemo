package com.example.demo.service;

import com.example.demo.entity.student;
import com.example.demo.entity.studentDTO;
import com.example.demo.repo.studentRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class studentService {
    @Autowired
    studentRepo studentRepo;
    @Autowired

    PasswordEncoder passwordEncoder;

    public String save(student student) {
       String email= student.getEmail();
        Optional<student> element = studentRepo.findByEmail(student.getEmail());

        if(element.isPresent()){
           throw new RuntimeException("Student with"+student.getEmail()+"Already exist ");

        }
      //  PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
       student student1=new student();
        student1.setEmail(student.getEmail());
        student1.setName(student.getName());
        student1.setStdRoll(student.getStdRoll());
        student1.setStdSection(student.getStdSection());
        student1.setPassword(passwordEncoder.encode(student.getPassword()));

        studentRepo.save(student1);
        return "Registration Successful";

    }
}
