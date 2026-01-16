package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.ShopCarDao;
import com.shenkong.dao.ShopCarAndGoodsDao;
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
    private ShopCarAndGoodsDao shopCarAndGoodsDao;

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
            // 1. 获取主购物车 ID
            Long mainCartId = shopCarDao.selectMainCartId(outUserId);

            if (mainCartId == null) {
                try {
                    ShopCar mainCart = ShopCar.builder()
                            .outUserId(outUserId).preId(0L).merchantId(0)
                            .goodstotal(BigDecimal.ZERO).isreachminorder("1").build();
                    shopCarDao.insert(mainCart);
                    mainCartId = mainCart.getShopcarId();
                } catch (org.springframework.dao.DuplicateKeyException e) {
                    mainCartId = shopCarDao.selectMainCartId(outUserId);
                }
            }

            // 2. 获取子购物车 ID
            // 修正：先按正常层级逻辑查
            Long subCartId = shopCarDao.selectSubCartId(mainCartId, merchantId);

            if (subCartId == null) {
                try {
                    ShopCar subCart = ShopCar.builder()
                            .outUserId(outUserId).preId(mainCartId).merchantId(merchantId)
                            .goodstotal(BigDecimal.ZERO).isreachminorder("0").build();
                    shopCarDao.insert(subCart);
                    subCartId = subCart.getShopcarId();
                } catch (org.springframework.dao.DuplicateKeyException e) {
                    // 【核心修复】如果插入冲突，说明 (outUserId, merchantId) 已存在
                    // 此时不带 preId 条件，直接查出该记录 ID 并返回，从而打破死循环
                    subCartId = shopCarDao.selectSubCartIdByUniqueKey(outUserId, merchantId);
                }
            }

            if (subCartId == null) {
                return Result.error("购物车数据同步异常，请刷新重试");
            }

            return Result.success(BigInteger.valueOf(subCartId));

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("购物车初始化失败，系统繁忙");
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
                // 子购物车：从 t_shopcar_goods 聚合选中商品的总价
                totalAmount = shopCarAndGoodsDao.sumTotalAmountByCartId(shopcarId);
            } else {
                // 主购物车：汇总所有子购物车的 goodstotal
                totalAmount = sumSubCartsTotal(shopcarId);
            }

            // 3. 更新当前购物车 t_shopcar 记录
            currentCart.setGoodstotal(totalAmount != null ? totalAmount : BigDecimal.ZERO);

            // 4. 校验起送金额 (仅对子购物车执行)
            if (isSubCart) {
                BigDecimal minOrderAmount = shopCarDao.selectMinOrderAmount(currentCart.getMerchantId());

                if (minOrderAmount == null || minOrderAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    // 如果商家未设置起送金额或为 0，则默认达到
                    currentCart.setIsreachminorder("1");
                } else if (currentCart.getGoodstotal().compareTo(minOrderAmount) >= 0) {
                    currentCart.setIsreachminorder("1"); // 达到起送金额
                } else {
                    currentCart.setIsreachminorder("0"); // 未达到
                }
            } else {
                // 主购物车不执行起送金额校验，默认保持 '1'
                currentCart.setIsreachminorder("1");
            }

            shopCarDao.updateById(currentCart);

            // 5. 级联更新主购物车 (如果当前更新的是子购物车)
            if (isSubCart && currentCart.getPreId() != null && currentCart.getPreId() != 0) {
                // 向上递归更新主购物车总价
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
        // 查找所有子购物车记录
        List<ShopCar> subCarts = shopCarDao.selectList(new LambdaQueryWrapper<ShopCar>().eq(ShopCar::getPreId, mainCartId));

        BigDecimal total = BigDecimal.ZERO;
        if (subCarts != null) {
            for (ShopCar subCart : subCarts) {
                if (subCart.getGoodstotal() != null) {
                    total = total.add(subCart.getGoodstotal());
                }
            }
        }
        return total;
    }

    /**
     * 查询购物车展示列表 (Tree 结构)
     */
    @Override
    public Result<ShopCarListResponseVO> getCartList(Integer outUserId) {
        if (outUserId == null) {
            return Result.error("用户ID不能为空");
        }

        ShopCarListResponseVO response = new ShopCarListResponseVO();
        response.setTotalAmount(BigDecimal.ZERO);
        response.setMerchantCarts(new ArrayList<>());

        // 1. 获取主购物车 ID
        Long mainCartId = shopCarDao.selectMainCartId(outUserId);
        if (mainCartId == null) {
            // 用户尚未创建购物车，返回空结构
            return Result.success(response);
        }

        // 2. 获取主购物车实时总金额
        ShopCar mainCart = shopCarDao.selectById(mainCartId);
        if (mainCart != null) {
            response.setTotalAmount(mainCart.getGoodstotal());
        }

        // 3. 获取所有关联商家子购物车 (商家层)
        List<ShopCarVO> subCarts = shopCarDao.selectSubCartsByMainId(mainCartId);
        if (subCarts != null && !subCarts.isEmpty()) {
            // 4. 遍历每个商家，查询其下的商品项 (商品层)
            for (ShopCarVO merchantCart : subCarts) {
                List<ShopCarItemVO> items = shopCarAndGoodsDao.selectDetailedItemsByCartId(merchantCart.getShopcarId());
                merchantCart.setItems(items != null ? items : new ArrayList<>());
            }
            response.setMerchantCarts(subCarts);
        }

        return Result.success(response);
    }

    /**
     * 获取指定商家的购物车信息
     */
    @Override
    public Result<ShopCarListResponseVO> getMerchantCart(Integer outUserId, Integer merchantId) {
        if (outUserId == null || merchantId == null) {
            return Result.error("参数不能为空");
        }

        ShopCarListResponseVO response = new ShopCarListResponseVO();
        response.setTotalAmount(BigDecimal.ZERO);
        response.setMerchantCarts(new ArrayList<>());

        // 1. 获取主购物车 ID
        Long mainCartId = shopCarDao.selectMainCartId(outUserId);
        if (mainCartId == null) {
            return Result.success(response);
        }

        // 2. 获取子购物车 ID (校验是否存在)
        Long subCartId = shopCarDao.selectSubCartId(mainCartId, merchantId);
        if (subCartId == null) {
            return Result.success(response);
        }

        // 3. 获取商家维度的购物车信息 (复用现有查询，并在内存中过滤出当前商家)
        // 这样可以拿到商家名称、起送价、是否达标等信息
        List<ShopCarVO> allSubCarts = shopCarDao.selectSubCartsByMainId(mainCartId);
        ShopCarVO targetMerchantCart = null;

        if (allSubCarts != null) {
            for (ShopCarVO cart : allSubCarts) {
                if (cart.getMerchantId().equals(merchantId)) {
                    targetMerchantCart = cart;
                    break;
                }
            }
        }

        if (targetMerchantCart != null) {
            // 4. 填充商品明细
            List<ShopCarItemVO> items = shopCarAndGoodsDao.selectDetailedItemsByCartId(subCartId);
            targetMerchantCart.setItems(items != null ? items : new ArrayList<>());

            // 5. 组装返回结果
            // 在单商家结算场景下，外层的 TotalAmount 等于该商家的 GoodsTotal
            response.setTotalAmount(targetMerchantCart.getGoodsTotal());

            List<ShopCarVO> singleList = new ArrayList<>();
            singleList.add(targetMerchantCart);
            response.setMerchantCarts(singleList);
        }

        return Result.success(response);
    }
}