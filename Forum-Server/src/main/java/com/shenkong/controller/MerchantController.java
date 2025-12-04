package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.service.MerchantService;
import com.shenkong.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/merchant")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    /**
     * 添加商户
     * @param merchantDTO 商户信息
     * @return 添加结果
     */
    @RequestMapping("/addMerchant")
    public Result<Integer> addMerchant(@RequestBody MerchantDTO merchantDTO) {
        String province = merchantDTO.getProvince().trim();
        String city = merchantDTO.getCity().trim();
        String district = merchantDTO.getDistrict().trim();
        String area = province + "|" + city + "|" + district;

        Merchant merchant = new Merchant();
        BeanUtils.copyProperties(merchantDTO, merchant);
        merchant.setArea(area);
        return merchantService.addMerchant(merchant);
    }

    /**
     * 获取商户列表
     * @return 商户列表
     */
    @RequestMapping("/getMerchantList")
    public Result<IPage<MerchantDTO>> getMerchantList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return Result.success(merchantService.getMerchantList(pageNum, pageSize));
    }

    /**
     * 获取审核的商户信息
     * @param merchantId 商户ID
     * @return 商户信息
     */
    @RequestMapping("/getMerchantInfo")
    public Result<MerchantDTO> getMerchantInfo(@RequestParam Integer merchantId) {
        return Result.success(merchantService.getMerchantInfo(merchantId));
    }



}
