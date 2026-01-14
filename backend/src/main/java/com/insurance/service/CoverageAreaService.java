package com.insurance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.insurance.entity.CoverageArea;
import com.insurance.mapper.CoverageAreaMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CoverageAreaService extends ServiceImpl<CoverageAreaMapper, CoverageArea> {

    public List<CoverageArea> getAllAreas() {
        LambdaQueryWrapper<CoverageArea> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CoverageArea::getStatus, 1)
               .orderByAsc(CoverageArea::getId);
        return list(wrapper);
    }

    public List<CoverageArea> searchAreas(String keyword) {
        LambdaQueryWrapper<CoverageArea> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CoverageArea::getStatus, 1);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(CoverageArea::getName, keyword)
                             .or()
                             .like(CoverageArea::getCode, keyword));
        }
        wrapper.orderByAsc(CoverageArea::getId);
        return list(wrapper);
    }

    public boolean checkNameExists(String name, Long excludeId) {
        LambdaQueryWrapper<CoverageArea> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CoverageArea::getName, name);
        if (excludeId != null) {
            wrapper.ne(CoverageArea::getId, excludeId);
        }
        return count(wrapper) > 0;
    }
}
