package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.shenkong.dao.ShopCarAndGoodsDao;
import com.shenkong.dao.ShopCarDao;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger logger = LoggerFactory.getLogger(ShopCarAndGoodsServiceImpl.class);

    @Autowired
    private ShopCarAndGoodsDao shopCarAndGoodsDao;
    @Autowired
    private ShopCarService shopCarService;
    @Autowired
    private ShopCarDao shopCarDao;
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

        // 【核心修改】：生成统一的支付批次号 (payBatchNum)
        String payBatchNum = "PAY" + System.currentTimeMillis() + (int)((Math.random() * 9 + 1) * 1000);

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
        order.setPayBatchNum(payBatchNum); // 设置支付批次号
        order.setAddress(initialFullAddress);
        order.setOutUserName(defaultAddress.getContactName());
        order.setContactTel(defaultAddress.getContactTel()); // 存储下单时刻的电话快照

        shopCarAndGoodsDao.insertMerchantOrder(order);
        Integer orderId = order.getOrderId();

        // 6. 写入 Redis 业务逻辑
        // A. 写入订单超时自动取消监控（15分钟）
        redisUtil.setValueEx("ORDER_CONFIRM:" + orderId, orderId, 900);

        // B. 【新增核心逻辑】：同步预估时间到 Redis
        LocalDateTime now = LocalDateTime.now();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm");
        String startTime = now.plusMinutes(30).format(formatter);
        String endTime = now.plusMinutes(60).format(formatter);
        String estimateRange = startTime + "-" + endTime;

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
        resultMap.put("payBatchNum", payBatchNum); // 返回支付批次号
        resultMap.put("orderNum", orderNum);
        resultMap.put("goodsTotal", goodsTotal);
        resultMap.put("initialDeliveryFee", initialDeliveryFee);
        resultMap.put("merchantName", cart.getMerchantName());
        resultMap.put("items", items);
        resultMap.put("estimateTime", estimateRange);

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

    /**
     * 确认并提交订单信息 (订单固化)
     * @param outUserId 用户ID
     * @param payBatchNum 支付批次号 (支持合并支付锁定)
     * @param addressId 选中的地址ID
     * @param remark 订单备注
     * @return 操作结果，状态锁定为待付款 (1)
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> updateOrderInfo(Integer outUserId, String payBatchNum, Integer addressId, String remark) {
        // 1. 根据批次号获取该批次下的所有订单记录
        List<Order> orders = shopCarAndGoodsDao.selectOrdersByBatchNum(payBatchNum);
        if (orders == null || orders.isEmpty()) return Result.error("订单记录不存在");

        OrderUserAddress finalAddress = shopCarAndGoodsDao.selectOrderAddress(outUserId, addressId);
        String fullAddress = finalAddress.getContactAddress() + (finalAddress.getDoorNumber() != null ? finalAddress.getDoorNumber() : "");

        // 2. 循环处理该批次下的每个订单（固化地址和重新核算金额）
        for (Order currentOrder : orders) {
            if (!"1".equals(currentOrder.getOrderStatus())) continue;

            // 重新获取/验证该订单商家的运费
            String merchantAddr = shopCarDao.selectMerchantAddressById(currentOrder.getMerchantId());
            BigDecimal finalDeliveryFee = getCachedDeliveryFee(currentOrder.getMerchantId(), addressId, merchantAddr, fullAddress);

            // 还原商品总额并计算最终实付
            BigDecimal goodsTotal = currentOrder.getMerchantProfit()
                    .add(currentOrder.getPartnerProfit())
                    .add(currentOrder.getPlatformProfit());
            BigDecimal finalAmount = goodsTotal.add(finalDeliveryFee);

            // 固化订单信息
            shopCarAndGoodsDao.updateOrderFinalInfo(
                    currentOrder.getOrderId(), fullAddress, finalAddress.getContactName(),
                    finalAddress.getContactTel(), remark, "1", finalAmount
            );
        }

        return Result.success("订单信息已锁定");
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> initMainCartOrder(Integer outUserId) {
        System.out.println(">>>>>> 成功进入 initMainCartOrder 方法，用户ID: " + outUserId);

        // 1. 获取主购物车完整数据（改用 getCartList，避免传 null 导致的内部异常）
        Result<ShopCarListResponseVO> preview = shopCarService.getCartList(outUserId);
        if (preview == null || preview.getCode() != 200 || preview.getData() == null) {
            return Result.error("获取结算数据失败: " + (preview != null ? preview.getMsg() : "响应为空"));
        }

        // 2. 过滤逻辑：只处理主购物车中“勾选了商品”的商家
        List<ShopCarVO> allMerchantCarts = preview.getData().getMerchantCarts();
        if (allMerchantCarts == null || allMerchantCarts.isEmpty()) {
            return Result.error("购物车空空如也");
        }

        // 筛选出含有“选中商品”的商家购物车
        List<ShopCarVO> checkedCarts = allMerchantCarts.stream()
                .filter(cart -> cart.getItems() != null && !cart.getItems().isEmpty())
                .filter(cart -> cart.getItems().stream().anyMatch(item -> "1".equals(item.getIscheck())))
                .collect(Collectors.toList());

        if (checkedCarts.isEmpty()) {
            return Result.error("请先勾选要结算的商品");
        }

        // 3. 预查收货地址（所有子订单共用）
        OrderUserAddress defaultAddress = shopCarAndGoodsDao.selectOrderAddress(outUserId, null);
        if (defaultAddress == null) return Result.error("请先设置默认收货地址");
        String initialFullAddress = defaultAddress.getContactAddress() +
                (defaultAddress.getDoorNumber() != null ? defaultAddress.getDoorNumber() : "");

        // 4. 生成统一批次号
        String currentPayBatchNum = "PAY" + System.currentTimeMillis() + (int)((Math.random() * 9 + 1) * 1000);
        BigDecimal totalBatchAmount = BigDecimal.ZERO;
        List<Integer> allOrderIds = new ArrayList<>();

        // 5. 循环处理每一个选中的商家
        for (ShopCarVO cart : checkedCarts) {
            // --- 起送价安全检查 ---
            if (!"1".equals(cart.getIsReachMinOrder())) {
                return Result.error("商家[" + cart.getMerchantName() + "]未达到起送价(" + cart.getMinOrderAmount() + ")");
            }

            // 只取该商家下“已勾选”的商品进行下单
            List<ShopCarItemVO> checkedItems = cart.getItems().stream()
                    .filter(item -> "1".equals(item.getIscheck()))
                    .collect(Collectors.toList());

            // 计算勾选商品的实际总额
            BigDecimal goodsTotal = checkedItems.stream()
                    .map(item -> item.getPrice().multiply(new BigDecimal(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // --- 分账收益安全计算 ---
            BigDecimal merchantRate = shopCarAndGoodsDao.selectMerchantRateByName(cart.getMerchantName());
            BigDecimal partnerRate = shopCarAndGoodsDao.selectPartnerRate();
            merchantRate = (merchantRate == null) ? BigDecimal.ZERO : merchantRate;
            partnerRate = (partnerRate == null) ? BigDecimal.ZERO : partnerRate;

            BigDecimal sumMerchant = BigDecimal.ZERO, sumPartner = BigDecimal.ZERO, sumPlatform = BigDecimal.ZERO;

            for (ShopCarItemVO item : checkedItems) {
                BigDecimal qty = new BigDecimal(item.getQuantity());
                BigDecimal rowTotal = item.getPrice().multiply(qty);
                BigDecimal rowMerchant, rowPartner;

                if ("1".equals(item.getModel()) && item.getGetMoneyType() != null && item.getGetMoneyType() == 0) {
                    rowMerchant = (item.getMerchantEarning() != null ? item.getMerchantEarning() : BigDecimal.ZERO).multiply(qty);
                    rowPartner = (item.getPartnerEarning() != null ? item.getPartnerEarning() : BigDecimal.ZERO).multiply(qty);
                } else {
                    rowMerchant = rowTotal.multiply(merchantRate);
                    rowPartner = rowTotal.multiply(partnerRate);
                }
                sumMerchant = sumMerchant.add(rowMerchant);
                sumPartner = sumPartner.add(rowPartner);
                sumPlatform = sumPlatform.add(rowTotal.subtract(rowMerchant).subtract(rowPartner));
            }

            // --- 配送费安全获取 ---
            BigDecimal initialDeliveryFee = getCachedDeliveryFee(cart.getMerchantId(), defaultAddress.getOutUserAddressId(), cart.getMerchantAddress(), initialFullAddress);

            // --- 生成子订单 ---
            Order order = new Order();
            order.setOutUserId(outUserId);
            order.setMerchantId(cart.getMerchantId());
            order.setMerchantName(cart.getMerchantName());
            order.setPayBatchNum(currentPayBatchNum); // 核心：绑定统一支付批次号
            order.setPaymentAmount(goodsTotal.add(initialDeliveryFee));
            order.setMerchantProfit(sumMerchant);
            order.setPartnerProfit(sumPartner);
            order.setPlatformProfit(sumPlatform);
            order.setOrderStatus("1");
            order.setOrderTime(LocalDateTime.now());
            String orderNum = System.currentTimeMillis() + "" + (int)((Math.random() * 9 + 1) * 1000);
            order.setOrderNum(orderNum);
            order.setAddress(initialFullAddress);
            order.setOutUserName(defaultAddress.getContactName());
            order.setContactTel(defaultAddress.getContactTel());

            shopCarAndGoodsDao.insertMerchantOrder(order);
            allOrderIds.add(order.getOrderId());
            totalBatchAmount = totalBatchAmount.add(order.getPaymentAmount());

            // --- 迁移订单明细 ---
            List<OrderItemDTO> orderItems = checkedItems.stream().map(item -> OrderItemDTO.builder()
                    .orderId(order.getOrderId()).goodsId(item.getGoodsId()).goodsName(item.getGoodsName())
                    .modelId(item.getModelId()).goodsNum(item.getQuantity())
                    .goodsTypeId(item.getGoodsTypeId()).goodsTypeName(item.getGoodsTypeName())
                    .build()).collect(Collectors.toList());
            shopCarAndGoodsDao.batchInsertOrderItems(orderItems);

            // 写入 Redis 超时取消及预估时间监控
            redisUtil.setValueEx("ORDER_CONFIRM:" + order.getOrderId(), order.getOrderId(), 900);
            redisUtil.setValueEx("ORDER_ESTIMATE:" + orderNum, "30-60分钟", 86400);

            // --- 清理该商家的购物车 ---
            this.clearMerchantCart(outUserId, cart.getMerchantId());
        }

        // 6. 最终返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("payBatchNum", currentPayBatchNum);
        resultMap.put("totalAmount", totalBatchAmount);
        resultMap.put("orderIds", allOrderIds);
        System.out.println(">>>>>> initMainCartOrder 执行成功，批次号: " + currentPayBatchNum);
        return Result.success(resultMap);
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
            return new BigDecimal(cached.toString());
        }

        BigDecimal fee = getCalculateDeliveryFee(merchantAddr, userAddr);

        if (fee.compareTo(BigDecimal.ZERO) == 0) {
            fee = new BigDecimal("2.00");
        }

        redisUtil.setValueEx(cacheKey, fee.toString(), 86400);
        return fee;
    }

    /**
     * 修改后的计算运费逻辑：距离费 + 时间段附加费
     */
    private BigDecimal getCalculateDeliveryFee(String merchantAddress, String userAddress) {
        if (merchantAddress == null || userAddress == null) return new BigDecimal("2.00");

        try {
            Map<String, Object> rule = shopCarAndGoodsDao.selectRiderRule();
            BigDecimal perKmFee = rule != null ? (BigDecimal) rule.get("perKmFee") : new BigDecimal("1.5");
            BigDecimal dayFee = rule != null ? (BigDecimal) rule.get("dayFee") : new BigDecimal("1.0");
            BigDecimal nightFee = rule != null ? (BigDecimal) rule.get("nightFee") : new BigDecimal("3.0");

            Map<String, String> res = distanceAndTime.generateOrderId(merchantAddress, userAddress);
            String distStr = res.get("totalDistance");
            if (distStr == null || "0米".equals(distStr)) return new BigDecimal("2.00");

            BigDecimal distanceKm = new BigDecimal(distStr.replace("米", ""))
                    .divide(new BigDecimal("1000"), 4, RoundingMode.HALF_UP);

            BigDecimal baseDistanceFee = distanceKm.multiply(perKmFee);

            java.time.LocalTime now = java.time.LocalTime.now();
            BigDecimal extraTimeFee;

            if (now.isAfter(java.time.LocalTime.of(8, 0)) && now.isBefore(java.time.LocalTime.of(20, 0))) {
                extraTimeFee = dayFee;
            } else {
                extraTimeFee = nightFee;
            }

            return baseDistanceFee.add(extraTimeFee).setScale(2, RoundingMode.HALF_UP);

        } catch (Exception e) {
            return new BigDecimal("2.00");
        }
    }
}