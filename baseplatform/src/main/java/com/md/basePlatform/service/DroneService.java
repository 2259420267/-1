package com.md.basePlatform.service;

import com.md.basePlatform.domain.Drone;

import java.util.List;

public interface DroneService {

    List<Drone> findAll();

    Drone findById(Long id);

    Drone findByDroneCode(String droneCode);

    List<Drone> search(String keyword, String status);

    boolean save(Drone drone);

    boolean update(Drone drone);

    boolean deleteById(Long id);

    Drone generateDroneAttributes();

    int count();
}
