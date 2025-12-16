package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.ShopCarDao;
import com.shenkong.dao.ShopCarAndGoodsDao; // 注入依赖
import com.shenkong.entity.ShopCar;
import com.shenkong.service.ShopCarService;
import com.shenkong.util.Result;
import com.shenkong.vo.ShopCarItemVO;
import com.shenkong.vo.ShopCarListResponseVO;
import com.shenkong.vo.ShopCarVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

@Service
public class ShopCarServiceImpl implements ShopCarService {

    @Autowired
    private ShopCarDao shopCarDao;

    @Autowired
    private ShopCarAndGoodsDao shopCarAndGoodsDao; // 新增：用于 updateCartSummary 方法中计算子购物车总价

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

    /**
     * 更新指定购物车（主或子）的总金额和起送状态。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> updateCartSummary(Long shopcarId, boolean isSubCart) {
        if (shopcarId == null) {
            return Result.error("购物车ID不能为空");
        }

        try {
            // 1. 获取当前购物车的记录
            ShopCar currentCart = shopCarDao.selectById(shopcarId);
            if (currentCart == null) {
                return Result.error("未找到对应的购物车记录");
            }

            // 2. 计算总金额
            BigDecimal totalAmount;
            if (isSubCart) {
                // 子购物车：从 t_shopcar_goods 聚合
                totalAmount = shopCarAndGoodsDao.sumTotalAmountByCartId(shopcarId);
            } else {
                // 主购物车：从所有子购物车聚合
                totalAmount = sumSubCartsTotal(shopcarId);
            }

            // 3. 更新当前购物车 t_shopcar 记录
            currentCart.setGoodstotal(totalAmount);

            // 4. 校验起送金额 (仅对子购物车执行)
            if (isSubCart) {
                BigDecimal minOrderAmount = shopCarDao.selectMinOrderAmount(currentCart.getMerchantId());

                if (minOrderAmount == null || minOrderAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    // 如果商家未设置起送金额或为 0，则默认达到
                    currentCart.setIsreachminorder("1");
                } else if (totalAmount.compareTo(minOrderAmount) >= 0) {
                    currentCart.setIsreachminorder("1"); // 达到起送金额
                } else {
                    currentCart.setIsreachminorder("0"); // 未达到
                }
            } else {
                // 主购物车不执行起送金额校验，保持 '1'
                currentCart.setIsreachminorder("1");
            }

            shopCarDao.updateById(currentCart);

            // 5. 级联更新主购物车 (如果当前更新的是子购物车)
            if (isSubCart && currentCart.getPreId() != 0 && currentCart.getPreId() != null) {
                // 递归或直接调用更新主购物车
                updateCartSummary(currentCart.getPreId(), false);
            }

            return Result.success();

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新购物车总价失败。");
        }
    }

    /**
     * 辅助方法：计算主购物车下所有子购物车的总金额
     */
    private BigDecimal sumSubCartsTotal(Long mainCartId) {
        // 查找所有子购物车
        List<ShopCar> subCarts = shopCarDao.selectList(new LambdaQueryWrapper<ShopCar>().eq(ShopCar::getPreId, mainCartId));

        BigDecimal total = BigDecimal.ZERO;
        for (ShopCar subCart : subCarts) {
            if (subCart.getGoodstotal() != null) {
                total = total.add(subCart.getGoodstotal());
            }
        }
        return total;
    }

    @Override
    public Result<ShopCarListResponseVO> getCartList(Integer outUserId) {
        if (outUserId == null) {
            return Result.error("用户ID不能为空");
        }

        ShopCarListResponseVO response = new ShopCarListResponseVO();
        response.setTotalAmount(BigDecimal.ZERO);
        response.setMerchantCarts(new ArrayList<>());

        // 1. 获取主购物车
        Long mainCartId = shopCarDao.selectMainCartId(outUserId);
        if (mainCartId == null) {
            // 购物车为空
            return Result.success(response);
        }

        // 获取主购物车信息 (为了拿总价)
        ShopCar mainCart = shopCarDao.selectById(mainCartId);
        if (mainCart != null) {
            response.setTotalAmount(mainCart.getGoodstotal());
        }

        // 2. 获取所有子购物车 (商家层)
        List<ShopCarVO> subCarts = shopCarDao.selectSubCartsByMainId(mainCartId);
        if (subCarts == null || subCarts.isEmpty()) {
            return Result.success(response);
        }

        // 3. 填充每个商家的商品项 (商品层)
        for (ShopCarVO merchantCart : subCarts) {
            List<ShopCarItemVO> items = shopCarAndGoodsDao.selectDetailedItemsByCartId(merchantCart.getShopcarId());
            merchantCart.setItems(items);
        }

        response.setMerchantCarts(subCarts);

        return Result.success(response);
    }
}