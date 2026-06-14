package com.md.basePlatform.service.impl;

import com.md.basePlatform.domain.Drone;
import com.md.basePlatform.repository.DroneMapper;
import com.md.basePlatform.service.DroneService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
public class DroneServiceImpl implements DroneService {

    private static final Logger logger = LoggerFactory.getLogger(DroneServiceImpl.class);

    @Autowired
    private DroneMapper droneMapper;

    private static final String[] MANUFACTURERS = {"DJI", "Parrot", "Autel Robotics", "Yuneec", "PowerVision"};
    private static final String[] MODELS = {"Mavic 3", "Air 2S", "Mini 3 Pro", "Inspire 2", "Phantom 4", "Anafi", "EVO II"};
    private static final String[] STATUSES = {"AVAILABLE", "IN_FLIGHT", "MAINTENANCE", "CHARGING", "RETIRED"};
    private static final String[] CAMERA_RESOLUTIONS = {"12MP", "20MP", "48MP", "50MP", "1-inch CMOS"};
    private static final String[] CONTROLLER_TYPES = {"RC-N1", "RC Pro", "Smart Controller", "FPV Remote"};

    @Override
    public List<Drone> findAll() {
        return droneMapper.findAll();
    }

    @Override
    public Drone findById(Long id) {
        return droneMapper.findById(id);
    }

    @Override
    public Drone findByDroneCode(String droneCode) {
        return droneMapper.findByDroneCode(droneCode);
    }

    @Override
    public List<Drone> search(String keyword, String status) {
        return droneMapper.search(keyword, status);
    }

    @Override
    public boolean save(Drone drone) {
        try {
            int result = droneMapper.insert(drone);
            logger.info("保存无人机信息: {}, 结果: {}", drone.getName(), result > 0);
            return result > 0;
        } catch (Exception e) {
            logger.error("保存无人机信息失败", e);
            return false;
        }
    }

    @Override
    public boolean update(Drone drone) {
        try {
            int result = droneMapper.update(drone);
            logger.info("更新无人机信息: {}, 结果: {}", drone.getName(), result > 0);
            return result > 0;
        } catch (Exception e) {
            logger.error("更新无人机信息失败", e);
            return false;
        }
    }

    @Override
    public boolean deleteById(Long id) {
        try {
            int result = droneMapper.deleteById(id);
            logger.info("删除无人机ID: {}, 结果: {}", id, result > 0);
            return result > 0;
        } catch (Exception e) {
            logger.error("删除无人机信息失败", e);
            return false;
        }
    }

    @Override
    public Drone generateDroneAttributes() {
        Random random = new Random();
        Drone drone = new Drone();

        drone.setDroneCode("DRN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        drone.setName("无人机-" + (char) (65 + random.nextInt(26)) + String.format("%03d", random.nextInt(1000)));
        drone.setModel(MODELS[random.nextInt(MODELS.length)]);
        drone.setManufacturer(MANUFACTURERS[random.nextInt(MANUFACTURERS.length)]);
        drone.setPurchaseDate(LocalDate.now().minusDays(random.nextInt(365)));
        drone.setWeightKg(BigDecimal.valueOf(0.2 + random.nextDouble() * 5.0).setScale(2, RoundingMode.HALF_UP));
        drone.setMaxFlightTimeMinutes(15 + random.nextInt(30));
        drone.setMaxAltitudeMeters(500 + random.nextInt(5500));
        drone.setMaxSpeedKmh(BigDecimal.valueOf(30 + random.nextDouble() * 40).setScale(2, RoundingMode.HALF_UP));
        drone.setStatus(STATUSES[random.nextInt(STATUSES.length - 1)]);
        drone.setBatteryCapacityWh(100 + random.nextInt(400));
        drone.setPayloadCapacityKg(BigDecimal.valueOf(random.nextDouble() * 5.0).setScale(2, RoundingMode.HALF_UP));
        drone.setGpsEnabled(random.nextBoolean());
        drone.setCameraResolution(CAMERA_RESOLUTIONS[random.nextInt(CAMERA_RESOLUTIONS.length)]);
        drone.setControllerType(CONTROLLER_TYPES[random.nextInt(CONTROLLER_TYPES.length)]);
        drone.setLastMaintenanceDate(LocalDate.now().minusDays(random.nextInt(90)));
        drone.setRemarks("AI自动生成的无人机属性");

        logger.info("AI生成无人机属性: {}", drone.getDroneCode());
        return drone;
    }

    @Override
    public int count() {
        return droneMapper.count();
    }
}
