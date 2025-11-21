package com.demo.smartmeeting.service;

import com.demo.smartmeeting.mapper.StudentMapper;
import com.demo.smartmeeting.model.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class StudentService {
    @Autowired
    private StudentMapper studentMapper;

    public ArrayList<Student> findAll(){
        return studentMapper.findAll();
    }
}
