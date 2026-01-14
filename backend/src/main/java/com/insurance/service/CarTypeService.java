package com.insurance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.insurance.entity.CarType;
import com.insurance.mapper.CarTypeMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CarTypeService extends ServiceImpl<CarTypeMapper, CarType> {

    public List<CarType> getAllCarTypes() {
        LambdaQueryWrapper<CarType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CarType::getStatus, 1)
               .orderByAsc(CarType::getId);
        return list(wrapper);
    }

    public List<CarType> searchCarTypes(String keyword) {
        LambdaQueryWrapper<CarType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CarType::getStatus, 1);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(CarType::getName, keyword)
                             .or()
                             .like(CarType::getCode, keyword));
        }
        wrapper.orderByAsc(CarType::getId);
        return list(wrapper);
    }

    public boolean checkNameExists(String name, Long excludeId) {
        LambdaQueryWrapper<CarType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CarType::getName, name);
        if (excludeId != null) {
            wrapper.ne(CarType::getId, excludeId);
        }
        return count(wrapper) > 0;
    }
}
