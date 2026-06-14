package com.md.basePlatform.repository;

import com.md.basePlatform.domain.Drone;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DroneMapper {

    List<Drone> findAll();

    Drone findById(@Param("id") Long id);

    Drone findByDroneCode(@Param("droneCode") String droneCode);

    List<Drone> search(@Param("keyword") String keyword, @Param("status") String status);

    int insert(Drone drone);

    int update(Drone drone);

    int deleteById(@Param("id") Long id);

    int count();
}
