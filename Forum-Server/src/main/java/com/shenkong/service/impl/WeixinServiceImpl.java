package com.shenkong.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.OutUserDao;
import com.shenkong.dao.SchoolDao;
import com.shenkong.dto.WXAuth;
import com.shenkong.dto.WxDTO;
import com.shenkong.entity.Outuser;
import com.shenkong.entity.School;
import com.shenkong.service.IWeixinService;
import com.shenkong.util.FileUploadUtil;
import com.shenkong.util.Result;
import com.shenkong.util.WxAesDecryptUtil;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;

/**
 * @Author 写你的名字
 * @Date 2025/12/12 下午3:05 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Slf4j
@Service
@Transactional
public class WeixinServiceImpl extends ServiceImpl<OutUserDao, Outuser> implements IWeixinService {
    @Value("${wechat.appId}")
    private String appid;
    @Value("${wechat.appSecret}")
    private String secret;
    @Autowired
    private WebClient webClient;
    @Autowired
    private SchoolDao schoolDao;
    private static final String WX_JSCODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";
    @Autowired
    private FileUploadUtil fileUploadUtil;
    @Autowired
    private OutUserDao outUserDao;
    @Override
    public String getSessionId(String code) {
      String url = String.format(WX_JSCODE2SESSION_URL,appid,secret,code);
        log.info("调用微信 code2session 接口：{}", url);
        String responseBody = webClient.get()
                .uri(url)
                .retrieve()//获取响应体
                .bodyToMono(String.class) //响应体转为String类型的Mono
                .block(); //阻塞等待结果(同步场景用)
        log.info("微信接口响应成功：{}", responseBody);
        return responseBody;
    }

    @Override
    public Result authLogin(WXAuth wxAuth) {
        System.out.println(wxAuth.getNickName());
        System.out.println("加密电话:"+wxAuth.getEncryptedData());
        System.out.println("iv: " + wxAuth.getIv());
        System.out.println("code"+ wxAuth.getCode());
        System.out.println(wxAuth.getAvatar());
        String sessionId = getSessionId(wxAuth.getCode());
        JSONObject jsonObject = JSONObject.parseObject(sessionId);
        if(jsonObject.containsKey("errcode")){
            String errCode = jsonObject.getString("errcode");
            String errMsg = jsonObject.getString("errmsg");
            log.error("微信 code 校验失败：errcode={}, errmsg={}", errCode, errMsg);
            return Result.error("登录失败"+errMsg+"(错误码:"+errCode+")");
        }
        String openId  = jsonObject.getString("openid");
        String sessionKey = jsonObject.getString("session_key");
        if(openId==null || openId.isEmpty()){
            log.error("微信接口未返回openid:{}",sessionId);
            return Result.error("登录失败，未获取到用户标识");

        }
        String phoneNumber = null;
        try {
            phoneNumber = WxAesDecryptUtil.decryptPhoneNumber(wxAuth.getEncryptedData(), wxAuth.getIv(), sessionKey);
            log.info("解密手机号成功：{}", phoneNumber);
        } catch (Exception e) {
            log.error("解密手机号失败", e);
            return Result.error("登录失败，手机号解密异常：" + e.getMessage());
        }
        if (phoneNumber == null) {
            return Result.error("登录失败，未解密出手机号");
        }

        LambdaQueryWrapper<Outuser> wrapper  = new LambdaQueryWrapper<>();
        wrapper.eq(Outuser::getOpenId,openId);
        Outuser existUser = getOne(wrapper);
        if(existUser==null){
            Outuser wxuser = new Outuser();
            wxuser.setOpenId(openId);
            wxuser.setOutUserName(wxAuth.getNickName());
            wxuser.setAvatar(wxAuth.getAvatar());
            wxuser.setTel(phoneNumber);
            save(wxuser);
            existUser= wxuser;
        }else {
            existUser.setOutUserName(wxAuth.getNickName());
            existUser.setAvatar(wxAuth.getAvatar());
            existUser.setTel(phoneNumber);
            updateById(existUser);
        }
//        String token = UUID.randomUUID().toString().replace("-","");
        JSONObject data  = new JSONObject();
//        data.put("token",token);
        data.put("userInfo",existUser);
        Result result = new Result();
        result.setCode(200);
        result.setMsg("登录成功");
        result.setData(data);
        return result;
    }

    @Override
    public Result updatePersonal(WxDTO wxDTO) {
        Integer  outUserId = wxDTO.getOutUserId();
        System.out.println(wxDTO);
        if(outUserId==null){
            log.error("用户id为空，用户id传参错误");
            return Result.error("用户id为空");
        }
        Outuser origin = getById(outUserId);
        if("1".equals(origin.getIsBlack())){
            return Result.error("用户已被拉黑");
        }
        Outuser outuser = new Outuser();
        outuser.setOutUserId(outUserId);
        if(StringUtils.hasText(wxDTO.getOutUserName())){
            outuser.setOutUserName(wxDTO.getOutUserName());
        }
        if(StringUtils.hasText(wxDTO.getSex())){
            outuser.setSex(wxDTO.getSex());
        }
        if(StringUtils.hasText(wxDTO.getTel())){
            outuser.setTel(wxDTO.getTel());
        }
//        if(avatar!=null){
//            String newAvatar = null;
//            try {
//                newAvatar = fileUploadUtil.uploadAvatar(avatar);
//            } catch (IOException e) {
//
//                throw new RuntimeException("添加头像失败"+e.getMessage());
//            }
//            outuser.setAvatar(newAvatar);
//        }
        if(StringUtils.hasText(wxDTO.getSchoolName())){
            Integer schoolId = outUserDao.selectSchoolIdBySchoolName(wxDTO.getSchoolName());
            if(schoolId==null){
                log.info("出现未知校区，创建新的校区");
                outUserDao.insertSchool(wxDTO.getSchoolName());
                Integer newschoolId = outUserDao.selectSchoolIdBySchoolName(wxDTO.getSchoolName());
                outuser.setSchoolId(newschoolId);
            }else {
                outuser.setSchoolId(schoolId);
            }
        }
        boolean b = updateById(outuser);
        Outuser update = getById(outUserId);
        return Result.success(update);

    }

    @Override
    public Result getAllSchool() {
        List<School> allSchool = outUserDao.getAllSchool();
        return Result.success(allSchool);
    }

    @Override
    public Result getAllMoney(Integer outUserId) {
        if(outUserId==null){
            return Result.error("请登录");
        }
            LambdaQueryWrapper<Outuser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Outuser::getOutUserId, outUserId)
                    .ne(Outuser::getIsBlack, '1');
            Outuser one = getOne(wrapper);
            if(one==null){
                return Result.error("您已被拉黑，请联系客服");
            }
            BigDecimal totalMoney = one.getTotalMoney();


        return Result.success(totalMoney);
    }

    @Override
    public Result uploadAvatar(Integer outUserId, MultipartFile avatar) throws IOException {
        if(outUserId==null){
            log.error("头像上传失败，用户id为空");
            return Result.error("用户ID不能为空");
        }
        if(avatar==null||avatar.isEmpty()){
            log.error("用户头像上传失败，文件为空",outUserId);
            return Result.error("头像文件不能为空");
        }
        Outuser byId = getById(outUserId);
        if(byId==null){
            return Result.error("用户不存在");
        }
        if("1".equals(byId.getIsBlack())){
            return Result.error("用户已被拉黑，无法上传");
        }
        String avatarUrl = fileUploadUtil.uploadAvatar(avatar);
        byId.setAvatar(avatarUrl);
        boolean b = updateById(byId);
        if(b) {
            log.info("用户头像上传成功：地址：{}", outUserId, avatarUrl);
            return Result.success(avatarUrl);
        }else {
            return Result.error("头像上传失败");
        }
    }


}
