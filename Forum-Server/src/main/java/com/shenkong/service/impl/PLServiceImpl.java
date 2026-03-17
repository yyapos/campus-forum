package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.MerchantDao;
import com.shenkong.dao.PLDao;
import com.shenkong.dao.PartnerDao;
import com.shenkong.dto.PInfoDTO;
import com.shenkong.dto.PLDTO;
import com.shenkong.entity.*;
import com.shenkong.service.PLService;
import com.shenkong.util.FileUploadUtil;
import com.shenkong.util.JwtHelper;
import com.shenkong.util.RedisUtil;
import com.shenkong.util.Result;
import io.jsonwebtoken.Jwt;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.TooManyResultsException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.LocalDataSourceJobStore;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author 写你的名字
 * @Date 2026/1/19 上午11:26 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Slf4j
@Service
@Transactional
public class PLServiceImpl extends ServiceImpl<PLDao, Partner> implements PLService {
    @Autowired
    private PLDao plDao;
    @Autowired
    private JwtHelper jwtHelper;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private FileUploadUtil fileUploadUtil;
    @Autowired
    private HttpServletRequest request;
    @Autowired
    private MerchantDao merchantDao;
    @Autowired
    private PartnerDao partnerDao;

    @Override
    public Result login(PLDTO pldto) {
        if(pldto ==null || pldto.getTel()==null || pldto.getPwd()==null){
            return Result.error("电话号和密码不能为空");
        }
        LambdaQueryWrapper<Partner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Partner::getDelflag, '0')
                .eq(Partner::getTel, pldto.getTel()); // 手机号作为登录账号
        Partner partner = null;
        try {
            partner = plDao.selectOne(wrapper);
        } catch (TooManyResultsException e) {
            log.error("手机号{}对应多条合伙人记录，数据异常", pldto.getTel(), e);
            return Result.error("账号数据异常，请联系管理员");
        }
        if (Objects.isNull(partner) || !partner.getPwd().equals(pldto.getPwd())) {
            log.error("账号密码错误，重新输入");
            return Result.error("账号或密码错误");
        }
        if(!partner.getStatus().equals("2")){
            log.error("该账号还未审核成功，无法登录");
            Result result = new Result();
            result.setCode(500);
            result.setMsg("该账号还未审核成功，请等待审核");
            result.setData(partner);
            return result;
        }
        String token = jwtHelper.createTokenWithClientType(partner.getPartnerId(), partner.getTel(), "partner",5);
        System.out.println(token);
        String redisKey = "login:partner:" + partner.getPartnerId();
        redisUtil.setValueEx(redisKey,partner,5*24*60*60);
        System.out.println("redis存储商家端登录状态成功");
        Map<String,Object> resultMap  = new HashMap<>();
        resultMap.put("Ptoken",token);
        resultMap.put("expireTime",5*24*60*60);
        resultMap.put("partner",partner);
        return Result.success(resultMap);
    }

    @Override
    public Result logout() {
        String ptoken = request.getHeader("Ptoken");
        if(!StringUtils.hasText(ptoken)){
            return Result.error("请先登录");
        }
        Integer partnerId;
        try{
            partnerId = jwtHelper.extractUserId(ptoken);
        }catch (Exception e){
            log.error("token非法",e);
            return Result.error("token非法，登出失败");
        }
        String rediskey = "login:partner:"+partnerId;
        Partner partner = (Partner) redisUtil.getValue(rediskey);
        if(Objects.isNull(partner)){
            return Result.error("用户未登录或已过期");
        }
        redisUtil.delKey(rediskey);
        log.info("redis删除键成功，用户已登出");
        return Result.success("登出成功");
    }

    @Override
    public Result register(PLDTO pldto) {
        String pwd = pldto.getPwd();
        String lpwd = pldto.getLpwd();
        String tel = pldto.getTel();
        if(!StringUtils.hasText(tel)){
            return Result.error("电话号为空");
        }
        LambdaQueryWrapper<Partner> telwrapper  = new LambdaQueryWrapper<>();
        telwrapper.eq(Partner::getTel, tel)
                .eq(Partner::getDelflag, '0');
        Partner existPartner = null;
        try {
            existPartner = this.getOne(telwrapper);
        } catch (TooManyResultsException e) {
            log.error("手机号{}对应多条记录，数据异常", tel, e);
            return Result.error("该手机号数据异常，请联系管理员");
        }
        if (Objects.nonNull(existPartner)) {
            log.warn("手机号{}已被注册，注册失败", tel);
            Result result = new Result();
            result.setCode(500);
            result.setMsg("该手机号已被注册，请更换手机号");
            result.setData(existPartner);
            return result;
        }
        if(tel.length()<11){
            return Result.error("电话号格式不正确");
        }
        LambdaQueryWrapper<Partner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Partner::getTel,tel)
                .eq(Partner::getDelflag,"0");
        Partner one = getOne(wrapper);
        if(Objects.nonNull(one)){
            return Result.error("电话号已被注册");
        }
        if(!pwd.equals(lpwd)){
            return Result.error("两次密码输入不一致");
        }
        Partner partner = new Partner();
        partner.setTel(tel);
        partner.setPwd(pwd);
        partner.setStatus("0");
        plDao.insert(partner);
        Result result = new Result();
        result.setCode(200);
        result.setMsg("注册成功");
        result.setData(partner);
        return result;
    }

    @Override
    public Result bePartner(Partner partner) {
        Integer partnerId = partner.getPartnerId();
        if (partnerId == null) {
            return Result.error("合伙人ID不能为空");
        }

        Partner partner1 = getById(partnerId);
        if (partner1 == null) {
            return Result.error("合伙人不存在");
        }

        // 处理合伙人基本信息
        String partnerName = partner.getPartnerName();
        if (!StringUtils.hasText(partnerName)) {
            return Result.error("姓名不能为空");
        } else {
            partner1.setPartnerName(partnerName);
        }

        String tel = partner.getTel();
        String paymentAccount = partner.getPaymentAccount();
        if (tel == null) {
            log.info("电话号为空，默认为注册的电话号");
        } else {
            log.info("电话号不为空，更换为当前电话号");
            partner1.setTel(tel);
        }

        if (partner.getPreId() == null) {
            partner1.setIsPre("0");
            partner1.setPreId(0);
            log.info("新来一个合伙人（没有上级)");
        } else {
            partner1.setIsPre("1");
            partner1.setPreId(partner.getPreId());
        }

        if (!StringUtils.hasText(paymentAccount)) {
            return Result.error("打款账户不能为空");
        } else {
            partner1.setPaymentAccount(paymentAccount);
        }

        // 设置申请时间
        partner1.setApplyTime(LocalDateTime.now());

        partner1.setStatus("1");
        // 更新合伙人基本信息
        int updateResult = plDao.updateById(partner1);
        if (updateResult <= 0) {
            return Result.error("合伙人信息更新失败,联系客服");
        }

        // ---------------------- 新增校区关联处理逻辑 ----------------------
        List<Integer> newSchoolIds = partner.getSchoolIds();
        if (newSchoolIds != null && !newSchoolIds.isEmpty()) {
            // 1. 查询该合伙人已关联的校区ID
            List<Integer> existSchoolIds = plDao.getSchoolIdsByPartnerId(partnerId);

            // 2. 过滤掉已存在的校区ID，避免重复添加
            List<Integer> needAddSchoolIds = newSchoolIds.stream()
                    .filter(schoolId -> !existSchoolIds.contains(schoolId))
                    .distinct() // 去重前端传入的重复ID
                    .collect(Collectors.toList());

            if (!needAddSchoolIds.isEmpty()) {
                // 3. 构建批量插入的数据
                List<Map<String, Integer>> insertList = new ArrayList<>();
                for (Integer schoolId : needAddSchoolIds) {
                    Map<String, Integer> map = new HashMap<>();
                    map.put("partnerId", partnerId);
                    map.put("schoolId", schoolId);
                    insertList.add(map);
                }

                // 4. 批量插入校区关联数据
                plDao.batchInsertPartnerSchool(insertList);
                log.info("合伙人{}成功关联{}个新校区：{}", partnerId, needAddSchoolIds.size(), needAddSchoolIds);
            } else {
                log.info("合伙人{}没有需要新增的校区关联（全部已存在）", partnerId);
            }
        }

        // 查询更新后的合伙人信息（包含校区关联）
        Partner result = getById(partnerId);
        return Result.success(result);
    }
        @Override
        public Result uploadavatar (Integer partnerId, MultipartFile avatar) throws IOException {
            if (partnerId == null) {
                log.error("头像上传失败，合伙人id为空");
                return Result.error("合伙人ID不能为空");
            }
            if (avatar == null || avatar.isEmpty()) {
                log.error("合伙人头像上传失败，文件为空", partnerId);
                return Result.error("头像文件不能为空");
            }
            Partner byId = getById(partnerId);
            if (byId == null) {
                return Result.error("合伙人不存在");
            }
            if ("1".equals(byId.getDelflag())) {
                return Result.error("用户已被拉黑，无法上传");
            }
            String avatarUrl = fileUploadUtil.uploadAvatar(avatar);
            byId.setPartnerAvatar(avatarUrl);
            boolean b = updateById(byId);
            if (b) {
                log.info("合伙人头像上传成功：地址：{}", partnerId, avatarUrl);
                return Result.success(avatarUrl);
            } else {
                return Result.error("头像上传失败");
            }
        }

        @Override
        public Result getMyInfo (Integer partnerId){
            Map<String, Object> myinfo = new HashMap<>();
            myinfo.put("partnerId", partnerId);
            Partner partner = plDao.selectById(partnerId);
            String partnerName = partner.getPartnerName();
            myinfo.put("name", partnerName);
            String status = partner.getStatus();
            myinfo.put("status",status);
            String tel = partner.getTel();
            myinfo.put("tel", tel);
            Integer preId = partner.getPreId();

            LambdaQueryWrapper<Partner> wrapper = new LambdaQueryWrapper<>();
            if (preId==null || preId == 0) {
                preId = 0;
                myinfo.put("prePartner", "无");
            } else {
                wrapper.eq(Partner::getPartnerId, preId).eq(Partner::getDelflag, "0");
                Partner one = getOne(wrapper);
                String partnerName1 = one.getPartnerName();
                myinfo.put("prePartner", partnerName1);
            }
            String paymentAccount = partner.getPaymentAccount();
            myinfo.put("paymentAccount", paymentAccount);
            String referralCode = partner.getReferralCode();
            myinfo.put("referralCode", referralCode);
            String partnerAvatar = partner.getPartnerAvatar();
            myinfo.put("partnerAvatar", partnerAvatar);
            return Result.success(myinfo);
        }

        @Override
        public Result updateMyInfo (PInfoDTO pInfoDTO){
            Integer partnerId = pInfoDTO.getPartnerId();
            System.out.println(pInfoDTO);
            if (pInfoDTO == null) {
                log.error("合伙人id为空，合伙人id传参错误");
                return Result.error("合伙人id为空");
            }
            Partner origin = getById(partnerId);
            if ("1".equals(origin.getDelflag())) {
                return Result.error("合伙人不存在");
            }
            Partner partnernew = new Partner();
            partnernew.setPartnerId(partnerId);
            if (StringUtils.hasText(pInfoDTO.getPartnerName())) {
                partnernew.setPartnerName(pInfoDTO.getPartnerName());
            }
            if (StringUtils.hasText(pInfoDTO.getTel())) {
                partnernew.setTel(pInfoDTO.getTel());
            }
            String preName = pInfoDTO.getPreName();
            if (StringUtils.hasText(preName)) {
                LambdaQueryWrapper<Partner> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(Partner::getPartnerName, preName).eq(Partner::getDelflag, "0");
                Partner one = getOne(queryWrapper);
                if(one == null){
                    log.error("无此合伙人");
                }
                Integer partnerId1 = one.getPartnerId();
                if (partnerId1 != null) {
                    partnernew.setPreId(partnerId1);
                } else {
                    log.error("无此合伙人");

                    return Result.error("没有此合伙人");
                }

            }
            if (StringUtils.hasText(pInfoDTO.getPaymentAccount())) {
                partnernew.setPaymentAccount(pInfoDTO.getPaymentAccount());
            }
            boolean b = updateById(partnernew);
            if (!b) {
                return Result.error("更新失败，联系客服");
            } else {
                return Result.success(partnernew);
            }
        }

        @Override
        public Result updateAvatar (Integer partnerId, MultipartFile avatar) throws IOException {
            if (partnerId == null) {
                log.error("头像上传失败，用户id为空");
                return Result.error("用户ID不能为空");
            }
            if (avatar == null || avatar.isEmpty()) {
                log.error("用户头像上传失败，文件为空", partnerId);
                return Result.error("头像文件不能为空");
            }
            Partner byId = getById(partnerId);
            if (byId == null) {
                return Result.error("用户不存在");
            }
            if ("1".equals(byId.getDelflag())) {
                return Result.error("用户已被拉黑，无法上传");
            }
            String avatarUrl = fileUploadUtil.uploadAvatar(avatar);
            byId.setPartnerAvatar(avatarUrl);
            boolean b = updateById(byId);
            if (b) {
                log.info("用户头像上传成功：地址：{}", partnerId, avatarUrl);
                return Result.success(avatarUrl);
            } else {
                return Result.error("头像上传失败");
            }
        }

        @Override
        public Result getNewPartner (Integer partnerId){
            Partner partner = getById(partnerId);
            if (Objects.isNull(partner)) {
                return Result.error("没有此合伙人");
            }
            if (!partner.getStatus().equals("2")) {
                return Result.error("该合伙人未审核");
            }
            if (!partner.getDelflag().equals("0")) {
                return Result.error("该合伙人被拉黑了");
            }
            if (Objects.isNull(partner)) {
                log.error("没有此合伙人");
                return Result.error("没有此合伙人");
            }
            //获取今日零点
            LocalDateTime start = LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MIN);
            LocalDateTime end = start.plusDays(1);
            //24点
            LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Merchant::getPartnerId, partnerId)
                    .eq(Merchant::getDelflag, "0")
                    .eq(Merchant::getStatus, "2")
                    .ge(Merchant::getCreateTime, start)
                    .lt(Merchant::getCreateTime, end);
            Long MerchantCount = merchantDao.selectCount(wrapper);
            LambdaQueryWrapper<Partner> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Partner::getPreId, partnerId)
                    .eq(Partner::getDelflag, "0")
                    .eq(Partner::getStatus, "2")
                    .eq(Partner::getIsPre, "1")
                    .ge(Partner::getApplyTime, start)
                    .lt(Partner::getApplyTime, end);
            Long PartnerCount = partnerDao.selectCount(queryWrapper);
            Long result = MerchantCount + PartnerCount;
            return Result.success(result);
        }

        @Override
        public Result getMyNotice (Integer partnerId){
            List<PNotice> allNotice = plDao.getAllNotice(partnerId);
            return Result.success(allNotice);
        }


}
