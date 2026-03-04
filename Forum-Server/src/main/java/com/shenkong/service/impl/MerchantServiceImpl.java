package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.MerchantDao;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.dto.PartnerIdNameDTO;
import com.shenkong.dto.RiderRuleDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.MerchantRate;
import com.shenkong.security.MerchantLogin;
import com.shenkong.service.MerchantService;
import com.shenkong.util.DistanceAndTime;
import com.shenkong.util.RedisUtil;
import com.shenkong.util.Result;
import com.shenkong.util.UploadUtil;
import com.shenkong.vo.MPVO;
import com.shenkong.vo.MerchantHeaderVO;
import com.shenkong.vo.MerchantOrderStatsVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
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
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private DistanceAndTime distanceAndTime;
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
                .ne(Merchant::getStatus, "0")
                .orderByAsc(Merchant::getStatus);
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

        if (merchant.getBusinessScopeList() != null && !merchant.getBusinessScopeList().isEmpty()) {
            // 将 List 转换为 顿号分隔的字符串
            String scopeString = String.join("、", merchant.getBusinessScopeList());
            merchant.setBusinessscope(scopeString);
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
    @Transactional(rollbackFor = Exception.class)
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
        // 1. 基础校验：必须确保商户 ID 存在
        if (merchant == null || merchant.getMerchantId() == null) {
            return Result.error("商户ID不能为空，无法修改");
        }
        Integer currentMerchantId = merchant.getMerchantId();

        // ============ 精准的 名称+手机号 唯一性校验 ============
        LambdaQueryWrapper<Merchant> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(Merchant::getDelflag, "0").ne(Merchant::getMerchantId, currentMerchantId);

        if (merchant.getMerchantName() != null && !merchant.getMerchantName().trim().isEmpty()) {
            checkWrapper.clear();
            checkWrapper.eq(Merchant::getDelflag, "0")
                    .eq(Merchant::getMerchantName, merchant.getMerchantName().trim())
                    .ne(Merchant::getMerchantId, currentMerchantId);
            if (merchantDao.selectCount(checkWrapper) > 0) {
                return Result.error("修改失败：店铺名称已被其他商家使用");
            }
        }

        if (merchant.getTel() != null && !merchant.getTel().trim().isEmpty()) {
            checkWrapper.clear();
            checkWrapper.eq(Merchant::getDelflag, "0")
                    .eq(Merchant::getTel, merchant.getTel().trim())
                    .ne(Merchant::getMerchantId, currentMerchantId);
            if (merchantDao.selectCount(checkWrapper) > 0) {
                return Result.error("修改失败：手机号已被其他商家使用");
            }
        }

        // 2. 构造更新构造器 (LambdaUpdateWrapper 确保字段显式出现在 SQL 中)
        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getMerchantId, currentMerchantId);

        try {
            // --- 处理 Logo 更新 ---
            if (logoFile != null && !logoFile.isEmpty()) {
                String logoPath = uploadUtil.uploadAvatar(logoFile);
                updateWrapper.set(Merchant::getLogo, logoPath);
            }

            if (licenseFiles != null && licenseFiles.length > 0) {
                List<String> newPaths = new ArrayList<>();
                for (MultipartFile file : licenseFiles) {
                    if (file != null && !file.isEmpty()) {
                        newPaths.add(uploadUtil.uploadAvatar(file));
                    }
                }
                if (!newPaths.isEmpty()) {
                    String finalImgs = String.join(",", newPaths); // 仅保留新上传的图片路径

                    updateWrapper.set(Merchant::getLicenseimgs, finalImgs);
                }
            }
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }

        // 3. 处理经营范围：确保文字用顿号，ID 列表强同步
        if (merchant.getBusinessScopeList() != null && !merchant.getBusinessScopeList().isEmpty()) {
            // A. 关键步骤：去除每个名称前后的空格。解决数据库 IN 查询匹配不全的问题
            List<String> cleanNames = merchant.getBusinessScopeList().stream()
                    .filter(name -> name != null && !name.trim().isEmpty())
                    .map(String::trim) // 核心：去除潜在空格，确保匹配 Navicat 中的运行结果
                    .collect(Collectors.toList());

            // B. 更新文字展示字段 (使用顿号隔开)
            String scopeString = String.join("、", cleanNames);
            updateWrapper.set(Merchant::getBusinessscope, scopeString);

            // C. 同步更新 ID 逻辑字段 (调用 selectGoodstypeIdsByNames)
            // 该逻辑与你 saveBusinessScope 中验证成功的代码完全一致
            String scopeIds = merchantDao.selectGoodstypeIdsByNames(cleanNames);
            updateWrapper.set(Merchant::getBusinessScopeIds, scopeIds != null ? scopeIds : "");
        }
        else if (merchant.getBusinessscope() != null && !merchant.getBusinessscope().trim().isEmpty()){
            updateWrapper.set(Merchant::getBusinessscope, merchant.getBusinessscope());
        }

        // 4. 其他基础字段动态更新逻辑
        if (merchant.getMerchantName() != null && !merchant.getMerchantName().trim().isEmpty()){
            updateWrapper.set(Merchant::getMerchantName, merchant.getMerchantName());
            int i = merchantDao.updateMerchantName(merchant.getMerchantName(),currentMerchantId);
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
        if (merchant.getArea() != null && !merchant.getArea().trim().isEmpty() && !"||".equals(merchant.getArea())) {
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
        if(merchant.getTotalincome() != null){
            updateWrapper.set(Merchant::getTotalincome, merchant.getTotalincome());
        }
        if (merchant.getIsopen() != null && !merchant.getIsopen().trim().isEmpty()){
            updateWrapper.set(Merchant::getIsopen, merchant.getIsopen());
        }

        // 5. 执行更新
        int row = merchantDao.update(null, updateWrapper);
        return row > 0 ? Result.success(row) : Result.error("修改商户资料失败");
    }

    /**
     * 获取合伙人id及姓名
     * @return 合伙人id及姓名
     */
    public List<PartnerIdNameDTO> getPartnerIdAndName() {
        return merchantDao.getPartnerIdAndName();
    }




    // 商家端

    /**
     * 商家端：保存经营范围实现
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> saveBusinessScope(Integer merchantId, List<String> typeNames) {
        if (merchantId == null) {
            return Result.error("商家ID不能为空");
        }

        // 1. 拼接文字展示字段
        String scopeNames = (typeNames != null && !typeNames.isEmpty())
                ? String.join("、", typeNames) : "";

        // 2. 调用 MerchantDao 跨表转换 ID
        String scopeIds = "";
        if (typeNames != null && !typeNames.isEmpty()) {
            scopeIds = merchantDao.selectGoodstypeIdsByNames(typeNames);
        }

        // 3. 执行更新：确保数据库中有 businessScopeIds 字段
        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getMerchantId, merchantId)
                .set(Merchant::getBusinessscope, scopeNames)
                .set(Merchant::getBusinessScopeIds, scopeIds);

        int row = merchantDao.update(null, updateWrapper);
        return row > 0 ? Result.success(row) : Result.error("保存经营范围失败");
    }

    /**
     * 商家端：提交店铺认证实现
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> submitMerchantAuth(MerchantDTO merchantDTO, MultipartFile[] licenseFiles) {
        // 1. 基础校验：必须提供联系方式（手机号）定位账号
        if (merchantDTO.getTel() == null || merchantDTO.getTel().trim().isEmpty()) {
            return Result.error("联系方式不能为空");
        }

        // 2. 处理多张营业资质图片上传
        if (licenseFiles != null && licenseFiles.length > 0) {
            try {
                List<String> paths = new ArrayList<>();
                for (MultipartFile file : licenseFiles) {
                    if (file != null && !file.isEmpty()) {
                        paths.add(uploadUtil.uploadAvatar(file)); // 使用工具类上传
                    }
                }
                // 建议统一使用逗号分隔，方便数据库解析
                merchantDTO.setLicenseimgs(String.join(",", paths));
            } catch (IOException e) {
                return Result.error("资质图上传失败: " + e.getMessage());
            }
        }

        // 3. 构建更新条件：按手机号匹配记录
        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getTel, merchantDTO.getTel());

        // --- 核心优化点：参考 updateMerchant 处理经营范围 ---
        if (merchantDTO.getBusinessScopeList() != null && !merchantDTO.getBusinessScopeList().isEmpty()) {
            // A. 名称清洗：去除空格，确保匹配精准度
            List<String> cleanNames = merchantDTO.getBusinessScopeList().stream()
                    .filter(name -> name != null && !name.trim().isEmpty())
                    .map(String::trim)
                    .collect(Collectors.toList());

            // B. 文字展示字段：使用顿号分隔
            String scopeString = String.join("、", cleanNames);
            updateWrapper.set(Merchant::getBusinessscope, scopeString);

            // C. ID 强同步：调用 Dao 转换 ID 字符串
            String scopeIds = merchantDao.selectGoodstypeIdsByNames(cleanNames);
            updateWrapper.set(Merchant::getBusinessScopeIds, scopeIds != null ? scopeIds : "");
        }
        // 兜底逻辑：如果没有 List，尝试使用原始字符串字段
        else if (merchantDTO.getBusinessscope() != null && !merchantDTO.getBusinessscope().trim().isEmpty()) {
            updateWrapper.set(Merchant::getBusinessscope, merchantDTO.getBusinessscope());
        }

        // 4. 设置其他更新字段
        updateWrapper.set(Merchant::getMerchantName, merchantDTO.getMerchantName()) // 商家名
                .set(Merchant::getPartnerId, merchantDTO.getPartnerId())       // 合伙人
                .set(Merchant::getPaymentAccount, merchantDTO.getPaymentAccount()) // 打款账户
                .set(Merchant::getEmail, merchantDTO.getEmail())               // 邮箱
                .set(merchantDTO.getLicenseimgs() != null, Merchant::getLicenseimgs, merchantDTO.getLicenseimgs()) // 营业资质
                .set(Merchant::getStatus, "1") // 状态设为待审核
                .set(Merchant::getDel, "0")   // 确保审核可见
                .set(Merchant::getArea, merchantDTO.getArea())         // 存储结果如 "河北省|石家庄市|裕华区"
                .set(Merchant::getAddress, merchantDTO.getAddress());

        // 5. 执行更新
        int row = merchantDao.update(null, updateWrapper);
        int i = merchantDao.updateMerName(merchantDTO.getMerchantName(),merchantDTO.getTel());

        return row > 0 ? Result.success(row) : Result.error("提交失败，未找到对应手机号的商家");
    }

    /**
     * 获取今日订单统计实现
     */
    @Override
    public Result<MerchantOrderStatsVO> getTodayOrderStats(Integer merchantId) {
        // 1. 基础校验
        if (merchantId == null) {
            return Result.error("商家ID不能为空");
        }

        // 2. 调用 Dao 层执行聚合查询
        MerchantOrderStatsVO stats = merchantDao.getTodayOrderStats(merchantId);

        // 3. 容错处理：如果今天没有订单，SQL 可能返回 null 或部分字段为 null
        // 确保返回给前端的对象不为 null，且数值默认为 0
        if (stats == null) {
            stats = MerchantOrderStatsVO.builder()
                    .todayOrderCount(0)
                    .paidOrderCount(0)
                    .pendingPayCount(0)
                    .completedOrderCount(0)
                    .build();
        }

        return Result.success(stats);
    }

    /**
     * 获取商家加入天数实现
     */
    @Override
    public Result<Integer> getJoinDays(Integer merchantId) {
        if (merchantId == null) {
            return Result.error("商家ID不能为空");
        }

        // 1. 查询商家信息（利用 MyBatis-Plus 默认的 selectById）
        Merchant merchant = merchantDao.selectById(merchantId);

        if (merchant == null || merchant.getCreateTime() == null) {
            // 如果没有记录或没有时间，默认返回 1 天（即加入当天）
            return Result.success(1);
        }

        // 2. 将 LocalDateTime 转换为 LocalDate（只关注日期部分，忽略时分秒）
        LocalDate joinDate = merchant.getCreateTime().toLocalDate();
        LocalDate today = LocalDate.now();

        // 3. 计算日期差
        // ChronoUnit.DAYS.between(A, B) 计算的是 A 到 B 过了多少天
        // 界面展示通常包含加入当天，所以结果需要 +1
        long days = java.time.temporal.ChronoUnit.DAYS.between(joinDate, today) + 1;

        return Result.success((int) days);
    }

    /**
     * 获取商家头部信息实现
     */
    @Override
    public Result<MerchantHeaderVO> getMerchantHeaderInfo(Integer merchantId) {
        if (merchantId == null) {
            return Result.error("商家ID不能为空");
        }
        MerchantHeaderVO merchantHeaderVO = merchantDao.getMerchantHeaderInfo(merchantId);
        if (merchantHeaderVO == null) {
            return Result.error("商家信息不存在");
        }
        BigDecimal fee = new BigDecimal("2.00");
        merchantHeaderVO.setFee(fee);

        // 判断是否真的营业
        String isOpen = merchantHeaderVO.getIsopen();
        if (!"1".equals(isOpen)) {
            // 不是营业状态，直接不营业
            merchantHeaderVO.setIsopen("0");
        } else {
            // 是营业状态，判断是否在营业时间内
            Merchant businessHours = merchantDao.getMerchantBusinessHours(merchantId);
            if (businessHours != null && businessHours.getOpentime() != null && businessHours.getClosetime() != null) {
                LocalTime nowTime = LocalTime.now();
                LocalTime openTime = businessHours.getOpentime();
                LocalTime closeTime = businessHours.getClosetime();
                if (nowTime.isBefore(openTime) || nowTime.isAfter(closeTime)) {
                    // 不在营业时间内，不营业
                    merchantHeaderVO.setIsopen("0");
                }
                // 否则在营业时间内，保持营业状态
            }
        }

        return Result.success(merchantHeaderVO);
    }

    private BigDecimal getCachedDeliveryFee(Integer merchantId, Integer addressId, String merchantAddr, String userAddr) {
        // 1. 生成基于地址组合的唯一缓存Key
        String addrHash = Integer.toHexString((merchantAddr + userAddr).hashCode());
        String cacheKey = "DELIVERY_FEE_CACHE:" + merchantId + ":" + addressId + ":" + addrHash;

        // 2. 命中缓存直接返回
        Object cached = redisUtil.getValue(cacheKey);
        if (cached != null) {
            return new BigDecimal(cached.toString());
        }

        // 3. 缓存未命中则实时计算
        BigDecimal fee = getCalculateDeliveryFee(merchantAddr, userAddr);

        // 4. 将结果存入缓存 (24小时)
        redisUtil.setValueEx(cacheKey, fee.toString(), 86400);
        return fee;
    }

    private BigDecimal getCalculateDeliveryFee(String merchantAddress, String userAddress) {
        if (merchantAddress == null || userAddress == null) return new BigDecimal("2.00");

        try {
            // 1. 获取计费规则
            RiderRuleDTO rule = merchantDao.selectRiderRule();
            BigDecimal perKmFee = (rule != null && rule.getPerKmFee() != null)
                    ? new BigDecimal(rule.getPerKmFee().toString()) : new BigDecimal("1.5");
            BigDecimal dayFee = (rule != null && rule.getDayFee() != null)
                    ? new BigDecimal(rule.getDayFee().toString()) : new BigDecimal("1.0");
            BigDecimal nightFee = (rule != null && rule.getNightFee() != null)
                    ? new BigDecimal(rule.getNightFee().toString()) : new BigDecimal("3.0");

            // 2. 调用高德地图接口
            Map<String, String> res = distanceAndTime.generateOrderId(merchantAddress, userAddress);
            String distStr = res.get("totalDistance");

            if (distStr == null || "0米".equals(distStr)) return new BigDecimal("2.00");

            // 3. 解析公里数
            // 建议增加对“公里”单位的兼容性处理
            String numericDist = distStr.replace("米", "").replace("公里", "").trim();
            BigDecimal rawDistance = new BigDecimal(numericDist);
            BigDecimal distanceKm = distStr.contains("公里") ? rawDistance : rawDistance.divide(new BigDecimal("1000"), 4, RoundingMode.HALF_UP);

            // 4. 【核心输出】计算路程费
            BigDecimal baseDistanceFee = distanceKm.multiply(perKmFee).setScale(2, RoundingMode.HALF_UP);

            // 5. 【核心输出】判断时段费
            java.time.LocalTime now = java.time.LocalTime.now();
            boolean isDayTime = now.isAfter(java.time.LocalTime.of(8, 0)) && now.isBefore(java.time.LocalTime.of(20, 0));
            BigDecimal extraTimeFee = isDayTime ? dayFee : nightFee;
            String timeLabel = isDayTime ? "日间" : "夜间";

            return baseDistanceFee.add(extraTimeFee).setScale(2, RoundingMode.HALF_UP);

        } catch (Exception e) {
            return new BigDecimal("2.00");
        }
    }

}