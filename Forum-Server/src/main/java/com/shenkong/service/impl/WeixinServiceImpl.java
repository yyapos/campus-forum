package com.shenkong.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.OutUserDao;
import com.shenkong.dao.SchoolDao;
import com.shenkong.dto.WXAuth;
import com.shenkong.dto.WxDTO;
import com.shenkong.entity.Outuser;
import com.shenkong.service.IWeixinService;
import com.shenkong.util.FileUploadUtil;
import com.shenkong.util.Result;
import com.shenkong.util.WxAesDecryptUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.UUID;

/**
 * @Author 写你的名字
 * @Date 2025/12/12 下午3:05 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Slf4j
@Service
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
        System.out.println(wxAuth.getCode());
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
        String token = UUID.randomUUID().toString().replace("-","");
        JSONObject data  = new JSONObject();
        data.put("token",token);
        data.put("userInfo",existUser);
        return Result.success(data);
    }

    @Override
    public Result updatePersonal(WxDTO wxDTO, MultipartFile avatar) throws IOException {
        Integer  outUserId = wxDTO.getOutUserId();
        if(outUserId==null){
            throw new RuntimeException("用户id为空");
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
        if(wxDTO.getAvatar()!=null && !wxDTO.getAvatar().isEmpty()){
            String newAvatar = fileUploadUtil.uploadAvatar(wxDTO.getAvatar());
            outuser.setAvatar(newAvatar);
        }
        if(StringUtils.hasText(wxDTO.getSchoolName())){
            Integer schoolId = outUserDao.selectSchoolIdBySchoolName(wxDTO.getSchoolName());
            outuser.setSchoolId(schoolId);
        }
        if(StringUtils.hasText(wxDTO.getOutUserTypeName())){

        }
        return  Result.success();
    }


}
