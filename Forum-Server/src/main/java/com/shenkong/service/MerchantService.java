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
    Result<Integer> addMerchant(Merchant merchant);

    /**
     * 获取审核商户列表
     * @return 商户信息
     */
    IPage<MerchantDTO> getMerchantList(Integer pageNum, Integer pageSize);

    /**
     * 获取单个审核商户信息
     * @return 商户信息
     */
    MerchantDTO getMerchantInfo(Integer merchantId);



}
