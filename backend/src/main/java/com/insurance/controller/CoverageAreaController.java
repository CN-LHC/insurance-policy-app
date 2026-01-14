package com.insurance.controller;

import com.insurance.common.Result;
import com.insurance.entity.CoverageArea;
import com.insurance.service.CoverageAreaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/coverage-areas")
public class CoverageAreaController {

    @Autowired
    private CoverageAreaService coverageAreaService;

    @GetMapping
    public Result<List<CoverageArea>> list(@RequestParam(required = false) String keyword) {
        List<CoverageArea> list = keyword != null && !keyword.isEmpty()
            ? coverageAreaService.searchAreas(keyword)
            : coverageAreaService.getAllAreas();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<CoverageArea> getById(@PathVariable Long id) {
        CoverageArea area = coverageAreaService.getById(id);
        if (area == null) {
            return Result.error("承保区域不存在");
        }
        return Result.success(area);
    }

    @PostMapping
    public Result<CoverageArea> create(@Valid @RequestBody CoverageArea area) {
        if (coverageAreaService.checkNameExists(area.getName(), null)) {
            return Result.error("区域名称已存在");
        }
        area.setStatus(1);
        boolean success = coverageAreaService.save(area);
        return success ? Result.success(area) : Result.error("创建失败");
    }

    @PutMapping("/{id}")
    public Result<CoverageArea> update(@PathVariable Long id, @Valid @RequestBody CoverageArea area) {
        CoverageArea existing = coverageAreaService.getById(id);
        if (existing == null) {
            return Result.error("承保区域不存在");
        }
        if (coverageAreaService.checkNameExists(area.getName(), id)) {
            return Result.error("区域名称已存在");
        }
        area.setId(id);
        boolean success = coverageAreaService.updateById(area);
        return success ? Result.success(area) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        CoverageArea existing = coverageAreaService.getById(id);
        if (existing == null) {
            return Result.error("承保区域不存在");
        }
        boolean success = coverageAreaService.removeById(id);
        return success ? Result.success() : Result.error("删除失败");
    }
}
