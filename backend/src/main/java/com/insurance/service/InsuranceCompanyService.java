package com.insurance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.insurance.entity.InsuranceCompany;
import com.insurance.mapper.InsuranceCompanyMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class InsuranceCompanyService extends ServiceImpl<InsuranceCompanyMapper, InsuranceCompany> {

    public List<InsuranceCompany> getAllCompanies() {
        LambdaQueryWrapper<InsuranceCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InsuranceCompany::getStatus, 1)
               .orderByAsc(InsuranceCompany::getId);
        return list(wrapper);
    }

    public List<InsuranceCompany> searchCompanies(String keyword) {
        LambdaQueryWrapper<InsuranceCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InsuranceCompany::getStatus, 1);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(InsuranceCompany::getName, keyword)
                             .or()
                             .like(InsuranceCompany::getCode, keyword));
        }
        wrapper.orderByAsc(InsuranceCompany::getId);
        return list(wrapper);
    }

    public boolean checkNameExists(String name, Long excludeId) {
        LambdaQueryWrapper<InsuranceCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InsuranceCompany::getName, name);
        if (excludeId != null) {
            wrapper.ne(InsuranceCompany::getId, excludeId);
        }
        return count(wrapper) > 0;
    }
}
