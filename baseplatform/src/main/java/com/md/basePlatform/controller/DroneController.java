package com.md.basePlatform.controller;

import com.md.basePlatform.common.Result;
import com.md.basePlatform.domain.Drone;
import com.md.basePlatform.service.DroneService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Controller
public class DroneController {

    private static final Logger logger = LoggerFactory.getLogger(DroneController.class);

    @Autowired
    private DroneService droneService;

    @GetMapping({"/", "/drones/", "/drones/list"})
    public String list(Model model,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String status) {
        List<Drone> drones = droneService.search(keyword, status);
        model.addAttribute("drones", drones);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("count", droneService.count());
        return "drone/list";
    }

    @GetMapping("/drones/add")
    public String addPage(Model model) {
        model.addAttribute("drone", new Drone());
        return "drone/form";
    }

    @GetMapping("/drones/edit/{id}")
    public String editPage(@PathVariable Long id, Model model) {
        Drone drone = droneService.findById(id);
        model.addAttribute("drone", drone);
        return "drone/form";
    }

    @GetMapping("/drones/view/{id}")
    public String viewPage(@PathVariable Long id, Model model) {
        Drone drone = droneService.findById(id);
        model.addAttribute("drone", drone);
        return "drone/view";
    }

    @PostMapping("/drones/save")
    @ResponseBody
    public Result<?> save(@Valid @RequestBody Drone drone, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            String errorMsg = bindingResult.getFieldError() != null ?
                    bindingResult.getFieldError().getDefaultMessage() : "参数验证失败";
            return Result.error(400, errorMsg);
        }

        Drone existing = droneService.findByDroneCode(drone.getDroneCode());
        if (existing != null && (drone.getId() == null || !existing.getId().equals(drone.getId()))) {
            return Result.error(400, "无人机编号已存在");
        }

        boolean success;
        if (drone.getId() == null) {
            success = droneService.save(drone);
        } else {
            success = droneService.update(drone);
        }

        return success ? Result.success(drone) : Result.error("保存失败");
    }

    @DeleteMapping("/drones/{id}")
    @ResponseBody
    public Result<?> delete(@PathVariable Long id) {
        Drone drone = droneService.findById(id);
        if (drone == null) {
            return Result.error(404, "无人机不存在");
        }
        
        if ("IN_FLIGHT".equals(drone.getStatus())) {
            return Result.error(400, "无法删除正在飞行中的无人机");
        }
        
        boolean success = droneService.deleteById(id);
        if (success) {
            logger.info("成功删除无人机，ID: {}, 编号: {}", id, drone.getDroneCode());
            return Result.success();
        } else {
            return Result.error(500, "删除失败，请重试");
        }
    }

    @GetMapping("/drones/generate")
    @ResponseBody
    public Result<Drone> generate() {
        Drone drone = droneService.generateDroneAttributes();
        return Result.success(drone);
    }

    @GetMapping("/api/list")
    @ResponseBody
    public Result<List<Drone>> apiList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        List<Drone> drones = droneService.search(keyword, status);
        return Result.success(drones);
    }

    @GetMapping("/api/{id}")
    @ResponseBody
    public Result<Drone> apiGetById(@PathVariable Long id) {
        Drone drone = droneService.findById(id);
        return drone != null ? Result.success(drone) : Result.error(404, "无人机不存在");
    }
}
