package com.md.basePlatform.controller;

import com.md.basePlatform.domain.Drone;
import com.md.basePlatform.service.DroneService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DroneController.class)
class DroneControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DroneService droneService;

    private Drone testDrone;

    @BeforeEach
    void setUp() {
        testDrone = new Drone();
        testDrone.setId(1L);
        testDrone.setDroneCode("DRN-TEST001");
        testDrone.setName("Test Drone");
        testDrone.setModel("Mavic 3");
    }

    @Test
    void testListPage() throws Exception {
        when(droneService.search(null, null)).thenReturn(Arrays.asList(testDrone));
        when(droneService.count()).thenReturn(1);

        mockMvc.perform(get("/drone"))
                .andExpect(status().isOk())
                .andExpect(view().name("drone/list"))
                .andExpect(model().attributeExists("drones"));
    }

    @Test
    void testAddPage() throws Exception {
        mockMvc.perform(get("/drone/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("drone/form"));
    }

    @Test
    void testEditPage() throws Exception {
        when(droneService.findById(1L)).thenReturn(testDrone);

        mockMvc.perform(get("/drone/edit/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("drone/form"));
    }

    @Test
    void testGenerate() throws Exception {
        when(droneService.generateDroneAttributes()).thenReturn(testDrone);

        mockMvc.perform(get("/drone/generate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.droneCode").value("DRN-TEST001"));
    }

    @Test
    void testApiList() throws Exception {
        when(droneService.search(null, null)).thenReturn(Arrays.asList(testDrone));

        mockMvc.perform(get("/drone/api/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testSave() throws Exception {
        when(droneService.save(any(Drone.class))).thenReturn(true);

        String droneJson = "{\"droneCode\":\"DRN-TEST001\",\"name\":\"Test Drone\",\"model\":\"Mavic 3\"}";

        mockMvc.perform(post("/drone/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(droneJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testSaveValidationError() throws Exception {
        String invalidJson = "{\"droneCode\":\"\",\"name\":\"\",\"model\":\"\"}";

        mockMvc.perform(post("/drone/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }
}
