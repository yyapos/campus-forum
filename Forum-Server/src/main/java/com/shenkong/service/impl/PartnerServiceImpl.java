package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.zxing.WriterException;
import com.shenkong.dao.PartnerDao;
import com.shenkong.dto.PartnerDTO;
import com.shenkong.entity.Partner;
import com.shenkong.service.PartnerService;
import com.shenkong.util.QrCodeUtil;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PartnerServiceImpl implements PartnerService {

    @Autowired
    private PartnerDao partnerDao;
    // 本地存储路径（与虚拟路径配置一致）
    private static final String LOCAL_SAVE_PATH = "D:/images/campus";
    // 二维码文件名前缀（避免重复）
    private static final String QR_CODE_PREFIX = "partner_";
    /**
     * 查询合伙人列表
     * @param pageNum 第几页 pageSize 每页显示几条
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<PartnerDTO>> getAllPartners(Integer pageNum, Integer pageSize) {
        // 创建分页对象
        IPage<PartnerDTO> page = new Page<>(pageNum, pageSize);
        IPage<PartnerDTO> resultPage = partnerDao.selectAllPartners(page);
        // 调用Dao查询（无需传isPre，默认查询上级合伙人）
        return Result.success(resultPage);
    }
    /**
     * 根据合伙人姓名（合伙人管理区域）查询合伙人列表
     * @param pageNum 第几页 pageSize 每页显示几条
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<PartnerDTO>> getPartnerByCondition(Integer pageNum, Integer pageSize, String partnerName, String address) {

        IPage<PartnerDTO> page = new Page<>(pageNum, pageSize);
        IPage<PartnerDTO> resultPage = partnerDao.selectPartnerByCondition(page, partnerName, address);
        boolean hasCondition = (partnerName != null && !partnerName.isEmpty()) && (address != null && !address.isEmpty());
        if (hasCondition && resultPage.getTotal() == 0) {
            return Result.error("暂无匹配的合伙人数据");
        }else{
            return Result.success(resultPage);
        }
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
    @Transactional(rollbackFor = Exception.class) // 事务保障：原子操作
    public Result<?> addPartner(PartnerDTO partnerDTO) {
        // 1. 必传参数校验（删除 status 的非空校验）
        if (!StringUtils.hasText(partnerDTO.getPartnerName())) {
            return Result.error("合伙人姓名不能为空");
        }
        if (!StringUtils.hasText(partnerDTO.getTel())) {
            return Result.error("手机号不能为空");
        }
        if (!StringUtils.hasText(partnerDTO.getAddress())) {
            return Result.error("管理区域不能为空");
        }
        if (!StringUtils.hasText(partnerDTO.getPaymentAccount())) {
            return Result.error("打款账户不能为空");
        }
        if (partnerDTO.getIsPre() == null) {
            return Result.error("是否有上级（isPre）不能为空（1=有，0=无）");
        }

        // 2. 上级合伙人校验（isPre=1时）
        Integer preId = 0; // 默认无上级
        if ("1".equals(partnerDTO.getIsPre())) { // 字符串比较，而非数字比较
            if (partnerDTO.getPreId() == null) {
                return Result.error("isPre=1时，上级合伙人ID（preId）不能为空");
            }
            Integer parentCount = partnerDao.checkPartnerIdExists(partnerDTO.getPreId());
            if (parentCount == null || parentCount == 0) {
                return Result.error("上级合伙人ID不存在或已删除");
            }
            preId = partnerDTO.getPreId();
        }

        // 3. 构建 Partner 实体，status 默认为 1（前端不传自动赋值）
        Partner partner = Partner.builder()
                .partnerName(partnerDTO.getPartnerName())
                .address(partnerDTO.getAddress())
                .preId(preId)
                .tel(partnerDTO.getTel())
                .email(partnerDTO.getEmail())
                .paymentAccount(partnerDTO.getPaymentAccount())
                .status("1") // 默认值 1，无需前端传递（若数据库是数字类型，去掉引号改为 1）
                .delflag("0") // 默认未删除
                .isPre(partnerDTO.getIsPre())
                .build();

        // 插入数据库（BaseMapper 的 insert 方法，返回影响行数）
        int insertCount = partnerDao.insert(partner);
        if (insertCount <= 0) {
            return Result.error("合伙人新增失败");
        }

        // 4. 生成二维码（核心：用自增的 partnerId + tel 作为内容）
        Integer partnerId = partner.getPartnerId(); // 插入后获取自增主键
        // 二维码内容：仅保留 partnerId
        String qrContent = String.format("partnerId=%d", partnerId);
        // 文件名：partner_${partnerId}_${6位随机字符串}.png（无手机号，保证唯一）
        String randomStr = UUID.randomUUID().toString().substring(0, 6); // 生成6位随机字符串
        String qrFileName = QR_CODE_PREFIX + partnerId + "_" + randomStr + ".png";
        try {
            // 生成并保存二维码到本地路径
            QrCodeUtil.generateQrCode(qrContent, LOCAL_SAVE_PATH, qrFileName);
        } catch (WriterException | IOException e) {
            // 二维码生成/保存失败，事务回滚
            e.printStackTrace();
            throw new RuntimeException("二维码生成失败：" + e.getMessage());
        }

        // 5. 更新数据库的 referralCode 字段（存储二维码文件名）
        int updateCount = partnerDao.updateReferralCode(partnerId, qrFileName);
        if (updateCount <= 0) {
            throw new RuntimeException("二维码路径更新失败");
        }

        // 6. 返回结果（前端访问路径：/images/partners/文件名）
        String qrVirtualPath = "/images/partners/" + qrFileName;
        return Result.success("合伙人新增成功，二维码路径：" + qrVirtualPath);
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
        // 1. 必传参数校验（partnerId 为唯一主键）
        if (partnerDTO.getPartnerId() == null) {
            return Result.error("合伙人ID（partnerId）不能为空");
        }

        // 2. 校验合伙人是否存在（未删除）
        Integer partnerCount = partnerDao.checkPartnerIdExists(partnerDTO.getPartnerId());
        if (partnerCount == null || partnerCount == 0) {
            return Result.error("合伙人不存在或已删除，无法修改");
        }

        // 3. 禁止修改姓名（前端传值也忽略）
        if (StringUtils.hasText(partnerDTO.getPartnerName())) {
            return Result.error("合伙人姓名不可修改");
        }

        // 4. 处理 isPre 和 preId 的关联逻辑
        Integer preId = null;
        String isPre = partnerDTO.getIsPre();
        if (isPre != null) {
            // 校验 isPre 只能是 "0" 或 "1"
            if (!"0".equals(isPre) && !"1".equals(isPre)) {
                return Result.error("是否有上级（isPre）必须为 '0' 或 '1'（0=无，1=有）");
            }
            // isPre="0" → preId 设为 0；isPre="1" → 校验 preId 有效
            if ("0".equals(isPre)) {
                preId = 0;
            } else {
                if (partnerDTO.getPreId() == null) {
                    return Result.error("isPre=1时，上级合伙人ID（preId）不能为空");
                }
                // 校验上级合伙人存在且未删除
                Integer parentCount = partnerDao.checkPartnerIdExists(partnerDTO.getPreId());
                if (parentCount == null || parentCount == 0) {
                    return Result.error("上级合伙人ID不存在或已删除");
                }
                preId = partnerDTO.getPreId();
            }
        }

        // 5. 构造更新条件（只更新当前合伙人+未删除）
        LambdaUpdateWrapper<Partner> updateWrapper = Wrappers.lambdaUpdate(Partner.class)
                .eq(Partner::getPartnerId, partnerDTO.getPartnerId())
                .eq(Partner::getDelflag, "0");

        // 6. 按需更新字段（非null才更新，忽略partnerName）
        if (StringUtils.hasText(partnerDTO.getAddress())) {
            updateWrapper.set(Partner::getAddress, partnerDTO.getAddress());
        }
        if (StringUtils.hasText(partnerDTO.getTel())) {
            updateWrapper.set(Partner::getTel, partnerDTO.getTel());
        }
        if (StringUtils.hasText(partnerDTO.getEmail())) {
            updateWrapper.set(Partner::getEmail, partnerDTO.getEmail());
        }
        if (preId != null) { // preId 由 isPre 逻辑推导，非null才更新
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
        // 7. 执行更新（BaseMapper 的 update 方法）
        int updateCount = partnerDao.update(updateWrapper);

        // 8. 返回结果（无字段变更时返回提示）
        return updateCount > 0 ? Result.success("合伙人信息修改成功") : Result.error("合伙人信息修改失败（无字段变更或数据已最新）");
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
        if(partnerCount == null || partnerCount == 0) {
            return Result.error("合伙人不存在或已被删除");
        }
        LambdaUpdateWrapper<Partner> deleteWrapper = Wrappers.lambdaUpdate(Partner.class)
                .eq(Partner::getPartnerId, partnerId)
                .eq(Partner::getDelflag, 0)
                .set(Partner::getDelflag, 1);
        int deleteCount = partnerDao.update(deleteWrapper);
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
        if (partnerDTO.getPartnerId() == null) {
            return Result.error("合伙人ID（partnerId）不能为空");
        }
        if (!StringUtils.hasText(partnerDTO.getStatus())) {
            return Result.error("审核状态（status）不能为空");
        }

        // 2. 校验合伙人是否存在（未删除）
        Integer partnerCount = partnerDao.checkPartnerIdExists(partnerDTO.getPartnerId());
        if (partnerCount == null || partnerCount == 0) {
            return Result.error("合伙人不存在或已删除，无法修改状态");
        }

        // 3. 校验status是否为有效字典值（从「审核组」字典表查询）
        List<String> validStatusKeys = partnerDao.selectValidAuditStatusKeys();
        if (CollectionUtils.isEmpty(validStatusKeys) || !validStatusKeys.contains(partnerDTO.getStatus())) {
            return Result.error("无效的审核状态！允许的值：" + String.join(",", validStatusKeys));
        }

        // 4. 执行状态更新（仅更新status字段，忽略其他参数）
        LambdaUpdateWrapper<Partner> updateWrapper = Wrappers.lambdaUpdate(Partner.class)
                .eq(Partner::getPartnerId, partnerDTO.getPartnerId())
                .eq(Partner::getDelflag, "0")
                .set(Partner::getStatus, partnerDTO.getStatus());

        int updateCount = partnerDao.update(updateWrapper);

        // 5. 返回结果
        return updateCount > 0 ? Result.success("合伙人审核状态修改成功") : Result.error("合伙人审核状态修改失败（数据已最新）");
    }
}
