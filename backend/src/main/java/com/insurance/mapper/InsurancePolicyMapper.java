package com.insurance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.insurance.entity.InsurancePolicy;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface InsurancePolicyMapper extends BaseMapper<InsurancePolicy> {

    @Select("<script>" +
            "SELECT p.*, ct.name as car_type_name, ic.name as company_name, ca.name as coverage_area_name " +
            "FROM insurance_policy p " +
            "LEFT JOIN car_type ct ON p.car_type_id = ct.id " +
            "LEFT JOIN insurance_company ic ON p.company_id = ic.id " +
            "LEFT JOIN coverage_area ca ON p.coverage_area_id = ca.id " +
            "WHERE 1=1 " +
            "<if test='carTypeId != null'> AND p.car_type_id = #{carTypeId}</if>" +
            "<if test='companyId != null'> AND p.company_id = #{companyId}</if>" +
            "<if test='coverageAreaId != null'> AND p.coverage_area_id = #{coverageAreaId}</if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (p.rules LIKE CONCAT('%',#{keyword},'%') OR p.conditions LIKE CONCAT('%',#{keyword},'%') OR p.notes LIKE CONCAT('%',#{keyword},'%'))</if>" +
            "ORDER BY p.updated_at DESC" +
            "</script>")
    IPage<InsurancePolicy> selectPolicyPage(Page<InsurancePolicy> page,
                                            @Param("carTypeId") Long carTypeId,
                                            @Param("companyId") Long companyId,
                                            @Param("coverageAreaId") Long coverageAreaId,
                                            @Param("keyword") String keyword);

    @Select("SELECT p.*, ct.name as car_type_name, ic.name as company_name, ca.name as coverage_area_name " +
            "FROM insurance_policy p " +
            "LEFT JOIN car_type ct ON p.car_type_id = ct.id " +
            "LEFT JOIN insurance_company ic ON p.company_id = ic.id " +
            "LEFT JOIN coverage_area ca ON p.coverage_area_id = ca.id " +
            "WHERE p.id = #{id}")
    InsurancePolicy selectPolicyById(@Param("id") Long id);
}
