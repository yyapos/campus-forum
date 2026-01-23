package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.dto.PartnerIdNameDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.util.Result;
import com.shenkong.vo.MerchantHeaderVO;
import com.shenkong.vo.MerchantOrderStatsVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface MerchantService {

     Result getMyinfo()  ;

    /**
     * 添加审核商户商户
     * @param merchant 商户
     * @return 添加结果
     */
    Result<Integer> addReviewMerchant(Merchant merchant, MultipartFile logoFile,MultipartFile[] licenseFiles);

    /**
     * 获取审核商户列表
     * @return 商户信息
     */
    IPage<MerchantDTO> getReviewMerchantList(Integer pageNum, Integer pageSize);

    /**
     * 获取单个审核商户信息
     * @return 商户信息
     */
    Result<MerchantDTO> getReviewMerchantInfo(Integer merchantId);

    /**
     * 删除商户审核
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
    Result<Integer> unAccess(Integer merchantId,String Note);

    /**
     * 商户待审核
     * @param merchantId 商户ID
     * @return 审核结果
     */
    Result<Integer> waitAccess(Integer merchantId);

    /**
     * 获取各审核状态的商户列表
     * @return 商户信息列表
     */
    IPage<MerchantDTO> getMerchantListByStatus(Integer pageNum, Integer pageSize, String status);






    /**
     * 添加商户
     * @param merchant 商户信息
     * @return 添加结果
     */
    Result<Integer> addMerchant(Merchant merchant,MultipartFile logoFile,MultipartFile[] licenseFiles);

    /**
     * 获取商家列表
     * @return 商户列表
     */
    IPage<MerchantDTO> getMerchantList(Integer pageNum, Integer pageSize);

    /**
     * 根据商户名查询商家信息（模糊查询）
     * @param merchantName 商户名
     * @return 商户信息
     */
    IPage<MerchantDTO> getMerchantListByName(Integer pageNum, Integer pageSize, String merchantName);

    /**
     * 获取单个商家信息
     * @param merchantId 商户ID
     * @return 商家信息
     */
    Result<MerchantDTO> getMerchantInfo(Integer merchantId);

    /**
     * 删除商家
     * @param merchantId 商户ID
     * @return 删除结果
     */
    Result<Integer> delMerchant(Integer merchantId);

    /**
     * 商户信息修改
     * @param merchant 商户信息
     * @return 修改结果
     */
    Result<Integer> updateMerchant(Merchant merchant,MultipartFile logoFile,MultipartFile[] licenseFiles);

    /**
     * 获取合伙人id及姓名
     * @return 合伙人id及姓名
     */
    List<PartnerIdNameDTO> getPartnerIdAndName();




    // 商家端

    /**
     * 商家端：修改经营范围
     * 逻辑：接收前端选中的标签列表，转换为顿号“、”分隔的字符串存入数据库
     * @param merchantId 当前操作的商家ID
     * @param typeNames 前端选中的分类名称集合（包含系统分类和自定义私有分类）
     * @return 操作影响行数
     */
    Result<Integer> saveBusinessScope(Integer merchantId, List<String> typeNames);

    /**
     * 商家端：提交店铺认证信息（精简版）
     * 逻辑：根据手机号更新认证信息，上传资质图，状态改为 1 (待审核)
     */
    Result<Integer> submitMerchantAuth(MerchantDTO merchantDTO, MultipartFile[] licenseFiles);

    /**
     * 商家工作台：获取今日订单实时统计数据
     * @param merchantId 商家ID
     * @return 包含今日订单数、已支付、待支付、已完成的统计结果
     */
    Result<MerchantOrderStatsVO> getTodayOrderStats(Integer merchantId);
    /**
     * 获取商家已加入平台的天数
     * @param merchantId 商家ID
     * @return 天数
     */
    Result<Integer> getJoinDays(Integer merchantId);

    /**
     * 获取商家部分信息（用户端点进商家选购外卖的头部信息）
     * @param merchantId 商家ID
     * @return 商家部分信息
     */
    Result<MerchantHeaderVO> getMerchantHeaderInfo(Integer merchantId);
}
