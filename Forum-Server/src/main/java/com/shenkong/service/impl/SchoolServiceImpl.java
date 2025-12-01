package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.SchoolDao;
import com.shenkong.dto.SchoolDTO;
import com.shenkong.entity.Partner;
import com.shenkong.entity.School;
import com.shenkong.service.SchoolService;
import com.shenkong.util.Result;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SchoolServiceImpl implements SchoolService {
    @Autowired
    private SchoolDao schoolDao;
    /**
     * 查询校区列表
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    @Transactional
    public Result<IPage<SchoolDTO>> getAllSchool(Integer pageNum, Integer pageSize) {
        IPage<SchoolDTO> page = new Page<>(pageNum,pageSize);
        IPage<SchoolDTO> resultPage = schoolDao.selectAllSchool(page);
        return Result.success(resultPage);
    }
    /**
     * 根据合伙人姓名（校区名称）查询校区列表
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<SchoolDTO>> getAllSchoolByCondition(Integer pageNum, Integer pageSize, String partnerName, String schoolName) {
        IPage<SchoolDTO> page = new Page<>(pageNum,pageSize);
        IPage<SchoolDTO> resultPage = schoolDao.selectAllSchoolByCondition(page,partnerName,schoolName);
        // 只有当有查询条件但没有匹配数据时才返回错误
        boolean hasCondition = (partnerName != null && !partnerName.trim().isEmpty())
                || (schoolName != null && !schoolName.trim().isEmpty());
        if (hasCondition && resultPage.getTotal() == 0) {
            return Result.error("暂无匹配的校区数据");
        } else {
            return Result.success(resultPage);
        }
    }
    /**
     * 查询合伙人
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    public Result<List<School>> getAllPartners() {
        List<School> partnerList = schoolDao.selectAllPartnersFromSchool();
        return Result.success(partnerList);
    }
    /**
     * 新增校区
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> addSchool(School school) {
        // 参数校验（必传字段）
        if (!StringUtils.hasText(school.getSchoolName())) {
            return Result.error("校区名称不能为空");
        }
        if (school.getPartnerId() == null) {
            return Result.error("合伙人ID不能为空");
        }
        if (!StringUtils.hasText(school.getProvince()) || !StringUtils.hasText(school.getCity())) {
            return Result.error("省份和城市不能为空");
        }
        Integer partnerCount = schoolDao.checkPartnerIdExists(school.getPartnerId());
        if (partnerCount == null || partnerCount == 0) {
            return Result.error("合伙人ID不存在，请选择有效的合伙人");
        }
        int insertCount = schoolDao.insert(school);
        return insertCount > 0 ? Result.success("校区插入成功") : Result.error("校区插入失败");
    }
    /**
     * 修改校区
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateSchool(School school) {
        if (school.getSchoolId() == null) {
            return Result.error("校区ID不能为空");
        }
        Integer schoolCount = schoolDao.checkSchoolIdExists(school.getSchoolId());
        if (schoolCount == null || schoolCount == 0) {
            return Result.error("校区不存在或已被删除，无法修改");
        }
        if (school.getPartnerId() != null) {
            Integer partnerCount = schoolDao.checkPartnerIdExists(school.getPartnerId());
            if (partnerCount == null || partnerCount == 0) {
                return Result.error("合伙人ID不存在，请选择有效的合伙人");
            }
        }

        //  用 LambdaUpdateWrapper 构造更新语句（只更新非 null 字段）
        LambdaUpdateWrapper<School> updateWrapper = Wrappers.lambdaUpdate(School.class)
                // 条件：只更新指定 schoolId 且未删除的校区
                .eq(School::getSchoolId, school.getSchoolId())
                .eq(School::getDelflag, 0);

        // 按需更新字段：非 null 才更新（前端可只传需要修改的字段）
        if (StringUtils.hasText(school.getSchoolName())) {
            updateWrapper.set(School::getSchoolName, school.getSchoolName());
        }
        if (StringUtils.hasText(school.getProvince())) {
            updateWrapper.set(School::getProvince, school.getProvince());
        }
        if (StringUtils.hasText(school.getCity())) {
            updateWrapper.set(School::getCity, school.getCity());
        }
        if (StringUtils.hasText(school.getArea())) {
            updateWrapper.set(School::getArea, school.getArea());
        }
        if (StringUtils.hasText(school.getAddress())) {
            updateWrapper.set(School::getAddress, school.getAddress());
        }
        if (school.getPartnerId() != null) {
            updateWrapper.set(School::getPartnerId, school.getPartnerId());
        }

        // 执行更新（BaseMapper 的 update 方法，接收 LambdaUpdateWrapper）
        int updateCount = schoolDao.update(updateWrapper);

        return updateCount > 0 ? Result.success("校区修改成功") : Result.error("校区修改失败（无字段变更或数据已更新）");
    }
    /**
     * 删除校区
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deleteSchool(Integer schoolId) {
        if (schoolId == null) {
            return Result.error("校区ID不能为空");
        }

        Integer schoolCount = schoolDao.checkSchoolIdExists(schoolId);
        if (schoolCount == null || schoolCount == 0) {
            return Result.error("校区不存在或已被删除，无需重复删除");
        }

        // 用 LambdaUpdateWrapper 构造删除语句（逻辑删除：delflag=1）
        LambdaUpdateWrapper<School> deleteWrapper = Wrappers.lambdaUpdate(School.class)
                .eq(School::getSchoolId, schoolId) // 目标校区
                .eq(School::getDelflag, 0) // 仅删除未被删除的校区
                .set(School::getDelflag, 1); // 逻辑删除标记

        // 执行删除
        int deleteCount = schoolDao.update(deleteWrapper);

        return deleteCount > 0 ? Result.success("校区删除成功") : Result.error("校区删除失败");
    }
}
