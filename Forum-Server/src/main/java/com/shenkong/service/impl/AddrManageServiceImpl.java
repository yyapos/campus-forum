package com.shenkong.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.beust.ah.A;
import com.shenkong.dao.AddrManageDao;
import com.shenkong.dao.OrderUserDao;
import com.shenkong.dao.OutUserDao;
import com.shenkong.entity.OrderUserAddress;
import com.shenkong.service.AddrManageService;
import com.shenkong.util.Result;
import com.shenkong.vo.AddrVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.annotation.AccessType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author 写你的名字
 * @Date 2025/12/18 下午8:53 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Service
public class AddrManageServiceImpl extends ServiceImpl<AddrManageDao, OrderUserAddress> implements AddrManageService {

   @Autowired
   private AddrManageDao addrManageDao;
   @Autowired
   private OrderUserDao orderUserDao;
    @Override
    public Result<AddrVO> insertAddr(OrderUserAddress orderUserAddress) {
        Integer outUserId = orderUserAddress.getOutUserId();
        if(outUserId==null){
            return Result.error("请先登录");
        }
        String contactAddress = orderUserAddress.getContactAddress();
        if(contactAddress==null){
            return Result.error("请填写地址");
        }

        String contactName = orderUserAddress.getContactName();
        if(contactName==null){
            return Result.error("请填写姓名");
        }

        String contactTel = orderUserAddress.getContactTel();
        if(contactTel==null){
            return Result.error("请填写电话号");
        }

        String doorNumber = orderUserAddress.getDoorNumber();
        if(doorNumber==null){
            return Result.error("请填写详细地址");
        }


        int insert = addrManageDao.insert(orderUserAddress);
        if(insert<=0){
            return Result.error("地址保存失败，请联系服务员");
        }
        AddrVO addrVO = new AddrVO();
        BeanUtils.copyProperties(orderUserAddress,addrVO);
        return Result.success(addrVO);
    }

    @Override
    public Result deleteAddr(Integer addrId) {
        if(addrId==null){
            log.error("addrId参数为空");
            return Result.error("addrId为空请联系服务员");
        }
        OrderUserAddress byId = getById(addrId);
        byId.setDelflag("1");
        boolean b = updateById(byId);
        if(!b){
            return Result.error("逻辑删除失败，联系服务员");
        }
        Result result = new Result();
        result.setCode(200);
        result.setMsg("删除成功");
        return result;
    }

    @Override
    public Result updateAddr(Map<String, Object> paramMap) {
        Integer outUserId = (Integer) paramMap.get("outUserId");
        if(outUserId==null){
            log.error("outUserId参数为空");
            return Result.error("未登录");
        }
        Integer outUserAddressId = (Integer) paramMap.get("outUserAddressId");
        String contactAddress = (String) paramMap.get("contactAddress");
        String doorNumber = (String) paramMap.get("doorNumber");
        String contactName = (String) paramMap.get("contactName");
        String contactTel = (String) paramMap.get("contactTel");
        Integer isSave = (Integer) paramMap.get("isSave");
        if (outUserAddressId == null) {
            return Result.error("地址ID（outUserAddressId）不能为空");
        }
        if (isSave == null) {
            return Result.error("是否存入地址簿（isSave）不能为空");
        }
        OrderUserAddress originalAddress = orderUserDao.selectAddressDetailById(outUserAddressId);
        if (originalAddress == null) {
            return Result.error("地址ID（outUserAddressId=" + outUserAddressId + "）不存在");
        }
        OrderUserAddress modifiedAddress = new OrderUserAddress();
        // 覆盖前端传递的修改字段（传哪个改哪个）
        if (StringUtils.hasText(contactAddress)) {
            modifiedAddress.setContactAddress(contactAddress);
        }
        if (StringUtils.hasText(doorNumber)) {
            modifiedAddress.setDoorNumber(doorNumber);
        }
        if (StringUtils.hasText(contactName)) {
            modifiedAddress.setContactName(contactName);
        }
        if (StringUtils.hasText(contactTel)) {
            modifiedAddress.setContactTel(contactTel);
        }
        modifiedAddress.setOutUserId(outUserId);
        if (isSave == 0) {
            modifiedAddress.setOutUserAddressId(outUserAddressId);
            boolean b = updateById(modifiedAddress);
            if(!b){
                return Result.error("修改地址失败");
            }
        }else if (isSave==1){
            int insert = addrManageDao.insert(modifiedAddress);
            if(insert<=0) return Result.error("添加到地址簿失败");
            }else {
            return Result.error("isSava参数传入有误");
        }
        return Result.success(modifiedAddress);
        }
}
