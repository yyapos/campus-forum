package com.shenkong.service.impl;

import com.shenkong.dao.ShopCarDao;
import com.shenkong.entity.ShopCar;
import com.shenkong.service.ShopCarService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;

@Service
public class ShopCarServiceImpl implements ShopCarService {

    @Autowired
    private ShopCarDao shopCarDao;

    /**
     * 确保用户主购物车和特定商家的子购物车存在
     * @param outUserId 用户ID
     * @param merchantId 商家ID
     * @return 返回子购物车ID。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<BigInteger> ensureSubCartExists(Integer outUserId, Integer merchantId) {
        if (outUserId == null || merchantId == null) {
            return Result.error("用户ID或商家ID不能为空");
        }

        try {
            // --- 步骤 1: 查找或创建主购物车 (preId = 0) ---
            Long mainCartId = shopCarDao.selectMainCartId(outUserId);

            if (mainCartId == null) {
                // 惰性创建主购物车
                ShopCar mainCart = ShopCar.builder()
                        .outUserId(outUserId)
                        .preId(0L) // 主购物车 preId = 0
                        .merchantId(null) // 主购物车没有商家ID
                        .goodstotal(BigDecimal.ZERO)
                        .isreachminorder("1") // 初始设为 '1' (不影响)
                        .build();
                shopCarDao.insert(mainCart);
                // MyBatisPlus 插入后，主键会自动回填到实体类
                mainCartId = mainCart.getShopcarId().longValue();
            }

            // --- 步骤 2: 查找或创建子购物车 ---
            Long subCartId = shopCarDao.selectSubCartId(mainCartId, merchantId);

            if (subCartId == null) {
                // 惰性创建子购物车
                ShopCar subCart = ShopCar.builder()
                        .outUserId(outUserId)
                        .preId(mainCartId)
                        .merchantId(merchantId)
                        .goodstotal(BigDecimal.ZERO)
                        .isreachminorder("0") // 初始设为 '0'
                        .build();
                shopCarDao.insert(subCart);
                subCartId = subCart.getShopcarId().longValue();
            }

            // 成功返回子购物车ID，供后续添加商品使用
            return Result.success(BigInteger.valueOf(subCartId));

        } catch (Exception e) {
            // 捕获可能由数据库唯一约束 (UX_MAIN_CART_PER_USER 等) 导致的异常
            e.printStackTrace();
            return Result.error("购物车初始化失败，请重试。");
        }
    }
}
