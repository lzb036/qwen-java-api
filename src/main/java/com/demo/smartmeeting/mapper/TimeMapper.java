package com.demo.smartmeeting.mapper;

import com.demo.smartmeeting.pojo.SensorData;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.sql.Timestamp;
import java.util.ArrayList;

@Mapper
public interface TimeMapper {
    //查找时间序列，按时间升序
    @Select("select timestamp, temperature, humidity from my_iot_data_virtual where device_id=#{deviceId} ORDER BY timestamp")
    ArrayList<SensorData> getAllSensorData(@Param("deviceId") Integer deviceId);

    //插入时间序列数据，存储起来
    @Insert("insert into my_iot_data_virtual(device_id,timestamp,temperature, humidity) values (#{deviceId},#{timestamp},${temperature},#{humidity})")
    void insertSensorData(@Param("deviceId") Integer deviceId, @Param("timestamp") Timestamp timestamp, @Param("temperature") Double temperature, @Param("humidity") Double humidity);
}





