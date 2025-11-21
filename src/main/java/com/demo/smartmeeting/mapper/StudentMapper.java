package com.demo.smartmeeting.mapper;


import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import com.demo.smartmeeting.model.Student;

import java.util.ArrayList;

@Mapper
public interface StudentMapper {
    @Select("select * from student")
    ArrayList<Student> findAll();
}
