package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.MerchantDao;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.service.MerchantService;
import com.shenkong.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Service
public class MerchantServiceImpl implements MerchantService {

    @Autowired
    private MerchantDao merchantDao;

    /**
     * 添加商户审核
     * @param merchant 商户信息
     * @return 添加结果
     */
    @Override
    public Result<Integer> addReviewMerchant(Merchant merchant) {

        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        // 验证列表中是否有相同的用户
        queryWrapper.eq(Merchant::getMerchantName, merchant.getMerchantName())
                .eq(Merchant::getTel, merchant.getTel())
                .eq(Merchant::getArea, merchant.getArea())
                .eq(Merchant::getPaymentAccount, merchant.getPaymentAccount())
                .eq(Merchant::getAddress, merchant.getAddress())
                .eq(Merchant::getDelflag, "0")
                .eq(Merchant::getDel, "0")
                .eq(Merchant::getStatus, "1");
        if (merchantDao.selectCount(queryWrapper) > 0) {
            return Result.error("相同商户已存在，请更换商户申请");
        }

        int row = merchantDao.insert(merchant);
        return row > 0 ? Result.success(row) : Result.error("添加商户审核失败");
    }

    /**
     * 获取审核商户列表
     * @return 商户列表
     */
    @Override
    public IPage<MerchantDTO> getReviewMerchantList(Integer pageNum, Integer pageSize) {
        Page<Merchant> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Merchant::getDel, "0");
        Page<Merchant> merchantPage = merchantDao.selectPage(page, queryWrapper);

        List<MerchantDTO> merchantDTOS = EntityToDTO(merchantPage.getRecords());

        Page<MerchantDTO> merchantDTOPage = new Page<>(pageNum, pageSize);
        BeanUtils.copyProperties(merchantPage, merchantDTOPage, "records");
        merchantDTOPage.setRecords(merchantDTOS);

        return merchantDTOPage;
    }

    /**
     * 实体转DTO(列表)
     * @param merchants 实体列表
     * @return DTO列表
     */
    public List<MerchantDTO> EntityToDTO(List<Merchant> merchants){
        // 判断是否为空
        if (merchants == null || merchants.isEmpty()){
            return Collections.emptyList();
        }

        List<MerchantDTO> merchantDTOS = merchants.stream().map( merchant -> {
            MerchantDTO merchantDTO = new MerchantDTO();
            BeanUtils.copyProperties(merchant, merchantDTO);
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
    public MerchantDTO getReviewMerchantInfo(Integer merchantId) {
        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Merchant::getMerchantId, merchantId)
                .eq(Merchant::getDel, "0");
        Merchant merchant = merchantDao.selectOne(queryWrapper);
        if (merchant != null) {
            return EntityToDTO(merchant);
        }
        return null;
    }

    /**
     * 删除商户
     * @param merchantId 商户ID
     * @return 删除结果
     */
    @Override
    public Result<Integer> delReviewMerchant(Integer merchantId) {
        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getMerchantId, merchantId)
                .set(Merchant::getDel, "1");
        int row = merchantDao.update(null, updateWrapper);
        return row > 0 ? Result.success(row) : Result.error("删除商户失败");
    }

    /**
     * 商户审核通过
     * @param merchantId 商户ID
     * @return 审核结果
     */
    @Override
    public Result<Integer> access(Integer merchantId) {
        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getMerchantId, merchantId)
                .set(Merchant::getStatus, "1");
        int row = merchantDao.update(null, updateWrapper);
        return row > 0 ? Result.success(row) : Result.error("设置商户审核状态失败");
    }

    /**
     * 商户审核未通过
     * @param merchantId 商户ID
     * @return 审核结果
     */
    @Override
    public Result<Integer> unAccess(Integer merchantId) {
        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getMerchantId, merchantId)
                .set(Merchant::getStatus, "2");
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
                .set(Merchant::getStatus, "0");
        int row = merchantDao.update(null, updateWrapper);
        return row > 0 ? Result.success(row) : Result.error("设置商户审核状态失败");
    }


    /**
     * 添加商户
     * @param merchant 商户信息
     * @return 添加结果
     */
    @Override
    public Result<Integer> addMerchant(Merchant merchant) {
        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        // 验证列表中是否有相同的商户
        queryWrapper.eq(Merchant::getMerchantName, merchant.getMerchantName())
                .eq(Merchant::getTel, merchant.getTel())
                .eq(Merchant::getArea, merchant.getArea())
                .eq(Merchant::getPaymentAccount, merchant.getPaymentAccount())
                .eq(Merchant::getAddress, merchant.getAddress())
                .eq(Merchant::getDelflag, "0")
                .eq(Merchant::getStatus, "1");
        if (merchantDao.selectCount(queryWrapper) > 0) {
            return Result.error("相同商户已存在，请更换商户申请");
        }
        merchant.setDel("1");
        merchant.setStatus("1");
        int row = merchantDao.insert(merchant);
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
                .eq(Merchant::getStatus, "1");
        Page<Merchant> merchantPage = merchantDao.selectPage(page, queryWrapper);

        List<MerchantDTO> merchantDTOS = EntityToDTO(merchantPage.getRecords());

        Page<MerchantDTO> merchantDTOPage = new Page<>(pageNum, pageSize);
        BeanUtils.copyProperties(merchantPage, merchantDTOPage, "records");
        merchantDTOPage.setRecords(merchantDTOS);

        return merchantDTOPage;
    }


}
