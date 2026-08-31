package com.example.demo.repo;

import com.example.demo.entity.student;
import com.example.demo.entity.studentDTO;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface studentRepo extends JpaRepository<student, Long> {

    Optional<student> findByEmail(String email);

    void deleteByEmail(String email);
}
