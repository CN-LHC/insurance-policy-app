package com.insurance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.insurance.common.PageResult;
import com.insurance.entity.InsurancePolicy;
import com.insurance.mapper.InsurancePolicyMapper;
import org.springframework.stereotype.Service;

@Service
public class InsurancePolicyService extends ServiceImpl<InsurancePolicyMapper, InsurancePolicy> {

    public PageResult<InsurancePolicy> searchPolicies(Long carTypeId, Long companyId, 
                                                       Long coverageAreaId, String keyword,
                                                       Integer pageNum, Integer pageSize) {
        Page<InsurancePolicy> page = new Page<>(pageNum, pageSize);
        IPage<InsurancePolicy> result = baseMapper.selectPolicyPage(page, carTypeId, companyId, coverageAreaId, keyword);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public InsurancePolicy getPolicyDetail(Long id) {
        return baseMapper.selectPolicyById(id);
    }
}
