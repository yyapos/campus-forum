package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Rider;
import com.shenkong.service.RiderApplyService;
import com.shenkong.service.RiderService;
import com.shenkong.util.Result;
import com.shenkong.vo.RiderApplyVO;
import com.shenkong.vo.RiderListVO;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/rider")
public class RiderController {
    @Autowired
    private RiderService riderService;
    @Autowired
    private RiderApplyService riderApplyService;
    //查询骑手列表
    @RequestMapping("/getAllRider")
    public Result<IPage<RiderListVO>> getRiderWithBalancePage(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        return riderService.getRiderWithBalancePage(pageNum, pageSize);
    }
    //根据姓名/手机号查询骑手列表
    @RequestMapping("/getRiderByCondition")
    public Result<IPage<RiderListVO>> getRiderWithBalanceByCondition(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        String riderName = (String) paramMap.get("riderName");
        String tel = (String) paramMap.get("tel");
        return riderService.getRiderWithBalanceByCondition(riderName, tel, pageNum, pageSize);
    }
    //新增骑手
    @RequestMapping("/addRider")
    public Result<?> addRider(@RequestBody Rider rider) {
        return riderService.addRider(rider);
    }
    //查询审核通过（status=2）的骑手
    @RequestMapping("/getAllRiderPass")
    public Result<IPage<Rider>> getAuditPassedRiderPage(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        return riderService.getAuditPassedRiderPage(pageNum, pageSize);
    }
    //根据姓名/手机号查询审核通过（status=2）的骑手
    @RequestMapping("/getPassRiderByCondition")
    public Result<IPage<Rider>> getAuditPassedRiderByCondition(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        String riderName = (String) paramMap.get("riderName");
        String tel = (String) paramMap.get("tel");
        return riderService.getAuditPassedRiderByCondition(riderName, tel, pageNum, pageSize);
    }
    //修改骑手审核状态
    @RequestMapping("/updateRiderStatus")
    public Result<?> updateRiderStatus(@RequestBody Map<String, Object> paramMap) {
        Integer riderId = null;
        String status = "";
        String remark = "";
        try {
            riderId = paramMap.containsKey("riderId") ? Integer.parseInt(paramMap.get("riderId").toString()) : null;
            status = paramMap.getOrDefault("status", "").toString().trim();
            remark = paramMap.getOrDefault("remark", "").toString().trim();
        } catch (Exception e) {
            return Result.error("参数格式错误：riderId必须为整数，status/remark为字符串");
        }
        return riderService.updateRiderStatus(riderId, status, remark); // 传递remark参数
    }

    //查询骑手提现记录
    @RequestMapping("/getRiderApplyList")
    public Result<IPage<RiderApplyVO>> getRiderApplyList(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        return riderApplyService.getRiderApplyList(pageNum, pageSize);
    }

    //审批提现记录
    @RequestMapping("/auditApply")
    public Result<?> auditApply(@RequestBody Map<String, Object> paramMap) {
        return riderService.auditApply(paramMap);
    }
    //删除骑手接口
    @RequestMapping("/deleteRider")
    public Result<?> deleteRider(@RequestBody Map<String, Object> paramMap) {
        // 解析骑手ID参数
        Integer riderId = null;
        try {
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
        } catch (Exception e) {
            return Result.error("骑手ID格式错误，必须为整数");
        }
        return riderService.deleteRider(riderId);
    }
    //修改骑手信息
    @RequestMapping("/updateRiderInfo")
    public Result<?> updateRiderInfo(@RequestBody Rider rider) {
        return riderService.updateRiderInfo(rider);
    }
    //根据骑手姓名/手机号查询提现申请列表
    @RequestMapping("/getRiderApplyListByCondition")
    public Result<IPage<RiderApplyVO>> getRiderApplyListByCondition(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        String riderName = (String) paramMap.get("riderName");
        String tel = (String) paramMap.get("tel");
        return riderApplyService.getRiderApplyListByCondition(riderName, tel, pageNum, pageSize);
    }
    //根据骑手ID查询骑手详细信息
    @RequestMapping("/getRiderById")
    public Result<Rider> getRiderById(@RequestBody Map<String, Object> paramMap) {
        Integer riderId = null;
        try {
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
        } catch (Exception e) {
            return Result.error("骑手ID格式错误，必须为整数");
        }
        return riderService.getRiderById(riderId);
    }
}
