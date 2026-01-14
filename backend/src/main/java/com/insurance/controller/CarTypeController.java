package com.insurance.controller;

import com.insurance.common.Result;
import com.insurance.entity.CarType;
import com.insurance.service.CarTypeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/car-types")
public class CarTypeController {

    @Autowired
    private CarTypeService carTypeService;

    @GetMapping
    public Result<List<CarType>> list(@RequestParam(required = false) String keyword) {
        List<CarType> list = keyword != null && !keyword.isEmpty() 
            ? carTypeService.searchCarTypes(keyword)
            : carTypeService.getAllCarTypes();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<CarType> getById(@PathVariable Long id) {
        CarType carType = carTypeService.getById(id);
        if (carType == null) {
            return Result.error("车型不存在");
        }
        return Result.success(carType);
    }

    @PostMapping
    public Result<CarType> create(@Valid @RequestBody CarType carType) {
        if (carTypeService.checkNameExists(carType.getName(), null)) {
            return Result.error("车型名称已存在");
        }
        carType.setStatus(1);
        boolean success = carTypeService.save(carType);
        return success ? Result.success(carType) : Result.error("创建失败");
    }

    @PutMapping("/{id}")
    public Result<CarType> update(@PathVariable Long id, @Valid @RequestBody CarType carType) {
        CarType existing = carTypeService.getById(id);
        if (existing == null) {
            return Result.error("车型不存在");
        }
        if (carTypeService.checkNameExists(carType.getName(), id)) {
            return Result.error("车型名称已存在");
        }
        carType.setId(id);
        boolean success = carTypeService.updateById(carType);
        return success ? Result.success(carType) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        CarType existing = carTypeService.getById(id);
        if (existing == null) {
            return Result.error("车型不存在");
        }
        boolean success = carTypeService.removeById(id);
        return success ? Result.success() : Result.error("删除失败");
    }
}
