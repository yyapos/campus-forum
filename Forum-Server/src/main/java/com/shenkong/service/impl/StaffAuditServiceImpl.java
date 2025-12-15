package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.shenkong.dao.StaffAuditDao;
import com.shenkong.dto.StaffAuditDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.StaffAudit;
import com.shenkong.service.StaffAuditService;
import com.shenkong.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StaffAuditServiceImpl implements StaffAuditService {

    @Autowired
    private StaffAuditDao staffAuditDao;

    /**
     * 添加服务人员审核信息
     *
     * @param staffAuditDTO 服务人员审核信息
     * @return
     */
    @Override
    public Result<?> addStaffAudit(StaffAuditDTO staffAuditDTO) {
        Integer outUserId = staffAuditDTO.getOutUserId();

        Integer i = this.staffAuditDao.selectOutUser(outUserId);
        if (i==2){
            return Result.error("该用户已经是服务人员");
        }

        StaffAudit staffAudit = new StaffAudit();
        BeanUtils.copyProperties(staffAuditDTO, staffAudit);
        int insert = this.staffAuditDao.insert(staffAudit);


        return Result.success(insert);
    }
    /**
     * 根据区域查询商户
     *
     * @param area 区域
     * @return
     */
    @Override
    public Result<List<Merchant>> selectMerchantByArea(String area) {
        List<Merchant> integers = this.staffAuditDao.selectMerchantByArea(area);
        return Result.success(integers);
    }
    /**
     * 获取所有服务人员审核信息
     *
     * @param pageNum  页码
     * @param pageSize 页大小
     * @return
     */
    @Override
    public Result<Map<String, Object>> getAllStaffAudit(Integer pageNum, Integer pageSize) {
        pageNum = pageNum == null ? 0 : pageNum;
        pageSize = pageSize == null ? 10 : pageSize;
        Long  i = this.staffAuditDao.selectCount();
        List<StaffAudit> staffAudits = this.staffAuditDao.selectAll(pageNum, pageSize);
        for (StaffAudit staffAudit : staffAudits){
            String name = this.staffAuditDao.getName(staffAudit.getMerchantId());
            staffAudit.setMerchantName(name);
        }
        HashMap<String,Object> map = new HashMap<>();
        map.put("total",i);
        map.put("staffAudits",staffAudits);
        return Result.success(map);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> updateStaffAudit(StaffAudit staffAudit){
        LambdaUpdateWrapper<StaffAudit> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(StringUtils.hasText(staffAudit.getStatus()),StaffAudit::getStatus,staffAudit.getStatus())
                .set(StringUtils.hasText(staffAudit.getDelflag()),StaffAudit::getDelflag,staffAudit.getDelflag())
                .eq(StaffAudit::getStaffauditId,staffAudit.getStaffauditId());
        if (staffAudit.getStatus().equals("2")){
//            String area = staffAudit.getArea();
            String paymentAccount = staffAudit.getPaymentAccount();
            Integer merchantId = staffAudit.getMerchantId();
            Integer outUserId = staffAudit.getOutUserId();
//            this.staffAuditDao.updateOutUser(area, paymentAccount, merchantId, outUserId);
        }
        int update = this.staffAuditDao.update(staffAudit, lambdaUpdateWrapper);
        return update > 0 ? Result.success(update) : Result.error("更新失败");
    }
}
