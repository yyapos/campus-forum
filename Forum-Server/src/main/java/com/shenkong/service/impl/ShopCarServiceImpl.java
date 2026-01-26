package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.ShopCarDao;
import com.shenkong.dao.ShopCarAndGoodsDao;
import com.shenkong.entity.ShopCar;
import com.shenkong.service.ShopCarAndGoodsService;
import com.shenkong.service.ShopCarService;
import com.shenkong.util.Result;
import com.shenkong.vo.ShopCarItemVO;
import com.shenkong.vo.ShopCarListResponseVO;
import com.shenkong.vo.ShopCarVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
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

    // 引入规格文本处理服务
    @Lazy
    @Autowired
    private ShopCarAndGoodsService shopCarAndGoodsService;

    /**
     * 确保用户主购物车和特定商家的子购物车存在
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
            Long subCartId = shopCarDao.selectSubCartId(mainCartId, merchantId);

            if (subCartId == null) {
                try {
                    ShopCar subCart = ShopCar.builder()
                            .outUserId(outUserId).preId(mainCartId).merchantId(merchantId)
                            .goodstotal(BigDecimal.ZERO).isreachminorder("0").build();
                    shopCarDao.insert(subCart);
                    subCartId = subCart.getShopcarId();
                } catch (org.springframework.dao.DuplicateKeyException e) {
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
            ShopCar currentCart = shopCarDao.selectById(shopcarId);
            if (currentCart == null) {
                return Result.error("未找到对应的购物车记录");
            }

            BigDecimal totalAmount;
            if (isSubCart) {
                totalAmount = shopCarAndGoodsDao.sumTotalAmountByCartId(shopcarId);
            } else {
                totalAmount = sumSubCartsTotal(shopcarId);
            }

            currentCart.setGoodstotal(totalAmount != null ? totalAmount : BigDecimal.ZERO);

            if (isSubCart) {
                BigDecimal minOrderAmount = shopCarDao.selectMinOrderAmount(currentCart.getMerchantId());

                if (minOrderAmount == null || minOrderAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    currentCart.setIsreachminorder("1");
                } else if (currentCart.getGoodstotal().compareTo(minOrderAmount) >= 0) {
                    currentCart.setIsreachminorder("1");
                } else {
                    currentCart.setIsreachminorder("0");
                }
            } else {
                currentCart.setIsreachminorder("1");
            }

            shopCarDao.updateById(currentCart);

            if (isSubCart && currentCart.getPreId() != null && currentCart.getPreId() != 0) {
                updateCartSummary(currentCart.getPreId(), false);
            }

            return Result.success();

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新购物车总价失败。");
        }
    }

    private BigDecimal sumSubCartsTotal(Long mainCartId) {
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

        Long mainCartId = shopCarDao.selectMainCartId(outUserId);
        if (mainCartId == null) {
            return Result.success(response);
        }

        ShopCar mainCart = shopCarDao.selectById(mainCartId);
        if (mainCart != null) {
            response.setTotalAmount(mainCart.getGoodstotal());
        }

        List<ShopCarVO> subCarts = shopCarDao.selectSubCartsByMainId(mainCartId);
        if (subCarts != null && !subCarts.isEmpty()) {
            for (ShopCarVO merchantCart : subCarts) {
                List<ShopCarItemVO> items = shopCarAndGoodsDao.selectDetailedItemsByCartId(merchantCart.getShopcarId());

                // 将查询出的 modelIds 转为 modelName 展示文本
                if (items != null && !items.isEmpty()) {
                    shopCarAndGoodsService.handleItemModels(items);
                }

                merchantCart.setItems(items != null ? items : new ArrayList<>());
            }
            response.setMerchantCarts(subCarts);
        }

        return Result.success(response);
    }

    /**
     * 获取指定商家的购物车信息（结算页/商家购物车专用）
     * 逻辑增强：实时计算选中商品的总价，确保与 ischeck 状态同步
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

        // 2. 获取该商家的子购物车 ID
        Long subCartId = shopCarDao.selectSubCartId(mainCartId, merchantId);
        if (subCartId == null) {
            return Result.success(response);
        }

        // 3. 查询当前用户主购物车下的所有商家列表，并定位到当前目标商家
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

        // 4. 填充目标商家的商品明细并重新计算金额
        if (targetMerchantCart != null) {
            // 获取数据库中的商品项
            List<ShopCarItemVO> items = shopCarAndGoodsDao.selectDetailedItemsByCartId(subCartId);

            // 翻译规格 ID 串为文本（如 "1,2" -> "大杯、加冰"）
            if (items != null && !items.isEmpty()) {
                shopCarAndGoodsService.handleItemModels(items);
            }

            // 【核心修复逻辑】：实时计算仅限“已勾选(ischeck=1)”的商品总价
            // 解决数据库 goodstotal 字段可能因为默认不选中而为 0 的问题
            BigDecimal checkedTotal = (items == null) ? BigDecimal.ZERO : items.stream()
                    .filter(item -> "1".equals(item.getIscheck())) // 过滤：只计算选中的
                    .map(item -> {
                        BigDecimal price = (item.getPrice() != null) ? item.getPrice() : BigDecimal.ZERO;
                        return price.multiply(new BigDecimal(item.getQuantity()));
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 组装 VO 数据
            targetMerchantCart.setItems(items != null ? items : new ArrayList<>());

            // 重要：将实时计算的金额覆盖到 VO 中返回给前端
            targetMerchantCart.setGoodsTotal(checkedTotal);
            response.setTotalAmount(checkedTotal);

            List<ShopCarVO> singleList = new ArrayList<>();
            singleList.add(targetMerchantCart);
            response.setMerchantCarts(singleList);
        }

        return Result.success(response);
    }
}