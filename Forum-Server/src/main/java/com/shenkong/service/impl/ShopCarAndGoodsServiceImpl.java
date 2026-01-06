package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.shenkong.dao.ShopCarAndGoodsDao;
import com.shenkong.dao.ShopCarDao; // 需要注入这个来查子购物车ID
import com.shenkong.dto.GoodsRealInfoDTO;
import com.shenkong.dto.OrderItemDTO;
import com.shenkong.dto.ShopCarAddGoodsDTO;
import com.shenkong.dto.ShopCarBatchDTO;
import com.shenkong.entity.Order;
import com.shenkong.entity.OrderUserAddress;
import com.shenkong.entity.ShopCarAndGoods;
import com.shenkong.service.ShopCarAndGoodsService;
import com.shenkong.service.ShopCarService;
import com.shenkong.util.DistanceAndTime;
import com.shenkong.util.RedisUtil;
import com.shenkong.util.Result;
import com.shenkong.vo.ShopCarItemVO;
import com.shenkong.vo.ShopCarListResponseVO;
import com.shenkong.vo.ShopCarVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ShopCarAndGoodsServiceImpl implements ShopCarAndGoodsService {

    @Autowired
    private ShopCarAndGoodsDao shopCarAndGoodsDao;
    @Autowired
    private ShopCarService shopCarService;
    @Autowired
    private ShopCarDao shopCarDao; // 新增注入，用于清空购物车时查找ID
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private DistanceAndTime distanceAndTime;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> addGoodsToCart(ShopCarAddGoodsDTO dto) {
        // 1. 基础参数校验
        if (dto.getQuantity() == null || dto.getQuantity() == 0) return Result.error("数量变动不能为0");
        if (dto.getGoodsId() == null || dto.getMerchantId() == null || dto.getOutUserId() == null) return Result.error("请求参数不完整");

        // 2. 获取/创建子购物车ID
        Result<BigInteger> cartResult = shopCarService.ensureSubCartExists(dto.getOutUserId(), dto.getMerchantId());
        if (cartResult.getCode() != 200) {
            return Result.error("购物车初始化失败：" + cartResult.getMsg());
        }
        Long subCartId = cartResult.getData().longValue();

        // 3. 联查商品信息 (价格、状态)
        GoodsRealInfoDTO goodsInfo = shopCarAndGoodsDao.selectGoodsRealInfo(dto.getGoodsId(), dto.getModelId());

        // 4. 状态校验 (0为上架)
        if (goodsInfo == null || !"0".equals(goodsInfo.getGoodsShelfStatus())) {
            return Result.error("商品已下架或不存在");
        }
        if (dto.getModelId() != null && dto.getModelId() != 0 && !"0".equals(goodsInfo.getGoodsModelStatus())) {
            return Result.error("商品规格已停售");
        }

        String finalGoodsStatus = goodsInfo.getGoodsShelfStatus();
        String finalModelStatus = (dto.getModelId() == null || dto.getModelId() == 0) ? "0" : goodsInfo.getGoodsModelStatus();

        // 5. 查找现有商品项
        LambdaQueryWrapper<ShopCarAndGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopCarAndGoods::getShopcarId, subCartId)
                .eq(ShopCarAndGoods::getGoodsId, dto.getGoodsId())
                .eq(ShopCarAndGoods::getModelId, dto.getModelId());

        ShopCarAndGoods existingItem = shopCarAndGoodsDao.selectOne(wrapper);

        if (existingItem != null) {
            // 【逻辑修正】计算新数量
            int newQuantity = existingItem.getQuantity() + dto.getQuantity();

            if (newQuantity <= 0) {
                // 如果数量 <= 0，删除该商品项
                shopCarAndGoodsDao.deleteById(existingItem.getItemId());
            } else {
                // 否则更新数量和价格快照
                existingItem.setQuantity(newQuantity);
                existingItem.setPriceAtAddition(goodsInfo.getRealPrice());
                existingItem.setGoodsStatus(finalGoodsStatus);
                existingItem.setModelStatus(finalModelStatus);
                shopCarAndGoodsDao.updateById(existingItem);
            }
        } else {
            // 如果不存在且数量为负，则无需操作(或报错)，这里假设只处理添加正数的情况
            if (dto.getQuantity() < 0) {
                return Result.error("商品不存在，无法减少数量");
            }

            // 新增记录
            ShopCarAndGoods newItem = ShopCarAndGoods.builder().build();
            BeanUtils.copyProperties(dto, newItem);
            newItem.setShopcarId(subCartId);
            newItem.setGoodsTypeId(goodsInfo.getGoodsTypeId());
            newItem.setPriceAtAddition(goodsInfo.getRealPrice());
            newItem.setIscheck("1"); // 默认选中
            newItem.setGoodsStatus(finalGoodsStatus);
            newItem.setModelStatus(finalModelStatus);
            shopCarAndGoodsDao.insert(newItem);
        }

        // 6. 更新总价
        shopCarService.updateCartSummary(subCartId, true);

        return Result.success("操作成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> batchDeleteGoods(ShopCarBatchDTO batchDTO) {
        if (batchDTO.getItemIds() == null || batchDTO.getItemIds().isEmpty()) {
            return Result.error("请选择要删除的商品");
        }

        List<ShopCarAndGoods> items = shopCarAndGoodsDao.selectBatchIds(batchDTO.getItemIds());
        if (items.isEmpty()) {
            return Result.success("删除成功");
        }

        Set<Long> affectedCartIds = items.stream()
                .map(ShopCarAndGoods::getShopcarId)
                .collect(Collectors.toSet());

        shopCarAndGoodsDao.deleteBatchIds(batchDTO.getItemIds());

        for (Long shopcarId : affectedCartIds) {
            shopCarService.updateCartSummary(shopcarId, true);
        }

        return Result.success("删除成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> batchCheckGoods(ShopCarBatchDTO batchDTO) {
        if (batchDTO.getItemIds() == null || batchDTO.getItemIds().isEmpty()) {
            return Result.error("请选择商品");
        }
        if (batchDTO.getIscheck() == null) {
            return Result.error("选中状态不能为空");
        }

        List<ShopCarAndGoods> items = shopCarAndGoodsDao.selectBatchIds(batchDTO.getItemIds());
        if (items.isEmpty()) {
            return Result.error("未找到商品信息");
        }

        LambdaUpdateWrapper<ShopCarAndGoods> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(ShopCarAndGoods::getItemId, batchDTO.getItemIds())
                .set(ShopCarAndGoods::getIscheck, batchDTO.getIscheck());

        shopCarAndGoodsDao.update(null, updateWrapper);

        Set<Long> affectedCartIds = items.stream()
                .map(ShopCarAndGoods::getShopcarId)
                .collect(Collectors.toSet());

        for (Long shopcarId : affectedCartIds) {
            shopCarService.updateCartSummary(shopcarId, true);
        }

        return Result.success("状态更新成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> clearMerchantCart(Integer outUserId, Integer merchantId) {
        if (outUserId == null || merchantId == null) {
            return Result.error("参数错误");
        }

        // 1. 查找主购物车ID
        Long mainCartId = shopCarDao.selectMainCartId(outUserId);
        if (mainCartId == null) {
            return Result.success("购物车已清空"); // 没主购物车，自然也没子购物车
        }

        // 2. 查找子购物车ID
        Long subCartId = shopCarDao.selectSubCartId(mainCartId, merchantId);
        if (subCartId == null) {
            return Result.success("购物车已清空");
        }

        // 3. 删除该子购物车下所有商品
        LambdaQueryWrapper<ShopCarAndGoods> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(ShopCarAndGoods::getShopcarId, subCartId);
        shopCarAndGoodsDao.delete(deleteWrapper);

        // 4. 更新总价 (此时商品为空，总价变0，起送状态变未达标)
        shopCarService.updateCartSummary(subCartId, true);

        return Result.success("购物车清空成功");
    }

    // --- 第一阶段：初始化订单 ---

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> initOrder(Integer outUserId, Integer merchantId) {
        // 1. 获取预览数据（购物车中的商品及商家信息）
        Result<ShopCarListResponseVO> preview = shopCarService.getMerchantCart(outUserId, merchantId);
        if (preview.getCode() != 200 || preview.getData().getMerchantCarts().isEmpty()) {
            return Result.error("获取结算数据失败");
        }

        ShopCarVO cart = preview.getData().getMerchantCarts().get(0);
        List<ShopCarItemVO> items = cart.getItems();
        BigDecimal goodsTotal = cart.getGoodsTotal();

        // 2. 预查默认收货地址
        OrderUserAddress defaultAddress = shopCarAndGoodsDao.selectOrderAddress(outUserId, null);
        if (defaultAddress == null) return Result.error("请先设置默认收货地址");

        String initialFullAddress = defaultAddress.getContactAddress() +
                (defaultAddress.getDoorNumber() != null ? defaultAddress.getDoorNumber() : "");

        // 3. 收益费率与分账计算
        BigDecimal merchantRate = shopCarAndGoodsDao.selectMerchantRateByName(cart.getMerchantName());
        BigDecimal partnerRate = shopCarAndGoodsDao.selectPartnerRate();
        BigDecimal sumMerchant = BigDecimal.ZERO;
        BigDecimal sumPartner = BigDecimal.ZERO;
        BigDecimal sumPlatform = BigDecimal.ZERO;

        for (ShopCarItemVO item : items) {
            BigDecimal qty = new BigDecimal(item.getQuantity());
            BigDecimal rowTotal = item.getPrice().multiply(qty);
            BigDecimal rowMerchant, rowPartner;

            if ("1".equals(item.getModel()) && item.getGetMoneyType() != null && item.getGetMoneyType() == 0) {
                rowMerchant = item.getMerchantEarning().multiply(qty);
                rowPartner = item.getPartnerEarning().multiply(qty);
            } else {
                rowMerchant = rowTotal.multiply(merchantRate != null ? merchantRate : BigDecimal.ZERO);
                rowPartner = rowTotal.multiply(partnerRate != null ? partnerRate : BigDecimal.ZERO);
            }
            sumMerchant = sumMerchant.add(rowMerchant);
            sumPartner = sumPartner.add(rowPartner);
            sumPlatform = sumPlatform.add(rowTotal.subtract(rowMerchant).subtract(rowPartner));
        }

        // 4. 调用带缓存的计费方法获取初始运费
        BigDecimal initialDeliveryFee = getCachedDeliveryFee(
                merchantId,
                defaultAddress.getOutUserAddressId(),
                cart.getMerchantAddress(),
                initialFullAddress
        );

        // 5. 生成主订单实体并入库
        Order order = new Order();
        order.setOutUserId(outUserId);
        order.setMerchantId(merchantId);
        order.setMerchantName(cart.getMerchantName());
        order.setPaymentAmount(goodsTotal.add(initialDeliveryFee)); // 总额 = 商品合计 + 初始运费
        order.setMerchantProfit(sumMerchant);
        order.setPartnerProfit(sumPartner);
        order.setPlatformProfit(sumPlatform);
        order.setOrderStatus("1"); // 状态设定为 1:待付款
        order.setOrderTime(LocalDateTime.now());
        // 生成唯一订单号
        String orderNum = System.currentTimeMillis() + "" + (int)((Math.random() * 9 + 1) * 1000);
        order.setOrderNum(orderNum);
        order.setAddress(initialFullAddress);
        order.setOutUserName(defaultAddress.getContactName());
        order.setContactTel(defaultAddress.getContactTel()); // 存储下单时刻的电话快照

        shopCarAndGoodsDao.insertMerchantOrder(order);
        Integer orderId = order.getOrderId();

        // 6. 写入 Redis 业务逻辑
        // A. 写入订单超时自动取消监控（15分钟）
        redisUtil.setValueEx("ORDER_CONFIRM:" + orderId, orderId, 900);

        // B. 【新增核心逻辑】：同步预估时间到 Redis
        // 采用与查询接口一致的 Key 前缀 "ORDER_ESTIMATE:"
        LocalDateTime now = LocalDateTime.now();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm");
        String startTime = now.plusMinutes(30).format(formatter);
        String endTime = now.plusMinutes(60).format(formatter);
        String estimateRange = startTime + "-" + endTime;

        // 将预估范围存入 Redis，有效期设为 2 小时 (7200秒)
        redisUtil.setValueEx("ORDER_ESTIMATE:" + orderNum, estimateRange, 86400);

        // 7. 迁移订单明细并清空购物车
        List<OrderItemDTO> orderItems = new ArrayList<>();
        for (ShopCarItemVO item : items) {
            orderItems.add(OrderItemDTO.builder()
                    .orderId(orderId).goodsId(item.getGoodsId()).goodsName(item.getGoodsName())
                    .modelId(item.getModelId()).goodsNum(item.getQuantity())
                    .goodsTypeId(item.getGoodsTypeId()).goodsTypeName(item.getGoodsTypeName())
                    .build());
        }
        shopCarAndGoodsDao.batchInsertOrderItems(orderItems);
        this.clearMerchantCart(outUserId, merchantId);

        // 8. 封装返回结果，用于前端 UI 渲染
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("orderId", orderId);
        resultMap.put("orderNum", orderNum);
        resultMap.put("goodsTotal", goodsTotal);
        resultMap.put("initialDeliveryFee", initialDeliveryFee);
        resultMap.put("merchantName", cart.getMerchantName());
        resultMap.put("items", items);
        resultMap.put("estimateTime", estimateRange); // 返回此时计算的预估时间范围

        return Result.success(resultMap);
    }

    // --- 第二阶段：计费预览 (仅回显，不改库) ---

    @Override
    public Result<BigDecimal> previewDeliveryFee(Integer outUserId,Integer merchantId, Integer addressId) {
        String merchantAddr = shopCarDao.selectMerchantAddressById(merchantId);
        OrderUserAddress userAddrObj = shopCarAndGoodsDao.selectOrderAddress(outUserId, addressId);
        if (userAddrObj == null) return Result.error("地址不存在");

        String userFullAddr = userAddrObj.getContactAddress() + (userAddrObj.getDoorNumber() != null ? userAddrObj.getDoorNumber() : "");

        // 直接从缓存或 API 获取运费
        BigDecimal fee = getCachedDeliveryFee(merchantId, addressId, merchantAddr, userFullAddr);
        return Result.success(fee);
    }

    // --- 第三阶段：确认提交 (同步最终信息) ---

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> updateOrderInfo(Integer outUserId, Integer orderId, Integer addressId, String remark) {
        Order currentOrder = shopCarAndGoodsDao.selectOrderById(orderId);
        if (currentOrder == null) return Result.error("订单不存在");

        OrderUserAddress finalAddress = shopCarAndGoodsDao.selectOrderAddress(outUserId, addressId);
        String fullAddress = finalAddress.getContactAddress() + (finalAddress.getDoorNumber() != null ? finalAddress.getDoorNumber() : "");

        // 重新获取/验证运费
        String merchantAddr = shopCarDao.selectMerchantAddressById(currentOrder.getMerchantId());
        BigDecimal finalDeliveryFee = getCachedDeliveryFee(currentOrder.getMerchantId(), addressId, merchantAddr, fullAddress);

        // 还原商品总额并计算最终实付
        BigDecimal goodsTotal = currentOrder.getMerchantProfit()
                .add(currentOrder.getPartnerProfit())
                .add(currentOrder.getPlatformProfit());
        BigDecimal finalAmount = goodsTotal.add(finalDeliveryFee);

        int rows = shopCarAndGoodsDao.updateOrderFinalInfo(
                orderId, fullAddress, finalAddress.getContactName(),finalAddress.getContactTel(), remark, "3", finalAmount
        );

        return rows > 0 ? Result.success("订单提交成功") : Result.error("更新失败");
    }

    // --- 内部辅助计费方法 (集成缓存) ---

    /**
     * 带缓存机制的运费获取
     */
    private BigDecimal getCachedDeliveryFee(Integer merchantId, Integer addressId, String merchantAddr, String userAddr) {
        String addrHash = Integer.toHexString((merchantAddr + userAddr).hashCode());
        String cacheKey = "DELIVERY_FEE_CACHE:" + merchantId + ":" + addressId + ":" + addrHash;
        Object cached = redisUtil.getValue(cacheKey);

        if (cached != null) {
            System.out.println("==== [运费缓存] 命中: " + cacheKey + " ====");
            return new BigDecimal(cached.toString());
        }

        BigDecimal fee = getCalculateDeliveryFee(merchantAddr, userAddr);

        // 强制兜底逻辑：如果 API 返回 0 或报错，默认 2.00 元
        if (fee.compareTo(BigDecimal.ZERO) == 0) {
            fee = new BigDecimal("2.00");
        }

        // 存入 Redis，有效期 1天
        redisUtil.setValueEx(cacheKey, fee.toString(), 86400);
        return fee;
    }
    /**
     * 修改后的计算运费逻辑：距离费 + 时间段附加费
     */
    private BigDecimal getCalculateDeliveryFee(String merchantAddress, String userAddress) {
        if (merchantAddress == null || userAddress == null) return new BigDecimal("2.00");

        try {
            // 1. 获取基础规则 (从 t_rider_rule 表读取)
            Map<String, Object> rule = shopCarAndGoodsDao.selectRiderRule();
            BigDecimal perKmFee = rule != null ? (BigDecimal) rule.get("perKmFee") : new BigDecimal("1.5");
            BigDecimal dayFee = rule != null ? (BigDecimal) rule.get("dayFee") : new BigDecimal("1.0");
            BigDecimal nightFee = rule != null ? (BigDecimal) rule.get("nightFee") : new BigDecimal("3.0");

            // 2. 获取距离并转化为公里
            Map<String, String> res = distanceAndTime.generateOrderId(merchantAddress, userAddress);
            String distStr = res.get("totalDistance");
            if (distStr == null || "0米".equals(distStr)) return new BigDecimal("2.00");

            BigDecimal distanceKm = new BigDecimal(distStr.replace("米", ""))
                    .divide(new BigDecimal("1000"), 4, RoundingMode.HALF_UP);

            // 3. 计算基于距离的费用 (距离 * 每公里单价)
            BigDecimal baseDistanceFee = distanceKm.multiply(perKmFee);

            // 4. 根据当前时间判断所属时间段并加上附加费
            java.time.LocalTime now = java.time.LocalTime.now();
            BigDecimal extraTimeFee;

            // 判断是否在白天段 08:00 - 20:00
            if (now.isAfter(java.time.LocalTime.of(8, 0)) && now.isBefore(java.time.LocalTime.of(20, 0))) {
                extraTimeFee = dayFee;
            } else {
                // 否则属于夜间段
                extraTimeFee = nightFee;
            }

            // 5. 最终运费 = 距离费 + 时间附加费
            return baseDistanceFee.add(extraTimeFee).setScale(2, RoundingMode.HALF_UP);

        } catch (Exception e) {
            e.printStackTrace();
            return new BigDecimal("2.00");
        }
    }
}