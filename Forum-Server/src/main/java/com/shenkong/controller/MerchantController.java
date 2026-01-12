package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.dto.PartnerIdNameDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.service.MerchantService;
import com.shenkong.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/merchant")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    /**
     * 添加审核商户
     * @param merchantDTO 商户信息
     * @return 添加结果
     */
    @RequestMapping("/addReviewMerchant")
    public Result<Integer> addReviewMerchant(
            MerchantDTO merchantDTO,
            @RequestParam(value = "logoFile", required = false) MultipartFile logoFile,
            @RequestParam(value = "licenseFiles", required = false) MultipartFile[] licenseFiles// 接收文件
    ) {
        String province = (merchantDTO.getProvince() != null) ? merchantDTO.getProvince().trim() : "";
        String city = (merchantDTO.getCity() != null) ? merchantDTO.getCity().trim() : "";
        String district = (merchantDTO.getDistrict() != null) ? merchantDTO.getDistrict().trim() : "";
        String area = province + "|" + city + "|" + district;

        Merchant merchant = new Merchant();
        BeanUtils.copyProperties(merchantDTO, merchant);
        merchant.setArea(area);
        return merchantService.addReviewMerchant(merchant,logoFile,licenseFiles);
    }

    /**
     * 获取商户列表
     * @return 商户列表
     */
    @RequestMapping("/getReviewMerchantList")
    public Result<IPage<MerchantDTO>> getReviewMerchantList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return Result.success(merchantService.getReviewMerchantList(pageNum, pageSize));
    }

    /**
     * 获取审核的商户信息
     * @param merchantId 商户ID
     * @return 商户信息
     */
    @RequestMapping("/getReviewMerchantInfo")
    public Result<MerchantDTO> getReviewMerchantInfo(@RequestParam Integer merchantId) {
        return merchantService.getReviewMerchantInfo(merchantId);
    }

    /**
     * 删除商户
     * @param merchantId 商户ID
     * @return 删除结果
     */
    @RequestMapping("/delReviewMerchant")
    public Result<Integer> delReviewMerchant(@RequestParam Integer merchantId) {
        return merchantService.delReviewMerchant(merchantId);
    }

    /**
     * 商户审核通过
     * @param merchantId 商户ID
     * @return 审核结果
     */
    @RequestMapping("/access")
    public Result<Integer> access(@RequestParam Integer merchantId) {
        return merchantService.access(merchantId);
    }

    /**
     * 商户审核不通过
     * @param merchantId 商户ID
     * @return 审核结果
     */
    @RequestMapping("/unAccess")
    public Result<Integer> unAccess(@RequestParam Integer merchantId,
                                    @RequestParam String Note
                                ) {
        return merchantService.unAccess(merchantId,Note);
    }

    /**
     * 商户待审核
     * @param merchantId 商户ID
     * @return 待审核结果
     */
    @RequestMapping("/waitAccess")
    public Result<Integer> waitAccess(@RequestParam Integer merchantId) {
        return merchantService.waitAccess(merchantId);
    }

    /**
     * 获取不同审核状态的商户列表
     * @param pageNum 页码
     * @param pageSize 页大小
     * @param status 商户状态
     * @return 商户列表
     */
    @RequestMapping("/getMerchantListByStatus")
    public Result<IPage<MerchantDTO>> getMerchantListByStatus(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam String status){
        return Result.success(merchantService.getMerchantListByStatus(pageNum, pageSize, status));
    }




    /**
     * 添加商户
     * @param merchantDTO 商户信息
     * @return 添加结果
     */
    @RequestMapping("/addMerchant")
    public Result<Integer> addMerchant(
            MerchantDTO merchantDTO,
            @RequestParam(value = "logoFile", required = false) MultipartFile logoFile,
            @RequestParam(value = "licenseFiles", required = false) MultipartFile[] licenseFiles
    ) {
        String province = (merchantDTO.getProvince() != null) ? merchantDTO.getProvince().trim() : "";
        String city = (merchantDTO.getCity() != null) ? merchantDTO.getCity().trim() : "";
        String district = (merchantDTO.getDistrict() != null) ? merchantDTO.getDistrict().trim() : "";
        String area = province + "|" + city + "|" + district;

        Merchant merchant = new Merchant();
        BeanUtils.copyProperties(merchantDTO, merchant);
        merchant.setArea(area);
        return merchantService.addMerchant(merchant, logoFile,licenseFiles);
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
     * 根据商家名模糊获取商户列表
     * @return 商户列表
     */
    @RequestMapping("/getMerchantListByName")
    public Result<IPage<MerchantDTO>> getMerchantListByName(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam String merchantName
    ) {
        return Result.success(merchantService.getMerchantListByName(pageNum, pageSize, merchantName));
    }
    /**
     * 根据商家id获取商家信息
     * @param merchantId 商户ID
     * @return 商家信息
     */
    @RequestMapping("/getMerchantInfo")
    public Result<MerchantDTO> getMerchantInfo(@RequestParam Integer merchantId) {
        return merchantService.getMerchantInfo(merchantId);
    }
    /**
     * 删除商家
     * @param merchantId 商家ID
     * @return 删除结果
     */
    @RequestMapping("/delMerchant")
    public Result<Integer> delMerchant(@RequestParam Integer merchantId) {
        return merchantService.delMerchant(merchantId);
    }
    /**
     * 修改商家信息
     * @param merchantDTO 商家信息
     * @return 修改结果
     */
    @RequestMapping("/updateMerchant")
    public Result<Integer> updateMerchant(
            MerchantDTO merchantDTO,
            @RequestParam(value = "logoFile", required = false) MultipartFile logoFile,
            @RequestParam(value = "licenseFiles", required = false) MultipartFile[] licenseFiles
    ) {
        String province = (merchantDTO.getProvince() != null) ? merchantDTO.getProvince().trim() : "";
        String city = (merchantDTO.getCity() != null) ? merchantDTO.getCity().trim() : "";
        String district = (merchantDTO.getDistrict() != null) ? merchantDTO.getDistrict().trim() : "";
        String area = province + "|" + city + "|" + district;

        Merchant merchant = new Merchant();
        BeanUtils.copyProperties(merchantDTO, merchant);
        merchant.setArea(area);
        return merchantService.updateMerchant(merchant, logoFile,licenseFiles);
    }

    /**
     * 获取商户的partnerId和partnerName
     * @return 商户的partnerId和partnerName
     */
    @RequestMapping("/getPartnerIdAndName")
    public Result<List<PartnerIdNameDTO>> getPartnerIdAndName() {
        return Result.success(merchantService.getPartnerIdAndName());
    }







    // 商家端
    @RequestMapping("/getMerchantStatus")
    public Result<String> getMerchantStatus(String tel) {
        return merchantService.getMerchantStatus(tel);
    }
}
