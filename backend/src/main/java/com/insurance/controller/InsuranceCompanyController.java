package com.insurance.controller;

import com.insurance.common.Result;
import com.insurance.entity.InsuranceCompany;
import com.insurance.service.InsuranceCompanyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/insurance-companies")
public class InsuranceCompanyController {

    @Autowired
    private InsuranceCompanyService insuranceCompanyService;

    @GetMapping
    public Result<List<InsuranceCompany>> list(@RequestParam(required = false) String keyword) {
        List<InsuranceCompany> list = keyword != null && !keyword.isEmpty()
            ? insuranceCompanyService.searchCompanies(keyword)
            : insuranceCompanyService.getAllCompanies();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<InsuranceCompany> getById(@PathVariable Long id) {
        InsuranceCompany company = insuranceCompanyService.getById(id);
        if (company == null) {
            return Result.error("承保公司不存在");
        }
        return Result.success(company);
    }

    @PostMapping
    public Result<InsuranceCompany> create(@Valid @RequestBody InsuranceCompany company) {
        if (insuranceCompanyService.checkNameExists(company.getName(), null)) {
            return Result.error("公司名称已存在");
        }
        company.setStatus(1);
        boolean success = insuranceCompanyService.save(company);
        return success ? Result.success(company) : Result.error("创建失败");
    }

    @PutMapping("/{id}")
    public Result<InsuranceCompany> update(@PathVariable Long id, @Valid @RequestBody InsuranceCompany company) {
        InsuranceCompany existing = insuranceCompanyService.getById(id);
        if (existing == null) {
            return Result.error("承保公司不存在");
        }
        if (insuranceCompanyService.checkNameExists(company.getName(), id)) {
            return Result.error("公司名称已存在");
        }
        company.setId(id);
        boolean success = insuranceCompanyService.updateById(company);
        return success ? Result.success(company) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        InsuranceCompany existing = insuranceCompanyService.getById(id);
        if (existing == null) {
            return Result.error("承保公司不存在");
        }
        boolean success = insuranceCompanyService.removeById(id);
        return success ? Result.success() : Result.error("删除失败");
    }
}
