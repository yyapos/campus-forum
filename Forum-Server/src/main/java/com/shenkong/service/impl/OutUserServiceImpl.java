package com.shenkong.service.impl;

import com.shenkong.vo.PageResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.OutUserDao;
import com.shenkong.dto.OutUserDTO;
import com.shenkong.entity.Outuser;
import com.shenkong.service.OutUserService;
import com.shenkong.util.Result;
import com.shenkong.vo.OutuserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2025/12/8 下午2:08 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Service
public class OutUserServiceImpl extends ServiceImpl<OutUserDao, Outuser> implements OutUserService {
    @Autowired
    private  OutUserDao outUserDao;
    @Override
    public Result<PageResult<OutuserVO>> getList(Integer pageIndex, Integer pageSize) {
        try {
            // 1. 参数校验（避免非法页码/页大小）
            pageIndex = Math.max(pageIndex, 1);
            pageSize = Math.max(pageSize, 1);

            // 2. 手动计算分页偏移量（核心：(页码-1)*页大小）
            Integer start = (pageIndex - 1) * pageSize;

            // 3. 手动查询分页数据（返回VO，脱离MP分页）
            List<OutuserVO> voList = outUserDao.getOutUserListByPage(start, pageSize);

            // 4. 手动查询总条数（避免MP的count bug）
            Long total = outUserDao.getOutUserTotalCount();

            // 5. 封装通用分页结果
            PageResult<OutuserVO> pageResult = PageResult.build(pageIndex, pageSize, total, voList);

            // 6. 返回结果
            return Result.success(pageResult);
        } catch (Exception e) {
            log.error("多表分页查询外部用户失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @Override
    public Result<PageResult<OutuserVO>> queryOutUser( OutUserDTO outuser) {
        try {
            Integer pageIndex = outuser.getPageIndex();
            Integer pageSize = outuser.getPageSize();
            String outNameUser = outuser.getOutUserName();
            String tel = outuser.getTel();
            Integer start = (pageIndex - 1)* pageSize;
            List<OutuserVO> voList = outUserDao.queryOutUser(start,pageSize,outNameUser,tel);
            Long total = outUserDao.queryOutUserCount(outNameUser, tel);
            PageResult<OutuserVO> pageResult = PageResult.build(pageIndex,pageSize,total,voList);
            return Result.success(pageResult);
        }catch (Exception e){
            log.error("根据模糊关键词查询失败");
            return Result.error("查询失败"+ e.getMessage());
        }
    }

    @Override
    public Result updateOutuser(Outuser outuser) {
        if (outuser == null) {
            throw new IllegalArgumentException("入参Outuser不能为空");
        }
        if(outuser.getOutUserId()==null){
            throw new IllegalArgumentException("用户id不存在，用户id为空");
        }
        Outuser outuser1 = getById(outuser.getOutUserId());
        if (outuser1 == null) {
            throw new IllegalArgumentException("用户不存在，无法执行拉黑操作");
        }
        if ("1".equals(outuser1.getIsBlack())){
            throw new IllegalArgumentException("用户已被拉黑，请勿重复操作");
        }else {
            outuser1.setIsBlack("1");
        }
        boolean b = updateById(outuser1);
        return b?Result.success():Result.error("用户拉黑操作失败，请联系管理员");
    }

    @Override
    public Result<PageResult<OutuserVO>> getBlackUser(Integer pageIndex, Integer pageSize) {
        try{
            pageIndex = Math.max(pageIndex,1);
            pageSize = Math.max(pageSize,1);
            Integer start = (pageIndex - 1) * pageSize;
            Long total = outUserDao.getAllBlackCount();
            List<OutuserVO> allBlack = outUserDao.getAllBlack(start, pageSize);
            PageResult<OutuserVO> result = PageResult.build(start, pageSize, total, allBlack);
            return Result.success(result);

        }catch (Exception e){
            log.error("分页查询外部黑名单", e);
            return Result.error("查询失败：" + e.getMessage());
        }
        }
    @Override
    public Result updateBlack(Outuser outuser) {
        if (outuser == null) {
            throw new IllegalArgumentException("入参Outuser不能为空");
        }
        if(outuser.getOutUserId()==null){
            throw new IllegalArgumentException("用户id不存在，用户id为空");
        }
        Outuser outuser1 = getById(outuser.getOutUserId());
        if (outuser1 == null) {
            throw new IllegalArgumentException("用户不存在，无法执行取消拉黑");
        }
        if ("0".equals(outuser1.getIsBlack())){
            throw new IllegalArgumentException("用户已被拉回，请勿重复操作");
        }else {
            outuser1.setIsBlack("0");
        }
        boolean b = updateById(outuser1);
        return b?Result.success():Result.error("用户拉回操作失败，请联系管理员");
    }

    @Override
    public Result queryBlackUser(OutUserDTO outuser) {
        try {
            Integer pageIndex = outuser.getPageIndex();
            Integer pageSize = outuser.getPageSize();
            int start = (pageIndex - 1) * pageSize;
            String outUserName = outuser.getOutUserName();
            String tel = outuser.getTel();
            List<OutuserVO> voList = outUserDao.queryBlackUser(start, pageSize, outUserName, tel);
            Long total = outUserDao.queryBlackUserCount(outUserName, tel);
            PageResult<OutuserVO> result = PageResult.build(start, pageSize, total, voList);
            return Result.success(result);
        }catch (Exception e){
            log.error("查询黑名单失败"+e.getMessage());
            return Result.error("查询失败"+e.getMessage());
        }

    }

}
