package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.MLDao;
import com.shenkong.dao.MerchantDao;
import com.shenkong.dto.MLDTD;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.security.MerchantLogin;
import com.shenkong.service.MLService;
import com.shenkong.util.JwtHelper;
import com.shenkong.util.RedisUtil;
import com.shenkong.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Author 写你的名字
 * @Date 2026/1/6 上午11:28 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Service
@Slf4j
public class MLServiceImpl extends ServiceImpl<MLDao,Merchant> implements MLService{

  @Autowired
  private JwtHelper jwtHelper;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private MLDao mlDao;
    @Autowired
    private HttpServletRequest request;
    @Override
    @Transactional(readOnly = true)
    public Result login(MLDTD mldtd) {
        if(mldtd ==null || mldtd.getTel()==null || mldtd.getPwd()==null){
            return Result.error("电话号和密码不能为空");
        }
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getDelflag, '0')
                .eq(Merchant::getTel, mldtd.getTel()); // 手机号作为登录账号
        Merchant merchant = mlDao.selectOne(wrapper);
        if (Objects.isNull(merchant) || !merchant.getPwd().equals(mldtd.getPwd())) {
            return Result.error("账号或密码错误");
        }
                String token = jwtHelper.createToken(merchant.getMerchantId(), merchant.getTel(), 5);
        System.out.println(token);
                String redisKey = "login:merchant:" + merchant.getMerchantId();
                redisUtil.setValueEx(redisKey,merchant,5*24*60*60);
                System.out.println("redis存储商家端登录状态成功");
                Map<String,Object> resultMap  = new HashMap<>();
                resultMap.put("Mtoken",token);
                resultMap.put("expireTime",5*24*60*60);
                resultMap.put("merchant",merchant);
                return Result.success(resultMap);

        }
    @Override
    public Result logout() {
        String token = request.getHeader("Mtoken");
        if(!StringUtils.hasText(token)){
            return Result.error("请先登录");
        }

        Integer merchantId;
        try {
            merchantId = jwtHelper.extractUserId(token);

        }catch (Exception e){
            log.error("token非法",e);
            return Result.error("token非法，登出失败");
        }
        String redisKey = "login:merchant:" + merchantId;
        Merchant merchant = (Merchant) redisUtil.getValue(redisKey);
        if(Objects.isNull(merchant)){
            return Result.error("用户未登录或已过期");
        }
        redisUtil.delKey(redisKey);

        return Result.success("登出成功");
    }

    @Override
    public Result register(MLDTD mldtd) {
        String tel = mldtd.getTel();
        String pwd = mldtd.getPwd();
        String confirmPwd = mldtd.getLpwd();
        if(!StringUtils.hasText(tel)){
            return Result.error("电话号不能为空");
        }
        if(tel.length()<=11){
            return Result.error("电话号格式不正确");
        }
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getTel,tel)
                .eq(Merchant::getDelflag,"0");
        Merchant one = getOne(wrapper);
        if(Objects.nonNull(one)){
            return Result.error("电话号已被注册");
        }
        if(!pwd.equals(confirmPwd)){
            return Result.error("两次密码输入不一致");
        }
        Merchant merchant = new Merchant();
        merchant.setTel(tel);
        merchant.setPwd(pwd);
       mlDao.insert(merchant);
       Result result = new Result();
       result.setCode(200);
       result.setMsg("注册成功");
       result.setData(merchant);
       return  result;
    }

}
