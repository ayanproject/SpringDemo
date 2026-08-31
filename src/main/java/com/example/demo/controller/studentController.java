package com.example.demo.controller;

import com.example.demo.entity.student;
import com.example.demo.entity.studentDTO;
import com.example.demo.repo.studentRepo;
import com.example.demo.service.studentService;
import org.antlr.v4.runtime.atn.ActionTransition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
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
    private ResponseEntity<String> registerStudent(@RequestBody student student){
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.save(student));
    }
    Map<String,String>emailDB=new HashMap<>();
    @PostMapping("/otp-verify")
    public ResponseEntity<?> verifyOtp(@RequestBody String email,String otp){

        if(otp.isEmpty()){
            return ResponseEntity.ok("OTP field  can't be empty ");
        }
        if(email.isEmpty()){
            return ResponseEntity.ok("email  field  can't be empty ");
        }
        if(!emailDB.containsKey(email)){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Email not Found");
        }

        if(!otp.equals(emailDB.get(email))){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("OTP not verified ");
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("OTP  verified Successfully ");
    }
    @PostMapping("/login")
    public ResponseEntity<String> loginStudent(@RequestBody student student) {

        Optional<student> res =
                studentRepo.findByEmail(student.getEmail());

        if (res.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please register yourself first!");
        }
        //Map<String,String>emailDB=new HashMap<>();

        if (passwordEncoder.matches(
                student.getPassword(),
                res.get().getPassword())) {
            String mail= student.getEmail();
            String otp=generateOtp(mail);
            emailDB.put(mail,otp);

            SimpleMailMessage message=new SimpleMailMessage();
            JavaMailSender sender=new JavaMailSenderImpl();
            message.setTo(mail);
            message.setFrom("secure Organization");
            message.setSubject("OTP Verification mail ...");
            message.setText( "Hello,\n\n" +
                    "Your One-Time Password (OTP) for student registration is:\n\n" +
                    "        " + otp + "\n\n" +
                    "This OTP is valid for 5 minutes.\n\n" +
                    "Please do not share this OTP with anyone.\n\n" +
                    "If you did not request this OTP, please ignore this email.\n\n" +
                    "Regards,\n" +
                    "Student Management System");
            sender.send(message);


            return ResponseEntity.ok("Login Successful");
        }

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Invalid email or password ");
    }

    private String generateOtp(String mail) {
        SecureRandom random = new SecureRandom();
        int number = random.nextInt(900000) + 100000;
        return String.valueOf(number);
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
