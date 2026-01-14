package com.insurance.controller;

import com.insurance.common.PageResult;
import com.insurance.common.Result;
import com.insurance.entity.InsurancePolicy;
import com.insurance.service.InsurancePolicyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/policies")
public class InsurancePolicyController {

    @Autowired
    private InsurancePolicyService insurancePolicyService;

    @GetMapping
    public Result<PageResult<InsurancePolicy>> list(
            @RequestParam(required = false) Long carTypeId,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) Long coverageAreaId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<InsurancePolicy> result = insurancePolicyService.searchPolicies(
                carTypeId, companyId, coverageAreaId, keyword, pageNum, pageSize);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<InsurancePolicy> getById(@PathVariable Long id) {
        InsurancePolicy policy = insurancePolicyService.getPolicyDetail(id);
        if (policy == null) {
            return Result.error("政策不存在");
        }
        return Result.success(policy);
    }

    @PostMapping
    public Result<InsurancePolicy> create(@Valid @RequestBody InsurancePolicy policy) {
        policy.setStatus(1);
        boolean success = insurancePolicyService.save(policy);
        return success ? Result.success(policy) : Result.error("创建失败");
    }

    @PutMapping("/{id}")
    public Result<InsurancePolicy> update(@PathVariable Long id, @Valid @RequestBody InsurancePolicy policy) {
        InsurancePolicy existing = insurancePolicyService.getById(id);
        if (existing == null) {
            return Result.error("政策不存在");
        }
        policy.setId(id);
        boolean success = insurancePolicyService.updateById(policy);
        return success ? Result.success(policy) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        InsurancePolicy existing = insurancePolicyService.getById(id);
        if (existing == null) {
            return Result.error("政策不存在");
        }
        boolean success = insurancePolicyService.removeById(id);
        return success ? Result.success() : Result.error("删除失败");
    }
}
