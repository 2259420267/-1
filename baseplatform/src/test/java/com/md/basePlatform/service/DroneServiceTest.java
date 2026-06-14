package com.md.basePlatform.service;

import com.md.basePlatform.domain.Drone;
import com.md.basePlatform.repository.DroneMapper;
import com.md.basePlatform.service.impl.DroneServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DroneServiceTest {

    @Mock
    private DroneMapper droneMapper;

    @InjectMocks
    private DroneServiceImpl droneService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindAll() {
        Drone drone1 = new Drone();
        drone1.setId(1L);
        drone1.setName("Test Drone 1");
        Drone drone2 = new Drone();
        drone2.setId(2L);
        drone2.setName("Test Drone 2");

        when(droneMapper.findAll()).thenReturn(Arrays.asList(drone1, drone2));

        List<Drone> result = droneService.findAll();
        assertEquals(2, result.size());
        verify(droneMapper, times(1)).findAll();
    }

    @Test
    void testFindById() {
        Drone drone = new Drone();
        drone.setId(1L);
        drone.setName("Test Drone");

        when(droneMapper.findById(1L)).thenReturn(drone);

        Drone result = droneService.findById(1L);
        assertNotNull(result);
        assertEquals("Test Drone", result.getName());
    }

    @Test
    void testSave() {
        Drone drone = new Drone();
        drone.setName("New Drone");

        when(droneMapper.insert(any(Drone.class))).thenReturn(1);

        boolean result = droneService.save(drone);
        assertTrue(result);
        verify(droneMapper, times(1)).insert(any(Drone.class));
    }

    @Test
    void testUpdate() {
        Drone drone = new Drone();
        drone.setId(1L);
        drone.setName("Updated Drone");

        when(droneMapper.update(any(Drone.class))).thenReturn(1);

        boolean result = droneService.update(drone);
        assertTrue(result);
    }

    @Test
    void testDeleteById() {
        when(droneMapper.deleteById(1L)).thenReturn(1);

        boolean result = droneService.deleteById(1L);
        assertTrue(result);
    }

    @Test
    void testGenerateDroneAttributes() {
        Drone drone = droneService.generateDroneAttributes();
        assertNotNull(drone);
        assertNotNull(drone.getDroneCode());
        assertNotNull(drone.getName());
        assertNotNull(drone.getModel());
        assertNotNull(drone.getManufacturer());
        assertTrue(drone.getDroneCode().startsWith("DRN-"));
    }

    @Test
    void testSearch() {
        String keyword = "Mavic";
        String status = "AVAILABLE";
        Drone drone = new Drone();
        drone.setName("Mavic Pro");
        drone.setStatus("AVAILABLE");

        when(droneMapper.search(keyword, status)).thenReturn(Arrays.asList(drone));

        List<Drone> result = droneService.search(keyword, status);
        assertFalse(result.isEmpty());
        assertEquals("Mavic Pro", result.get(0).getName());
    }
}
