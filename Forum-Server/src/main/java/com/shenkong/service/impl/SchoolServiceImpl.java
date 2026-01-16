package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.SchoolDao;
import com.shenkong.dto.PartnerSimpleDTO;
import com.shenkong.dto.SchoolDTO;
import com.shenkong.entity.Partner;
import com.shenkong.entity.School;
import com.shenkong.service.SchoolService;
import com.shenkong.util.Result;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SchoolServiceImpl implements SchoolService {
    @Autowired
    private SchoolDao schoolDao;
    /**
     * 通用方法：处理partnerIds字符串转数组
     */
    private void formatPartnerIds(IPage<SchoolDTO> page) {
        page.getRecords().forEach(dto -> {
            List<Integer> ids = new ArrayList<>();
            if (StringUtils.hasText(dto.getPartnerIdsStr())) {
                // 拆分字符串 + 转数字 + 过滤无效值（避免NaN）
                ids = Arrays.stream(dto.getPartnerIdsStr().split(","))
                        .map(str -> {
                            try {
                                return Integer.parseInt(str.trim());
                            } catch (NumberFormatException e) {
                                return null; // 过滤非数字ID
                            }
                        })
                        .filter(Objects::nonNull) // 移除null值
                        .collect(Collectors.toList());
            }
            dto.setPartnerIds(ids); // 设置数组格式ID
            dto.setPartnerIdsStr(null); // 清空临时字段，不返回给前端
        });
    }

    /**
     * 查询校区列表
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    @Transactional
    public Result<IPage<SchoolDTO>> getAllSchool(Integer pageNum, Integer pageSize) {
        IPage<SchoolDTO> page = new Page<>(pageNum, pageSize);
        IPage<SchoolDTO> resultPage = schoolDao.selectAllSchool(page);
        formatPartnerIds(resultPage);

        return Result.success(resultPage);
    }

    /**
     * 根据合伙人姓名（校区名称）查询校区列表
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<SchoolDTO>> getAllSchoolByCondition(Integer pageNum, Integer pageSize, String partnerName, String schoolName) {
        IPage<SchoolDTO> page = new Page<>(pageNum, pageSize);
        IPage<SchoolDTO> resultPage = schoolDao.selectAllSchoolByCondition(page, partnerName, schoolName);
        // 核心：将逗号字符串转为数组
        formatPartnerIds(resultPage);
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
    public Result<List<PartnerSimpleDTO>> getAllPartners() {
        List<PartnerSimpleDTO> partnerList = schoolDao.selectAllPartners();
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

        // 新增核心逻辑：校验校区名称是否已存在（未删除）
        Integer nameCount = schoolDao.checkSchoolNameExists(school.getSchoolName().trim());
        if (nameCount != null && nameCount > 0) {
            return Result.error("校区名称【" + school.getSchoolName() + "】已存在，请勿重复添加");
        }

        if (school.getPartnerIds() == null || school.getPartnerIds().isEmpty()) {
            return Result.error("至少选择一个合伙人");
        }
        if (!StringUtils.hasText(school.getProvince()) || !StringUtils.hasText(school.getCity())) {
            return Result.error("省份和城市不能为空");
        }

        // 原有合伙人ID校验、插入校区、关联合伙人等逻辑保持不变
        for (Integer partnerId : school.getPartnerIds()) {
            Integer count = schoolDao.checkPartnerIdExists(partnerId);
            if (count == null || count == 0) {
                return Result.error("合伙人ID：" + partnerId + " 不存在或未审核通过，请选择有效的合伙人");
            }
        }

        int insertCount = schoolDao.insert(school);
        if (insertCount <= 0) {
            return Result.error("校区插入失败");
        }

        List<Map<String, Integer>> partnerSchoolMapList = new ArrayList<>();
        for (Integer partnerId : school.getPartnerIds()) {
            Map<String, Integer> map = new HashMap<>();
            map.put("partnerId", partnerId);
            map.put("schoolId", school.getSchoolId());
            partnerSchoolMapList.add(map);
        }
        schoolDao.insertPartnerSchoolBatch(partnerSchoolMapList);

        return Result.success("校区插入成功，关联合伙人：" + school.getPartnerIds().size() + " 个");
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

        // 校验校区是否存在
        Integer schoolCount = schoolDao.checkSchoolIdExists(school.getSchoolId());
        if (schoolCount == null || schoolCount == 0) {
            return Result.error("校区不存在或已被删除，无法修改");
        }

        // 校验合伙人ID（仅审核通过的会通过校验）
        if (school.getPartnerIds() != null && !school.getPartnerIds().isEmpty()) {
            for (Integer partnerId : school.getPartnerIds()) {
                Integer count = schoolDao.checkPartnerIdExists(partnerId);
                if (count == null || count == 0) {
                    return Result.error("合伙人ID：" + partnerId + " 不存在或未审核通过，请选择有效的合伙人");
                }
            }
        }

        // 第一步：更新校区基础信息
        LambdaUpdateWrapper<School> updateWrapper = Wrappers.lambdaUpdate(School.class)
                .eq(School::getSchoolId, school.getSchoolId())
                .eq(School::getDelflag, 0);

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
        schoolDao.update(updateWrapper);

        // 第二步：修改合伙人关联
        if (school.getPartnerIds() != null) {
            // 先删除原有所有关联
            schoolDao.deletePartnerSchoolBySchoolId(school.getSchoolId());
            // 再插入新的关联（仅审核通过的合伙人）
            if (!school.getPartnerIds().isEmpty()) {
                List<Map<String, Integer>> partnerSchoolMapList = new ArrayList<>();
                for (Integer partnerId : school.getPartnerIds()) {
                    Map<String, Integer> map = new HashMap<>();
                    map.put("partnerId", partnerId);
                    map.put("schoolId", school.getSchoolId());
                    partnerSchoolMapList.add(map);
                }
                schoolDao.insertPartnerSchoolBatch(partnerSchoolMapList);
            }
        }

        return Result.success("校区修改成功");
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

        // 逻辑删除校区
        LambdaUpdateWrapper<School> deleteWrapper = Wrappers.lambdaUpdate(School.class)
                .eq(School::getSchoolId, schoolId)
                .eq(School::getDelflag, 0)
                .set(School::getDelflag, 1);
        schoolDao.update(deleteWrapper);

        // 删除中间表关联
        schoolDao.deletePartnerSchoolBySchoolId(schoolId);

        return Result.success("校区删除成功");
    }
}
