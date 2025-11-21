package com.demo.smartmeeting.controller;

import com.demo.smartmeeting.model.Student;
import com.demo.smartmeeting.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

@RestController
public class StudentController {
    @Autowired
    private StudentService studentService;

    @CrossOrigin(origins = "https://hxds-ysysd.yousucloud.com")
    @GetMapping("/all")
    public ArrayList<Student> getAllStudent(){
        return studentService.findAll();
    }
}
