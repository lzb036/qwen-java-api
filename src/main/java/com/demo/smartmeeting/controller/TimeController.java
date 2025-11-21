package com.demo.smartmeeting.controller;


import com.demo.smartmeeting.mapper.TimeMapper;
import com.demo.smartmeeting.pojo.SensorData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/time")
public class TimeController {

    @Autowired
    private TimeMapper timeMapper;

    //根据设备id查找和该设备的所有时间序列数据
    @GetMapping("/find/{deviceId}")
    ArrayList<SensorData> findAll(@PathVariable("deviceId") Integer deviceId){
        return timeMapper.getAllSensorData(deviceId);
    }

    //根据设备id插入时间序列数据并存储起来
    @PostMapping("/insert/{deviceId}")
    String insertData(@PathVariable("deviceId") Integer deviceId, @RequestBody SensorData sensorData){
        try {
            timeMapper.insertSensorData(deviceId,sensorData.getTimestamp(),sensorData.getTemperature(),sensorData.getHumidity());
            return "成功";
        }catch (Exception e){
            return "插入出错："+e.getMessage();
        }
    }



}
