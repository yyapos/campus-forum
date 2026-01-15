package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.MerchantDao;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.dto.PartnerIdNameDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.MerchantRate;
import com.shenkong.security.MerchantLogin;
import com.shenkong.service.MerchantService;
import com.shenkong.util.Result;
import com.shenkong.util.UploadUtil;
import com.shenkong.vo.MPVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MerchantServiceImpl implements MerchantService {

    @Autowired
    private MerchantDao merchantDao;
    @Autowired
    private UploadUtil uploadUtil;
    @Autowired
    private HttpServletRequest request;
    // 字典 ID 字段
    private Integer auditDictionaryId = null;

    /**
     * 辅助方法：获取审核组的 dictionaryId 并缓存
     */
    private Integer getAuditDictionaryId() {
        if (auditDictionaryId == null) {
            // 首次调用时查询数据库
            Integer dictId = merchantDao.getDictionaryIdByName("审核组");
            // 设置缓存值
            auditDictionaryId = (dictId != null) ? dictId : null;
        }
        return auditDictionaryId;
    }

    @Override
    public Result getMyinfo() {
        Merchant merchant = (Merchant) request.getAttribute("currentMerchant");
        if(Objects.isNull(merchant)){
            return Result.error("未登录或登录状态已过期");
        }
        Integer merchantId = merchant.getMerchantId();
        List<MPVO> personal = merchantDao.getPersonal(merchantId);
        return Result.success(personal);
    }

    /**
     * 添加商户审核
     * @param merchant 商户信息校验后存入的 “内存临时数据”	前端请求
     * @return 添加结果
     */
    @Override
    public Result<Integer> addReviewMerchant(Merchant merchant, MultipartFile logoFile, MultipartFile[] licenseFiles) {
        try {
            // 1. 处理 Logo 上传
            String logoPath = uploadUtil.uploadAvatar(logoFile);
            merchant.setLogo(logoPath);

            // 2. 处理多资质图上传 (关键修改点)
            if (licenseFiles != null && licenseFiles.length > 0) {
                List<String> imgPaths = new ArrayList<>();
                for (MultipartFile file : licenseFiles) {
                    if (file != null && !file.isEmpty()) {
                        imgPaths.add(uploadUtil.uploadAvatar(file));
                    }
                }
                // 将路径列表拼成逗号隔开的字符串
                merchant.setLicenseimgs(String.join(",", imgPaths));
            }
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败: " + e.getMessage());
        }

        // 3. 查重逻辑保持不变
        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Merchant::getMerchantName, merchant.getMerchantName())
                .eq(Merchant::getDelflag, "0")
                .and(wrapper -> wrapper.eq(Merchant::getStatus, "2").or().eq(Merchant::getStatus, "1"));

        if (merchantDao.selectCount(queryWrapper) > 0) {
            return Result.error("同名商户已存在，请更换名称");
        }

        // 4. 插入数据 (MyBatis Plus 会自动处理 note 和 licenseimgs)
        int row = merchantDao.insert(merchant);
        return row > 0 ? Result.success(row) : Result.error("添加商户审核失败");
    }

    /**
     * 获取审核商户列表
     * @return 商户列表
     */
    @Override
    @Transactional(readOnly = true)
    public IPage<MerchantDTO> getReviewMerchantList(Integer pageNum, Integer pageSize) {
        Page<Merchant> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Merchant::getDel, "0")
                .ne(Merchant::getStatus, "0");
        Page<Merchant> merchantPage = merchantDao.selectPage(page, queryWrapper);

        List<MerchantDTO> merchantDTOS = EntityToDTO(merchantPage.getRecords());

        Page<MerchantDTO> merchantDTOPage = new Page<>(pageNum, pageSize);
        BeanUtils.copyProperties(merchantPage, merchantDTOPage, "records");
        merchantDTOPage.setRecords(merchantDTOS);

        return merchantDTOPage;
    }

    /**
     * 实体转DTO(列表)
     * 一次性查询所有状态名，解决 Lambda 变量错误和N+1查询
     * @param merchants 实体列表
     * @return DTO列表
     */
    public List<MerchantDTO> EntityToDTO(List<Merchant> merchants){
        // 判断是否为空
        if (merchants == null || merchants.isEmpty()){
            return Collections.emptyList();
        }

        // 1. 获取 preId (使用缓存)
        Integer preId = getAuditDictionaryId();
        Map<String, String> statusMap = Collections.emptyMap();

        if (preId != null) {
            // 2. 【查询 1 次】获取该 preId 下的所有状态键值和名称
            List<Map<String, String>> statusList = merchantDao.getAllStatusNamesByPreId(preId);

            // 3. 将 List 转换为 Map<StatusKey (String), StatusName (String)> 进行内存映射
            statusMap = statusList.stream()
                    .collect(Collectors.toMap(
                            item -> String.valueOf(item.get("dkey")),
                            item -> String.valueOf(item.get("dictionaryName"))
                    ));
        }

        // 声明为 final 或有效 final，以在 Lambda 中使用
        final Map<String, String> finalStatusMap = statusMap;

        List<MerchantDTO> merchantDTOS = merchants.stream().map( merchant -> {
            MerchantDTO merchantDTO = new MerchantDTO();
            BeanUtils.copyProperties(merchant, merchantDTO);

            // 声明并赋值 statusKey (在 Lambda 内部使用局部变量)
            String statusKey = merchant.getStatus();

            // 内存查找状态名
            if (finalStatusMap.containsKey(statusKey)) {
                merchantDTO.setStatusName(finalStatusMap.get(statusKey));
            } else {
                merchantDTO.setStatusName("未知状态(" + statusKey + ")");
            }

            if(merchant.getPartnerId() != null){
                String partnerName = merchantDao.getPartnerName(merchant.getPartnerId());
                if (partnerName != null){
                    merchantDTO.setPartnerName(partnerName);
                }else{
                    merchantDTO.setPartnerName("合伙人信息不存在");
                }
            }else {
                merchantDTO.setPartnerName("未指定合伙人");
            }

            String area = merchant.getArea();
            if(area != null){
                String[] areas = area.split("\\|");
                if(areas.length == 3){
                    merchantDTO.setProvince(areas[0]);
                    merchantDTO.setCity(areas[1]);
                    merchantDTO.setDistrict(areas[2]);
                }else {
                    merchantDTO.setProvince("");
                    merchantDTO.setCity("");
                    merchantDTO.setDistrict("");
                }
                String areadto = area.replace("|", "");
                merchantDTO.setArea(areadto);
            }else {
                merchantDTO.setProvince("");
                merchantDTO.setCity("");
                merchantDTO.setDistrict("");
            }
            return merchantDTO;
        }).toList();

        return merchantDTOS;
    }

    /**
     * 实体转DTO(单个)
     * @param merchant
     * @return DTO列表
     */
    public MerchantDTO EntityToDTO(Merchant merchant){
        MerchantDTO merchantDTO = new MerchantDTO();
        BeanUtils.copyProperties(merchant, merchantDTO);

        Integer preId = getAuditDictionaryId();
        Map<String, String> statusMap = Collections.emptyMap();

        if (preId != null) {
            // 2. 【查询 1 次】获取该 preId 下的所有状态键值和名称
            List<Map<String, String>> statusList = merchantDao.getAllStatusNamesByPreId(preId);

            // 3. 转换为 Map
            statusMap = statusList.stream()
                    .collect(Collectors.toMap(
                            item -> String.valueOf(item.get("dkey")),
                            item -> String.valueOf(item.get("dictionaryName"))
                    ));
        }

        // 声明并赋值 statusKey
        String statusKey = merchant.getStatus();

        if (statusMap.containsKey(statusKey)) {
            merchantDTO.setStatusName(statusMap.get(statusKey));
        } else {
            merchantDTO.setStatusName("未知状态(" + statusKey + ")");
        }

        if(merchant.getPartnerId() != null){
            String partnerName = merchantDao.getPartnerName(merchant.getPartnerId());
            if (partnerName != null){
                merchantDTO.setPartnerName(partnerName);
            }else{
                merchantDTO.setPartnerName("合伙人信息不存在");
            }
        }else {
            merchantDTO.setPartnerName("未指定合伙人");
        }

        String area = merchant.getArea();
        if(area != null){
            String[] areas = area.split("\\|");
            if(areas.length == 3){
                merchantDTO.setProvince(areas[0]);
                merchantDTO.setCity(areas[1]);
                merchantDTO.setDistrict(areas[2]);
            }else {
                merchantDTO.setProvince("");
                merchantDTO.setCity("");
                merchantDTO.setDistrict("");
            }
            String areadto = area.replace("|", "");
            merchantDTO.setArea(areadto);
        }else {
            merchantDTO.setProvince("");
            merchantDTO.setCity("");
            merchantDTO.setDistrict("");
        }
        return merchantDTO;
    }


    /**
     * 获取单个商户信息
     * @param merchantId 商户ID
     * @return 商户信息
     */
    @Override
    public Result<MerchantDTO> getReviewMerchantInfo(Integer merchantId) {
        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Merchant::getMerchantId, merchantId)
                .eq(Merchant::getDel, "0");
        Merchant merchant = merchantDao.selectOne(queryWrapper);
        if (merchant != null) {
            MerchantDTO merchantDTO = EntityToDTO(merchant);
            return Result.success(merchantDTO);
        }
        return Result.error("商户审核不存在");
    }

    /**
     * 删除商户审核
     * @param merchantId 商户ID
     * @return 删除结果
     */
    @Override
    public Result<Integer> delReviewMerchant(Integer merchantId) {
        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getMerchantId, merchantId)
                .set(Merchant::getDel, "1");
        int row = merchantDao.update(null, updateWrapper);
        return row > 0 ? Result.success(row) : Result.error("删除商户审核失败");
    }

    /**
     * 商户审核通过
     * @param merchantId 商户ID
     * @return 审核结果
     */
    @Override
    @Transactional
    public Result<Integer> access(Integer merchantId) {
        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getMerchantId, merchantId)
                .set(Merchant::getStatus, "2");
        int row = merchantDao.update(null, updateWrapper);
        if(row > 0){
            MerchantRate merchantRate = new MerchantRate();
            merchantRate.setMerchantName(merchantDao.selectById(merchantId).getMerchantName());
            BigDecimal rateValue = merchantDao.getRateValue("商家");
            merchantRate.setCommissionRate(rateValue);
            merchantDao.addMerchantRate(merchantRate);
        }
        return row > 0 ? Result.success(row) : Result.error("设置商户审核状态失败");
    }

    /**
     * 商户审核未通过
     * @param merchantId 商户ID
     * @return 审核结果
     */
    @Override
    public Result<Integer> unAccess(Integer merchantId,String Note) {
        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getMerchantId, merchantId)
                .set(Merchant::getStatus, "3")
                .set(Merchant::getNote, Note);
        int row = merchantDao.update(null, updateWrapper);
        return row > 0 ? Result.success(row) : Result.error("设置商户审核状态失败");
    }

    /**
     * 商户待审核
     * @param merchantId 商户ID
     * @return 待审核结果
     */
    @Override
    public Result<Integer> waitAccess(Integer merchantId) {
        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getMerchantId, merchantId)
                .set(Merchant::getStatus, "1");
        int row = merchantDao.update(null, updateWrapper);
        return row > 0 ? Result.success(row) : Result.error("设置商户审核状态失败");
    }

    /**
     * 获取商户列表
     * @param pageNum 页码
     * @param pageSize 页大小
     * @param status 商户状态
     * @return 商户列表
     */
    @Override
    public IPage<MerchantDTO> getMerchantListByStatus(Integer pageNum, Integer pageSize, String status) {
        Page<Merchant> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Merchant::getStatus, status)
                .eq(Merchant::getDel, "0");
        Page<Merchant> merchantPage = merchantDao.selectPage(page, queryWrapper);

        List<MerchantDTO> merchantDTOS = EntityToDTO(merchantPage.getRecords());

        Page<MerchantDTO> merchantDTOPage = new Page<>(pageNum, pageSize);
        BeanUtils.copyProperties(merchantPage, merchantDTOPage, "records");
        merchantDTOPage.setRecords(merchantDTOS);
        return merchantDTOPage;
    }






    /**
     * 添加商户
     * @param merchant 商户信息
     * @return 添加结果
     */
    @Override
    @Transactional
    public Result<Integer> addMerchant(Merchant merchant, MultipartFile logoFile, MultipartFile[] licenseFiles) {
        try {
            // 1. 文件处理
            merchant.setLogo(uploadUtil.uploadAvatar(logoFile));

            // 2. 资质图处理
            if (licenseFiles != null && licenseFiles.length > 0) {
                List<String> paths = new ArrayList<>();
                for (MultipartFile file : licenseFiles) {
                    paths.add(uploadUtil.uploadAvatar(file));
                }
                merchant.setLicenseimgs(String.join(",", paths));
            }
        } catch (IOException e) {
            return Result.error("Logo上传失败");
        }

        // 3. 状态与查重逻辑
        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Merchant::getMerchantName, merchant.getMerchantName()).eq(Merchant::getDelflag, "0");
        if (merchantDao.selectCount(queryWrapper) > 0) {
            return Result.error("相同商户已存在");
        }

        merchant.setDel("1");
        merchant.setStatus("2"); // 直接设为审核通过

        int row = merchantDao.insert(merchant);

        // 4. 初始化分佣比例
        if(row > 0){
            MerchantRate merchantRate = new MerchantRate();
            merchantRate.setMerchantName(merchant.getMerchantName());
            merchantRate.setCommissionRate(merchantDao.getRateValue("商家"));
            merchantDao.addMerchantRate(merchantRate);
        }
        return row > 0 ? Result.success(row) : Result.error("添加商户失败");
    }

    /**
     * 获取商户列表
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 商户列表
     */
    @Override
    public IPage<MerchantDTO> getMerchantList(Integer pageNum, Integer pageSize) {
        Page<Merchant> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Merchant::getDelflag, "0")
                .eq(Merchant::getStatus, "2");
        Page<Merchant> merchantPage = merchantDao.selectPage(page, queryWrapper);

        List<MerchantDTO> merchantDTOS = EntityToDTO(merchantPage.getRecords());

        Page<MerchantDTO> merchantDTOPage = new Page<>(pageNum, pageSize);
        BeanUtils.copyProperties(merchantPage, merchantDTOPage, "records");
        merchantDTOPage.setRecords(merchantDTOS);

        return merchantDTOPage;
    }

    /**
     * 根据商户名获取商户列表
     * @param pageNum 页码
     * @param pageSize 页大小
     * @param merchantName 商户名称
     * @return 商户列表
     */
    @Override
    public IPage<MerchantDTO> getMerchantListByName(Integer pageNum, Integer pageSize, String merchantName) {
        Page<Merchant> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Merchant::getMerchantName, merchantName)
                .eq(Merchant::getDelflag, "0")
                .eq(Merchant::getStatus, "2");
        Page<Merchant> merchantPage = merchantDao.selectPage(page, queryWrapper);
        List<MerchantDTO> merchantDTOS = EntityToDTO(merchantPage.getRecords());
        Page<MerchantDTO> merchantDTOPage = new Page<>(pageNum, pageSize);
        BeanUtils.copyProperties(merchantPage, merchantDTOPage, "records");
        merchantDTOPage.setRecords(merchantDTOS);
        return merchantDTOPage;
    }

    /**
     * 获取单个商户信息
     * @param merchantId 商户ID
     * @return 商户信息
     */
    @Override
    public Result<MerchantDTO> getMerchantInfo(Integer merchantId) {
        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Merchant::getMerchantId, merchantId)
                .eq(Merchant::getDelflag, "0")
                .eq(Merchant::getStatus, "2");
        Merchant merchant = merchantDao.selectOne(queryWrapper);
        if (merchant != null) {
            MerchantDTO merchantDTO = EntityToDTO(merchant);
            return Result.success(merchantDTO);
        }
        return Result.error("商户不存在");
    }

    /**
     * 删除商家
     * @param merchantId 商家ID
     * @return 删除结果
     */
    @Override
    @Transactional
    public Result<Integer> delMerchant(Integer merchantId) {

        Merchant merchant = merchantDao.selectById(merchantId);
        if (merchant == null) {
            return Result.error("商户不存在");
        }
        String merchantName = merchant.getMerchantName();
        if (merchantName == null || merchantName.trim().isEmpty()){
            return Result.error("商户ID=" + merchantId + "的名称为空，无法删除对应的商家分佣");
        }

        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getMerchantId, merchantId)
                .set(Merchant::getDelflag, "1");
        int row = merchantDao.update(null, updateWrapper);
        if(row > 0){
            merchantDao.delMerchantRate(merchant.getMerchantName());
        }
        return row > 0 ? Result.success(row) : Result.error("删除商户失败");
    }

    /**
     * 修改商户信息（动态）
     * @param merchant 商户信息
     * @param logoFile 商家Logo
     * @param licenseFiles 商家资质文件数组 (新增)
     * @return 修改结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> updateMerchant(Merchant merchant, MultipartFile logoFile, MultipartFile[] licenseFiles) {
        if (merchant == null || merchant.getMerchantId() == null) {
            return Result.error("商户ID不能为空，无法修改");
        }

        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getMerchantId, merchant.getMerchantId());

        try {
            // 1. 处理单个 Logo 更新
            if (logoFile != null && !logoFile.isEmpty()) {
                String logoPath = uploadUtil.uploadAvatar(logoFile);
                updateWrapper.set(Merchant::getLogo, logoPath);
            }

            // 2. 处理多张资质图片更新 (新增逻辑)
            if (licenseFiles != null && licenseFiles.length > 0) {
                List<String> licensePaths = new ArrayList<>();
                for (MultipartFile file : licenseFiles) {
                    if (file != null && !file.isEmpty()) {
                        licensePaths.add(uploadUtil.uploadAvatar(file));
                    }
                }
                if (!licensePaths.isEmpty()) {
                    // 将多个路径用逗号拼接后存入数据库
                    updateWrapper.set(Merchant::getLicenseimgs, String.join(",", licensePaths));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败: " + e.getMessage());
        }



        // 原有基础字段动态更新逻辑
        if (merchant.getMerchantName() != null && !merchant.getMerchantName().trim().isEmpty()){
            updateWrapper.set(Merchant::getMerchantName, merchant.getMerchantName());
        }
        if (merchant.getTel() != null && !merchant.getTel().trim().isEmpty()){
            updateWrapper.set(Merchant::getTel, merchant.getTel());
        }
        if (merchant.getAddress() != null && !merchant.getAddress().trim().isEmpty()){
            updateWrapper.set(Merchant::getAddress, merchant.getAddress());
        }
        if (merchant.getPartnerId() != null){
            updateWrapper.set(Merchant::getPartnerId, merchant.getPartnerId());
        }
        if (merchant.getPaymentAccount() != null && !merchant.getPaymentAccount().trim().isEmpty()){
            updateWrapper.set(Merchant::getPaymentAccount, merchant.getPaymentAccount());
        }
        if (merchant.getArea() != null && !merchant.getArea().trim().isEmpty() && !merchant.getArea().equals("||")) {
            updateWrapper.set(Merchant::getArea, merchant.getArea());
        }
        if (merchant.getEmail() != null && !merchant.getEmail().trim().isEmpty()){
            updateWrapper.set(Merchant::getEmail, merchant.getEmail());
        }
        if (merchant.getPwd() != null && !merchant.getPwd().trim().isEmpty()){
            updateWrapper.set(Merchant::getPwd, merchant.getPwd());
        }
        if (merchant.getMinorderamount() != null){
            updateWrapper.set(Merchant::getMinorderamount, merchant.getMinorderamount());
        }
        if (merchant.getOpentime() != null) {
            updateWrapper.set(Merchant::getOpentime, merchant.getOpentime());
        }
        if (merchant.getClosetime() != null) {
            updateWrapper.set(Merchant::getClosetime, merchant.getClosetime());
        }
        if (merchant.getTotalincome() != null && merchant.getTotalincome().compareTo(BigDecimal.ZERO) >= 0){
            updateWrapper.set(Merchant::getTotalincome, merchant.getTotalincome());
        }
        if (merchant.getBusinessscope() != null && !merchant.getBusinessscope().trim().isEmpty()){
            updateWrapper.set(Merchant::getBusinessscope, merchant.getBusinessscope());
        }
        if (merchant.getManager() != null && !merchant.getManager().trim().isEmpty()){
            updateWrapper.set(Merchant::getManager, merchant.getManager());
        }
        if (merchant.getIsopen() != null && !merchant.getIsopen().trim().isEmpty()){
            updateWrapper.set(Merchant::getIsopen, merchant.getIsopen());
        }


        // 执行更新操作
        int row = merchantDao.update(null, updateWrapper);

        return row > 0 ? Result.success(row) : Result.error("修改商户失败");
    }

    /**
     * 获取合伙人id及姓名
     * @return 合伙人id及姓名
     */
    public List<PartnerIdNameDTO> getPartnerIdAndName() {
        return merchantDao.getPartnerIdAndName();
    }




    // 商家端

    /** 获取商家状态
     * @param tel 商家手机号
     * @return
     */
    @Override
    public Result<String> getMerchantStatus(String tel) {
        String merchantStatus = merchantDao.getAuditStatusByTel(tel);
        return merchantStatus != null ? Result.success(merchantStatus) : Result.error("获取商家状态失败");
    }


}