package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.zxing.WriterException;
import com.shenkong.dao.PartnerDao;
import com.shenkong.dto.PartnerDTO;
import com.shenkong.dto.SchoolSimpleDTO;
import com.shenkong.entity.Partner;
import com.shenkong.entity.School;
import com.shenkong.service.PartnerService;
import com.shenkong.util.QrCodeUtil;
import com.shenkong.util.Result;
import com.shenkong.vo.PartnerListVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PartnerServiceImpl implements PartnerService {

    @Autowired
    private PartnerDao partnerDao;

    @Value("${file.upload.access-path}")
    private String fileAccessPrefix;

    @Value("${file.upload.base-path}")
    private String fileBasePath;

    @Value("${file.upload.sub-dir}")
    private String fileSubDir;

    @Value("${file.upload.default-avatar}")
    private String defaultAvatarPath;
    // 二维码文件名前缀
    private static final String QR_CODE_PREFIX = "partner_";
    //定义审核失败
    private static final String AUDIT_FAIL_STATUS = "3";
    /**
     * 工具方法：将逗号分隔的校区名称字符串（如"北京海淀校区,北京朝阳校区"）解析为ID列表（校验有效性）
     */
    //通用校验校区ID有效性
    private void validateSchoolIds(List<Integer> schoolIds) {
        if (CollectionUtils.isEmpty(schoolIds)) {
            return; // 空列表无需校验（代表清空/不关联校区）
        }
        for (Integer schoolId : schoolIds) {
            if (schoolId == null || schoolId <= 0) {
                throw new RuntimeException("校区ID：" + schoolId + " 不合法（必须为正整数）");
            }
            Integer schoolCount = partnerDao.checkSchoolIdExists(schoolId);
            if (schoolCount == null || schoolCount == 0) {
                throw new RuntimeException("校区ID：" + schoolId + " 不存在或已删除，请选择有效校区");
            }
        }
    }
    // 二维码文件名前缀（避免重复）
    private void convertSchoolIdsStrToArr(List<PartnerDTO> partnerDTOList) {
        if (CollectionUtils.isEmpty(partnerDTOList)) {
            return;
        }
        for (PartnerDTO dto : partnerDTOList) {
            // 1. 原有逻辑：解析校区ID字符串为List<Integer>
            String schoolIdsStr = dto.getSchoolIdsStr();
            if (StringUtils.hasText(schoolIdsStr)) {
                List<Integer> schoolIds = Arrays.stream(schoolIdsStr.split(","))
                        .map(Integer::valueOf)
                        .collect(Collectors.toList());
                dto.setSchoolIds(schoolIds);
            } else {
                dto.setSchoolIds(new ArrayList<>());
            }
            dto.setSchoolIdsStr(null); // 清空临时字段

            // 2. 调整逻辑：数据库已存完整路径，直接赋值给qrCodeUrl
            String qrFullPath = dto.getReferralCode(); // 数据库存储的完整虚拟路径
            if (StringUtils.hasText(qrFullPath)) {
                dto.setQrCodeUrl(qrFullPath);
            }
            // 可选：隐藏原存储字段，仅返回qrCodeUrl给前端
            // dto.setReferralCode(null);
        }
    }
    /**
     * 查询合伙人列表
     * @param pageNum 第几页 pageSize 每页显示几条
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<PartnerListVO>> getAllPartners(Integer pageNum, Integer pageSize) {
        IPage<PartnerListVO> page = new Page<>(pageNum, pageSize);
        IPage<PartnerListVO> resultPage = partnerDao.selectAllPartners(page);
        // 新VO无多余字段，无需额外处理
        return Result.success(resultPage);
    }

    /**
     * 根据合伙人姓名（合伙人管理区域）查询合伙人列表
     * @param pageNum 第几页 pageSize 每页显示几条
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<PartnerDTO>> getPartnerByCondition(Integer pageNum, Integer pageSize, String partnerName, String schoolName) {

        IPage<PartnerDTO> page = new Page<>(pageNum, pageSize);
        IPage<PartnerDTO> resultPage = partnerDao.selectPartnerByCondition(page, partnerName, schoolName);
        convertSchoolIdsStrToArr(resultPage.getRecords());
        boolean hasCondition = (partnerName != null && !partnerName.isEmpty()) && (schoolName != null && !schoolName.isEmpty());
        if (hasCondition || resultPage.getTotal() == 0) {
            return Result.error("暂无匹配的合伙人数据");
        }else{
            return Result.success(resultPage);
        }
    }
    //查询审核通过的合伙人（带校区名称）
    @Override
    public Result<IPage<PartnerDTO>> getPassedPartners(Integer pageNum, Integer pageSize) {
        IPage<PartnerDTO> page = new Page<>(pageNum, pageSize);
        IPage<PartnerDTO> resultPage = partnerDao.selectPassedPartners(page);
        convertSchoolIdsStrToArr(resultPage.getRecords());
        return Result.success(resultPage);
    }

    //查询所有未删除的校区
    @Override
    public Result<List<SchoolSimpleDTO>> getAllSchools() {
        List<SchoolSimpleDTO> schoolList = partnerDao.selectAllSchools();
        return Result.success(schoolList);
    }
    /**
     * 新增合伙人
     * partnerName合伙人姓名
     * address合伙人管理区域
     * isPre是否有上级合伙人（0否1是）
     * tel联系方式
     * email邮箱
     * paymentAccount打款账户
     * commissionRate分佣比例
     * @param
     * @return返回成功或失败信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> addPartner(PartnerDTO partnerDTO) {
        // 1. 必传参数校验
        if (!StringUtils.hasText(partnerDTO.getPartnerName())) {
            return Result.error("合伙人姓名不能为空");
        }
        if (!StringUtils.hasText(partnerDTO.getTel())) {
            return Result.error("手机号不能为空");
        }
        if (!StringUtils.hasText(partnerDTO.getPaymentAccount())) {
            return Result.error("打款账户不能为空");
        }
        if (partnerDTO.getIsPre() == null) {
            return Result.error("是否有上级（isPre）不能为空（1=有，0=无）");
        }

        // 2. 上级合伙人校验
        Integer preId = 0;
        if ("1".equals(partnerDTO.getIsPre())) {
            if (partnerDTO.getPreId() == null) {
                return Result.error("isPre=1时，上级合伙人ID（preId）不能为空");
            }
            Integer parentCount = partnerDao.checkPartnerIdExists(partnerDTO.getPreId());
            if (parentCount == null || parentCount == 0) {
                return Result.error("上级合伙人ID不存在或已删除");
            }
            preId = partnerDTO.getPreId();
        }

        // 3. 校验关联校区ID
        List<Integer> schoolIds = partnerDTO.getSchoolIds();
        validateSchoolIds(schoolIds);

        // 4. 构建Partner实体
        Partner partner = Partner.builder()
                .partnerName(partnerDTO.getPartnerName())
                .preId(preId)
                .tel(partnerDTO.getTel())
                .email(partnerDTO.getEmail())
                .paymentAccount(partnerDTO.getPaymentAccount())
                .status("1") // 默认为待审核
                .delflag("0")
                .partnerAvatar(StringUtils.hasText(partnerDTO.getPartnerAvatar())
                        ? partnerDTO.getPartnerAvatar()
                        : defaultAvatarPath)
                .remark("--")
                .isPre(partnerDTO.getIsPre())
                .build();

        // 5. 插入合伙人
        int insertCount = partnerDao.insert(partner);
        if (insertCount <= 0) {
            return Result.error("合伙人新增失败");
        }
        Integer partnerId = partner.getPartnerId();

        // 6. 生成二维码相关路径
        String randomStr = UUID.randomUUID().toString().substring(0, 6);
        String qrFileName = QR_CODE_PREFIX + partnerId + "_" + randomStr + ".png";

        // 拼接二维码前端访问路径
        String qrFullVirtualPath = fileAccessPrefix + qrFileName;

        // 拼接二维码本地存储路径
        String qrLocalStorageDir = Paths.get(fileBasePath, fileSubDir).toString();
        // 确保存储目录存在
        File qrDir = new File(qrLocalStorageDir);
        if (!qrDir.exists()) {
            qrDir.mkdirs();
        }

        // 生成二维码文件
        String qrContent = String.format("partnerId=%d", partnerId);
        try {
            QrCodeUtil.generateQrCode(qrContent, qrLocalStorageDir, qrFileName);
        } catch (WriterException | IOException e) {
            e.printStackTrace();
            throw new RuntimeException("二维码生成失败：" + e.getMessage());
        }

        // 7. 更新二维码完整虚拟路径到数据库
        int updateCount = partnerDao.updateReferralCode(partnerId, qrFullVirtualPath);
        if (updateCount <= 0) {
            throw new RuntimeException("二维码路径更新失败");
        }

        // 8. 批量关联校区
        if (!CollectionUtils.isEmpty(schoolIds)) {
            List<Map<String, Integer>> partnerSchoolMapList = new ArrayList<>();
            for (Integer schoolId : schoolIds) {
                Map<String, Integer> map = new HashMap<>();
                map.put("partnerId", partnerId);
                map.put("schoolId", schoolId);
                partnerSchoolMapList.add(map);
            }
            partnerDao.insertPartnerSchoolBatch(partnerSchoolMapList);
        }

        return Result.success("合伙人新增成功，二维码路径：" + qrFullVirtualPath +
                (CollectionUtils.isEmpty(schoolIds) ? "" : "，关联校区：" + schoolIds.size() + " 个"));
    }
    /**
     * 修改合伙人信息
     * partnerName合伙人姓名
     * address合伙人管理区域
     * isPre是否有上级合伙人（0否1是）
     * tel联系方式
     * email邮箱
     * paymentAccount打款账户
     * commissionRate分佣比例
     * @param
     * @return返回成功或失败信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updatePartner(PartnerDTO partnerDTO) {
        // 1. 必传参数校验
        if (partnerDTO.getPartnerId() == null) {
            return Result.error("合伙人ID（partnerId）不能为空");
        }

        // 2. 校验合伙人是否存在
        Integer partnerCount = partnerDao.checkPartnerIdExists(partnerDTO.getPartnerId());
        if (partnerCount == null || partnerCount == 0) {
            return Result.error("合伙人不存在或已删除，无法修改");
        }

        // 3. 禁止修改姓名
        if (StringUtils.hasText(partnerDTO.getPartnerName())) {
            return Result.error("合伙人姓名不可修改");
        }

        // 4. 处理isPre和preId逻辑（原有无修改）
        Integer preId = null;
        String isPre = partnerDTO.getIsPre();
        if (isPre != null) {
            if (!"0".equals(isPre) && !"1".equals(isPre)) {
                return Result.error("是否有上级（isPre）必须为 '0' 或 '1'（0=无，1=有）");
            }
            if ("0".equals(isPre)) {
                preId = 0;
            } else {
                if (partnerDTO.getPreId() == null) {
                    return Result.error("isPre=1时，上级合伙人ID（preId）不能为空");
                }
                Integer parentCount = partnerDao.checkPartnerIdExists(partnerDTO.getPreId());
                if (parentCount == null || parentCount == 0) {
                    return Result.error("上级合伙人ID不存在或已删除");
                }
                preId = partnerDTO.getPreId();
            }
        }

        // 5. 校验关联的校区ID（若传入schoolIds）
        List<Integer> schoolIds = partnerDTO.getSchoolIds();
        if (schoolIds != null) { // 仅当传了schoolIds时才校验（null代表不修改校区关联）
            validateSchoolIds(schoolIds);
        }

        // 6. 构建更新条件（原有无修改）
        LambdaUpdateWrapper<Partner> updateWrapper = Wrappers.lambdaUpdate(Partner.class)
                .eq(Partner::getPartnerId, partnerDTO.getPartnerId())
                .eq(Partner::getDelflag, "0");

        if (StringUtils.hasText(partnerDTO.getTel())) {
            updateWrapper.set(Partner::getTel, partnerDTO.getTel());
        }
        if (StringUtils.hasText(partnerDTO.getEmail())) {
            updateWrapper.set(Partner::getEmail, partnerDTO.getEmail());
        }
        if (preId != null) {
            updateWrapper.set(Partner::getPreId, preId);
        }
        if (isPre != null) {
            updateWrapper.set(Partner::getIsPre, isPre);
        }
        if (StringUtils.hasText(partnerDTO.getPaymentAccount())) {
            updateWrapper.set(Partner::getPaymentAccount, partnerDTO.getPaymentAccount());
        }
        if (StringUtils.hasText(partnerDTO.getStatus())) {
            updateWrapper.set(Partner::getStatus, partnerDTO.getStatus());
        }

        // 7. 执行更新（原有无修改）
        int updateCount = partnerDao.update(updateWrapper);

        // 8. 更新校区关联（核心新增逻辑）
        if (schoolIds != null) {
            // 先删除原有所有关联
            partnerDao.deletePartnerSchoolByPartnerId(partnerDTO.getPartnerId());
            // 再插入新的关联（若schoolIds非空）
            if (!schoolIds.isEmpty()) {
                List<Map<String, Integer>> partnerSchoolMapList = new ArrayList<>();
                for (Integer schoolId : schoolIds) {
                    Map<String, Integer> map = new HashMap<>();
                    map.put("partnerId", partnerDTO.getPartnerId());
                    map.put("schoolId", schoolId);
                    partnerSchoolMapList.add(map);
                }
                partnerDao.insertPartnerSchoolBatch(partnerSchoolMapList);
            }
        }

        return updateCount > 0 || schoolIds != null
                ? Result.success("合伙人信息修改成功")
                : Result.error("合伙人信息修改失败（无字段变更或数据已最新）");
    }

    /**
     * 删除合伙人
     * @param
     * @return返回成功或失败信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deletePartner(Integer partnerId) {
        if (partnerId == null) {
            return Result.error("合伙人Id不能为空");
        }
        Integer partnerCount = partnerDao.checkPartnerIdExists(partnerId);
        if (partnerCount == null || partnerCount == 0) {
            return Result.error("合伙人不存在或已被删除");
        }

        // 第一步：逻辑删除合伙人（原有无修改）
        LambdaUpdateWrapper<Partner> deleteWrapper = Wrappers.lambdaUpdate(Partner.class)
                .eq(Partner::getPartnerId, partnerId)
                .eq(Partner::getDelflag, 0)
                .set(Partner::getDelflag, 1);
        int deleteCount = partnerDao.update(deleteWrapper);

        // 第二步：删除中间表关联（核心新增逻辑）
        partnerDao.deletePartnerSchoolByPartnerId(partnerId);

        return deleteCount > 0 ? Result.success("合伙人删除成功") : Result.error("合伙人删除失败");
    }
    /**
     * 修改合伙人审批状态
     * @param
     * @return返回成功或失败信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updatePartnerStatus(PartnerDTO partnerDTO) {
        // 1. 校验审核状态不能为空
        if (!StringUtils.hasText(partnerDTO.getStatus())) {
            return Result.error("审核状态不能为空");
        }
        // 2. 审核失败时，强制校验备注
        if (AUDIT_FAIL_STATUS.equals(partnerDTO.getStatus())) {
            // 备注不能为空/空字符串/仅空格
            if (!StringUtils.hasText(partnerDTO.getRemark())) {
                return Result.error("审核失败时，备注信息不能为空，请填写失败原因！");
            }
            // 禁止备注为默认的"--"
            if ("--".equals(partnerDTO.getRemark().trim())) {
                return Result.error("备注不能为默认的'--'，请填写具体的审核失败原因！");
            }
        }
        if (partnerDTO.getPartnerId() == null) {
            return Result.error("合伙人ID（partnerId）不能为空");
        }

        // 2. 校验合伙人是否存在（未删除）
        Integer partnerCount = partnerDao.checkPartnerIdExists(partnerDTO.getPartnerId());
        if (partnerCount == null || partnerCount == 0) {
            return Result.error("合伙人不存在或已删除，无法修改状态");
        }

        // 3. 校验status是否为有效字典值
        List<String> validStatusKeys = partnerDao.selectValidAuditStatusKeys();
        if (CollectionUtils.isEmpty(validStatusKeys) || !validStatusKeys.contains(partnerDTO.getStatus())) {
            return Result.error("无效的审核状态！允许的值：" + String.join(",", validStatusKeys));
        }

        // 4. 执行状态更新
        LambdaUpdateWrapper<Partner> updateWrapper = Wrappers.lambdaUpdate(Partner.class)
                .eq(Partner::getPartnerId, partnerDTO.getPartnerId())
                .eq(Partner::getDelflag, "0")
                .set(Partner::getStatus, partnerDTO.getStatus());

        if (AUDIT_FAIL_STATUS.equals(partnerDTO.getStatus())) {
            updateWrapper.set(Partner::getRemark, partnerDTO.getRemark());
        }

        int updateCount = partnerDao.update(updateWrapper);

        // 5. 返回结果
        return updateCount > 0 ? Result.success("合伙人审核状态修改成功") : Result.error("合伙人审核状态修改失败（数据已最新）");
    }
    // 根据ID查询合伙人详情
    @Override
    public Result<PartnerDTO> getPartnerById(Integer partnerId) {
        if (partnerId == null || partnerId <= 0) {
            return Result.error("合伙人ID不合法");
        }

        // 1. 校验合伙人是否存在
        Integer partnerCount = partnerDao.checkPartnerIdExists(partnerId);
        if (partnerCount == null || partnerCount == 0) {
            return Result.error("合伙人不存在或已删除");
        }

        // 2. 查询合伙人详情
        PartnerDTO partnerDetail = partnerDao.selectPartnerDetailById(partnerId);
        if (partnerDetail == null) {
            return Result.error("未找到合伙人信息");
        }

        // 3. 处理校区ID字符串和二维码URL
        processPartnerDetail(partnerDetail);

        return Result.success(partnerDetail);
    }

    /**
     * 处理合伙人详情数据
     */
    private void processPartnerDetail(PartnerDTO partnerDetail) {
        // 处理校区ID字符串
        String schoolIdsStr = partnerDetail.getSchoolIdsStr();
        if (StringUtils.hasText(schoolIdsStr)) {
            List<Integer> schoolIds = Arrays.stream(schoolIdsStr.split(","))
                    .map(Integer::valueOf)
                    .collect(Collectors.toList());
            partnerDetail.setSchoolIds(schoolIds);
        } else {
            partnerDetail.setSchoolIds(new ArrayList<>());
        }
        partnerDetail.setSchoolIdsStr(null); // 清空临时字段

        // 设置二维码URL
        String referralCode = partnerDetail.getReferralCode();
        if (StringUtils.hasText(referralCode)) {
            partnerDetail.setQrCodeUrl(referralCode);
        }

        // 设置parentPartnerName（如果为空或null，设置为"无"）
        if (!StringUtils.hasText(partnerDetail.getParentPartnerName())) {
            partnerDetail.setParentPartnerName("无");
        }
    }
    /**
     * 删除审核记录（仅更新isDelete=1）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deleteAuditRecord(Integer partnerId) {
        // 1. 校验合伙人ID非空
        if (partnerId == null || partnerId <= 0) {
            return Result.error("合伙人ID不合法，不能为空且必须为正整数！");
        }

        // 2. 校验合伙人是否存在（核心数据未删除，delflag=0）
        Integer partnerCount = partnerDao.checkPartnerIdExists(partnerId);
        if (partnerCount == null || partnerCount == 0) {
            return Result.error("合伙人不存在或已被删除核心数据，无法操作审核记录！");
        }

        // 3. 校验当前isDelete是否已为1（避免重复操作）
        Partner partner = partnerDao.selectById(partnerId);
        if (partner != null && "1".equals(partner.getIsDelete())) {
            return Result.error("该合伙人的审核记录已被删除，无需重复操作！");
        }

        // 4. 更新isDelete字段为1（仅修改审核记录标识）
        LambdaUpdateWrapper<Partner> updateWrapper = Wrappers.lambdaUpdate(Partner.class)
                .eq(Partner::getPartnerId, partnerId)
                .eq(Partner::getDelflag, "0") // 确保核心数据未删除
                .set(Partner::getIsDelete, "1"); // 仅修改审核记录删除标识

        int updateCount = partnerDao.update(updateWrapper);

        // 5. 返回结果
        if (updateCount > 0) {
            return Result.success("审核记录删除成功！");
        } else {
            return Result.error("审核记录删除失败，请重试！");
        }
    }
}
