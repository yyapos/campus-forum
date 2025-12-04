package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.util.Result;

public interface MerchantService {

    /**
     * 添加审核商户商户
     * @param merchant 商户
     * @return 添加结果
     */
    Result<Integer> addReviewMerchant(Merchant merchant);

    /**
     * 获取审核商户列表
     * @return 商户信息
     */
    IPage<MerchantDTO> getReviewMerchantList(Integer pageNum, Integer pageSize);

    /**
     * 获取单个审核商户信息
     * @return 商户信息
     */
    MerchantDTO getReviewMerchantInfo(Integer merchantId);

    /**
     * 删除商户
     * @param merchantId 商户ID
     * @return 删除结果
     */
    Result<Integer> delReviewMerchant(Integer merchantId);

    /**
     * 商户审核通过
     * @param merchantId 商户ID
     * @return 审核结果
     */
    Result<Integer> access(Integer merchantId);
    /**
     * 商户审核不通过
     * @param merchantId 商户ID
     * @return 审核结果
     */
    Result<Integer> unAccess(Integer merchantId);

    /**
     * 商户待审核
     * @param merchantId 商户ID
     * @return 审核结果
     */
    Result<Integer> waitAccess(Integer merchantId);




    /**
     * 添加商户
     * @param merchant 商户信息
     * @return 添加结果
     */
    Result<Integer> addMerchant(Merchant merchant);

    /**
     * 获取商户列表
     * @return 商户列表
     */
    IPage<MerchantDTO> getMerchantList(Integer pageNum, Integer pageSize);

}
