package com.example.demo.controller;

import com.example.demo.entity.student;
import com.example.demo.repo.studentRepo;
import com.example.demo.service.studentService;
import org.antlr.v4.runtime.atn.ActionTransition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class studentController {
    @Autowired
    studentService studentService;
    @Autowired
    studentRepo studentRepo;
    @Autowired
    PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    private ResponseEntity<?> registerStudent(@RequestBody student student){
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.save(student));
    }
    @PostMapping("/login")
    public ResponseEntity<?> loginStudent(@RequestBody student student) {

        Optional<student> res =
                studentRepo.findByEmail(student.getEmail());

        if (res.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please register yourself first!");
        }

        if (passwordEncoder.matches(
                student.getPassword(),
                res.get().getPassword())) {

            return ResponseEntity.ok("Login Successful");
        }

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Invalid email or password ");
    }

    @GetMapping("/getAll")
    private ResponseEntity<?> getAllStudent(){
      return ResponseEntity.ok(studentRepo.findAll());
    }
    @GetMapping("{idCard}")
    private ResponseEntity<?> getStudentById(@PathVariable("idCard") Long id){
        Optional<student> byId = studentRepo.findById(id);
        if(byId.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(byId);
    }
    @DeleteMapping("/{email}")
    private ResponseEntity<?> deleteByEmail(@PathVariable String email ){
        Optional<student> byEmail = studentRepo.findByEmail(email);
        if(byEmail.isEmpty()){
            System.out.println("Email Not Found ");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        //studentRepo.deleteByEmail(email);
        studentRepo.delete(byEmail.get());
        return ResponseEntity.ok("User Deleted Successfully ");
    }
    @GetMapping("/student")
    public String getStudent(@RequestParam("id") Long id) {
        Optional<student> byId = studentRepo.findById(id);
        if(byId.isEmpty()){

        }
        return "";
    }




}
