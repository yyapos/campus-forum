package com.shenkong.controller;

import com.shenkong.dto.RiderApplyDTO;
import com.shenkong.dto.RiderImageDTO;
import com.shenkong.dto.RiderUpdateDTO;
import com.shenkong.entity.Rider;
import com.shenkong.service.RiderUserService;
import com.shenkong.util.Result;
import com.shenkong.vo.PlatformVO;
import com.shenkong.vo.RiderInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/riderUser")
public class RiderUserController {
    @Autowired
    private RiderUserService riderUserService;

    //骑手登录接口
    @RequestMapping("/login")
    public Result<Rider> riderLogin(@RequestBody Map<String, Object> paramMap) {
        String tel = (String) paramMap.get("tel");
        String pwd = (String) paramMap.get("pwd");
        return riderUserService.riderLogin(tel, pwd);
    }
    //骑手注册接口
    @RequestMapping("/register")
    public Result<?> riderRegister(@RequestBody Map<String, Object> paramMap) {
        String tel = (String) paramMap.get("tel");
        String pwd = (String) paramMap.get("pwd");
        String confirmPwd = (String) paramMap.get("confirmPwd");
        return riderUserService.riderRegister(tel, pwd, confirmPwd);
    }
    //根据riderId查询骑手指定信息
    @RequestMapping("/getRiderInfoById")
    public Result<RiderInfoVO> getRiderInfoById(@RequestBody Map<String, Object> paramMap) {
        // 解析并校验riderId
        Integer riderId = null;
        try {
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
        } catch (Exception e) {
            return Result.error("骑手ID格式错误，必须为整数");
        }
        return riderUserService.getRiderInfoById(riderId);
    }
    //修改骑手信息
    @RequestMapping("/updateRiderInfo")
    public Result<?> updateRiderInfo(@ModelAttribute RiderUpdateDTO updateDTO) {
        return riderUserService.updateRiderInfo(updateDTO);
    }
    //根据riderId查询骑手余额
    @RequestMapping("/getRiderWithdrawalById")
    public Result<java.math.BigDecimal> getRiderWithdrawalById(@RequestBody Map<String, Object> paramMap) {
        Integer riderId = null;
        try {
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
        } catch (Exception e) {
            return Result.error("骑手ID格式错误，必须为整数");
        }
        return riderUserService.getRiderWithdrawalById(riderId);
    }
    //骑手提现申请接口
    @RequestMapping("/applyWithdrawal")
    public Result<?> applyWithdrawal(@RequestBody RiderApplyDTO applyDTO) {
        return riderUserService.applyWithdrawal(applyDTO);
    }
    //查询所有提现平台
    @RequestMapping("/getWithdrawalPlatforms")
    public Result<List<PlatformVO>> getWithdrawalPlatforms() {
        return riderUserService.getWithdrawalPlatforms();
    }
    //提现全部余额
    @RequestMapping("/applyAllWithdrawal")
    public Result<?> applyAllWithdrawal(@RequestBody Map<String, Object> paramMap) {
        Integer riderId = null;
        Integer platformId = null;
        try {
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
            platformId = Integer.parseInt(paramMap.get("platformId").toString());
        } catch (Exception e) {
            return Result.error("骑手ID/平台ID格式错误，必须为整数");
        }
        return riderUserService.applyAllWithdrawal(riderId, platformId);
    }
    //根据riderId查询订单数量
    @RequestMapping("/getRiderOrderCount")
    public Result<Integer> getRiderOrderCount(@RequestBody Map<String, Object> paramMap) {
        Integer riderId = null;
        try {
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
        } catch (Exception e) {
            return Result.error("骑手ID格式错误，必须为整数");
        }
        return riderUserService.getRiderOrderCount(riderId);
    }
    //申请成为骑手
    @RequestMapping("/uploadRiderIdCard")
    public Result<?> uploadRiderIdCard(@ModelAttribute RiderImageDTO imageDTO) {
        return riderUserService.uploadRiderIdCard(imageDTO);
    }
}