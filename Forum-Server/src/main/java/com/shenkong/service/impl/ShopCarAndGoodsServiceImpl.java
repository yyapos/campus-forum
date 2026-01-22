package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.shenkong.dao.ShopCarAndGoodsDao;
import com.shenkong.dao.ShopCarDao;
import com.shenkong.dto.*;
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
import java.time.LocalTime;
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

    // --- 第一阶段：初始化订单 (单商家版) ---

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> initOrder(Integer outUserId, Integer merchantId) {
        // 1. 获取预览数据
        Result<ShopCarListResponseVO> preview = shopCarService.getMerchantCart(outUserId, merchantId);
        if (preview.getCode() != 200 || preview.getData().getMerchantCarts().isEmpty()) {
            return Result.error("获取结算数据失败");
        }

        ShopCarVO cart = preview.getData().getMerchantCarts().get(0);

        // 商家营业状态校验 (开关与营业时间)
        if (!"1".equals(cart.getIsopen())) {
            return Result.error("商家[" + cart.getMerchantName() + "]休息中，暂不接单");
        }
        LocalTime nowTime = LocalTime.now();
        if (cart.getOpentime() != null && cart.getClosetime() != null) {
            if (nowTime.isBefore(cart.getOpentime()) || nowTime.isAfter(cart.getClosetime())) {
                return Result.error("商家[" + cart.getMerchantName() + "]不在营业时间内");
            }
        }

        // 起送价安全检查
        if (!"1".equals(cart.getIsReachMinOrder())) {
            return Result.error("订单未达到该商家起送价(" + cart.getMinOrderAmount() + "元)");
        }

        List<ShopCarItemVO> items = cart.getItems();

        // 2. 预查收货地址：优先默认地址，无默认则取第一条
        OrderUserAddress defaultAddress = shopCarAndGoodsDao.selectOrderAddress(outUserId, null);
        if (defaultAddress == null) return Result.error("您的地址库为空，请先添加收货地址");

        // 拼接完整地址字符串
        String initialFullAddress = defaultAddress.getContactAddress() +
                (defaultAddress.getDoorNumber() != null ? defaultAddress.getDoorNumber() : "");
        // 3. 收益费率与分账计算
        BigDecimal merchantRate = shopCarAndGoodsDao.selectMerchantRateByName(cart.getMerchantName());
        BigDecimal partnerRate = shopCarAndGoodsDao.selectPartnerRate();
        merchantRate = (merchantRate == null) ? BigDecimal.ZERO : merchantRate;
        partnerRate = (partnerRate == null) ? BigDecimal.ZERO : partnerRate;

        BigDecimal sumMerchant = BigDecimal.ZERO, sumPartner = BigDecimal.ZERO, sumPlatform = BigDecimal.ZERO, goodsTotal = BigDecimal.ZERO;

        for (ShopCarItemVO item : items) {
            BigDecimal qty = new BigDecimal(item.getQuantity());
            BigDecimal rowTotal = (item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO).multiply(qty);
            goodsTotal = goodsTotal.add(rowTotal);

            BigDecimal rowMerchant, rowPartner;
            // 修正判断条件：匹配数据库 getMoneyType = 1 为固定金额
            if ("1".equals(item.getModel()) && Integer.valueOf(1).equals(item.getGetMoneyType())) {
                rowMerchant = (item.getMerchantEarning() != null ? item.getMerchantEarning() : BigDecimal.ZERO).multiply(qty);
                rowPartner = (item.getPartnerEarning() != null ? item.getPartnerEarning() : BigDecimal.ZERO).multiply(qty);
            } else {
                rowMerchant = rowTotal.multiply(merchantRate).setScale(2, RoundingMode.HALF_UP);
                rowPartner = rowTotal.multiply(partnerRate).setScale(2, RoundingMode.HALF_UP);
            }
            sumMerchant = sumMerchant.add(rowMerchant);
            sumPartner = sumPartner.add(rowPartner);
            sumPlatform = sumPlatform.add(rowTotal.subtract(rowMerchant).subtract(rowPartner));
        }

        // 4. 获取运费
        BigDecimal initialDeliveryFee = getCachedDeliveryFee(merchantId, defaultAddress.getOutUserAddressId(), cart.getMerchantAddress(), initialFullAddress);
        String payBatchNum = "PAY" + System.currentTimeMillis() + (int)((Math.random() * 9 + 1) * 1000);

        // 5. 生成主订单实体
        Order order = new Order();
        order.setOutUserId(outUserId);
        order.setMerchantId(merchantId);
        order.setMerchantName(cart.getMerchantName());
        order.setPaymentAmount(goodsTotal.add(initialDeliveryFee));
        order.setMerchantProfit(sumMerchant);
        order.setPartnerProfit(sumPartner);
        order.setPlatformProfit(sumPlatform);
        order.setOrderStatus("1");
        order.setOrderTime(LocalDateTime.now());
        String orderNum = System.currentTimeMillis() + "" + (int)((Math.random() * 9 + 1) * 1000);
        order.setOrderNum(orderNum);
        order.setPayBatchNum(payBatchNum);
        order.setAddress(initialFullAddress);
        order.setOutUserName(defaultAddress.getContactName());
        order.setContactTel(defaultAddress.getContactTel());

        shopCarAndGoodsDao.insertMerchantOrder(order);
        Integer orderId = order.getOrderId();

        // 6. Redis 监控与时间预估
        redisUtil.setValueEx("ORDER_CONFIRM:" + orderId, orderId, 900);
        String estimateRange = LocalDateTime.now().plusMinutes(30).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")) + "-" +
                LocalDateTime.now().plusMinutes(60).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        redisUtil.setValueEx("ORDER_ESTIMATE:" + orderNum, estimateRange, 86400);

        // 7. 明细迁移
        List<OrderItemDTO> orderItems = items.stream().map(item -> OrderItemDTO.builder()
                .orderId(orderId).goodsId(item.getGoodsId())
                .goodsName(item.getGoodsName())
                .modelId(item.getModelId())
                .goodsNum(item.getQuantity())
                .goodsTypeId(item.getGoodsTypeId())
                .goodsTypeName(item.getGoodsTypeName())
                .price(item.getPrice())
                .build()).collect(Collectors.toList());
        shopCarAndGoodsDao.batchInsertOrderItems(orderItems);
        this.clearMerchantCart(outUserId, merchantId);

        // 8. 返回 UI 渲染数据
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("orderId", orderId);
        resultMap.put("payBatchNum", payBatchNum);
        resultMap.put("orderNum", orderNum);
        resultMap.put("goodsTotal", goodsTotal);
        resultMap.put("initialDeliveryFee", initialDeliveryFee);
        resultMap.put("merchantName", cart.getMerchantName());
        resultMap.put("items", items);
        resultMap.put("estimateTime", estimateRange);
        return Result.success(resultMap);
    }

    // --- 第二阶段：计费预览 ---

    @Override
    public Result<BigDecimal> previewDeliveryFee(Integer outUserId, Integer merchantId, Integer addressId) {
        String merchantAddr = shopCarDao.selectMerchantAddressById(merchantId);
        OrderUserAddress userAddrObj = shopCarAndGoodsDao.selectOrderAddress(outUserId, addressId);
        if (userAddrObj == null) return Result.error("地址不存在");

        String userFullAddr = userAddrObj.getContactAddress() + (userAddrObj.getDoorNumber() != null ? userAddrObj.getDoorNumber() : "");
        return Result.success(getCachedDeliveryFee(merchantId, addressId, merchantAddr, userFullAddr));
    }

    // --- 第三阶段：信息固化 ---

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> updateOrderInfo(Integer outUserId, String payBatchNum, Integer addressId, String remark) {
        List<Order> orders = shopCarAndGoodsDao.selectOrdersByBatchNum(payBatchNum);
        if (orders == null || orders.isEmpty()) return Result.error("订单记录不存在");

        // 2. 预解析多订单备注映射
        Map<String, String> remarkMap = new HashMap<>();
        try {
            if (remark != null && remark.startsWith("{") && remark.endsWith("}")) {
                remarkMap = com.alibaba.fastjson.JSON.parseObject(remark, Map.class);
            }
        } catch (Exception e) {
            logger.warn("备注解析为JSON失败，将作为普通字符串处理。原始内容: {}", remark);
        }

        OrderUserAddress finalAddress = shopCarAndGoodsDao.selectOrderAddress(outUserId, addressId);
        if (finalAddress == null) return Result.error("选中的收货地址不存在");
        String fullAddress = finalAddress.getContactAddress() + (finalAddress.getDoorNumber() != null ? finalAddress.getDoorNumber() : "");

        for (Order currentOrder : orders) {
            if (!"1".equals(currentOrder.getOrderStatus())) continue;

            String individualRemark = remarkMap.getOrDefault(currentOrder.getOrderId().toString(), remark);
            String merchantAddr = shopCarDao.selectMerchantAddressById(currentOrder.getMerchantId());
            BigDecimal finalDeliveryFee = getCachedDeliveryFee(currentOrder.getMerchantId(), addressId, merchantAddr, fullAddress);

            BigDecimal mP = currentOrder.getMerchantProfit() == null ? BigDecimal.ZERO : currentOrder.getMerchantProfit();
            BigDecimal pP = currentOrder.getPartnerProfit() == null ? BigDecimal.ZERO : currentOrder.getPartnerProfit();
            BigDecimal fP = currentOrder.getPlatformProfit() == null ? BigDecimal.ZERO : currentOrder.getPlatformProfit();
            BigDecimal goodsTotal = mP.add(pP).add(fP);

            shopCarAndGoodsDao.updateOrderFinalInfo(
                    currentOrder.getOrderId(), fullAddress, finalAddress.getContactName(),
                    finalAddress.getContactTel(), individualRemark, "1", goodsTotal.add(finalDeliveryFee)
            );
        }
        return Result.success("订单信息已锁定");
    }

    // --- 主购物车初始化订单 (多商家合并下单) ---

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> initMainCartOrder(Integer outUserId) {
        System.out.println(">>>>>> 成功进入 initMainCartOrder 方法，用户ID: " + outUserId);

        // 1. 获取全量数据
        Result<ShopCarListResponseVO> preview = shopCarService.getCartList(outUserId);
        if (preview == null || preview.getCode() != 200 || preview.getData() == null) {
            return Result.error("获取结算数据失败: " + (preview != null ? preview.getMsg() : "服务异常"));
        }

        // 2. 筛选并校验
        List<ShopCarVO> allMerchantCarts = preview.getData().getMerchantCarts();
        List<ShopCarVO> checkedCarts = allMerchantCarts.stream()
                .filter(cart -> cart.getItems() != null && cart.getItems().stream().anyMatch(item -> "1".equals(item.getIscheck())))
                .collect(Collectors.toList());

        if (checkedCarts.isEmpty()) return Result.error("请先勾选要结算的商品");

        LocalTime nowTime = LocalTime.now();
        for (ShopCarVO cart : checkedCarts) {
            // 商家营业状态校验 (开关与营业时间)
            if (!"1".equals(cart.getIsopen())) {
                return Result.error("商家[" + cart.getMerchantName() + "]休息中，暂不接单");
            }
            if (cart.getOpentime() != null && cart.getClosetime() != null) {
                if (nowTime.isBefore(cart.getOpentime()) || nowTime.isAfter(cart.getClosetime())) {
                    return Result.error("商家[" + cart.getMerchantName() + "]不在营业时间内");
                }
            }

            // 起送价校验
            if (!"1".equals(cart.getIsReachMinOrder())) {
                return Result.error("商家[" + cart.getMerchantName() + "]未达到起送价(需满" + cart.getMinOrderAmount() + "元)");
            }
        }

        // 3. 预查默认地址
        // 3. 预查收货地址：优先获取默认地址，若无默认则获取该用户录入的第一个地址
        OrderUserAddress defaultAddress = shopCarAndGoodsDao.selectOrderAddress(outUserId, null);
        if (defaultAddress == null) {
            return Result.error("您的地址库为空，请先添加收货地址");
        }

        // 拼接完整地址字符串（处理门牌号可能为 null 的情况）
        String initialFullAddress = defaultAddress.getContactAddress() +
                (defaultAddress.getDoorNumber() != null ? defaultAddress.getDoorNumber() : "");
        // 4. 初始化汇总变量
        String currentPayBatchNum = "PAY" + System.currentTimeMillis() + (int)((Math.random() * 9 + 1) * 1000);
        BigDecimal totalBatchAmount = BigDecimal.ZERO;
        List<Map<String, Object>> merchantOrdersInfo = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        java.time.format.DateTimeFormatter timeFormatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm");
        String estimateRange = now.plusMinutes(30).format(timeFormatter) + "-" + now.plusMinutes(60).format(timeFormatter);

        // 5. 循环处理每一个商家订单
        for (ShopCarVO cart : checkedCarts) {
            List<ShopCarItemVO> checkedItems = cart.getItems().stream()
                    .filter(item -> "1".equals(item.getIscheck())).collect(Collectors.toList());

            // --- 核心分账收益计算 ---
            BigDecimal merchantRate = shopCarAndGoodsDao.selectMerchantRateByName(cart.getMerchantName());
            BigDecimal partnerRate = shopCarAndGoodsDao.selectPartnerRate();
            merchantRate = (merchantRate == null) ? BigDecimal.ZERO : merchantRate;
            partnerRate = (partnerRate == null) ? BigDecimal.ZERO : partnerRate;

            BigDecimal sumMerchant = BigDecimal.ZERO, sumPartner = BigDecimal.ZERO, sumPlatform = BigDecimal.ZERO, goodsSubTotal = BigDecimal.ZERO;

            for (ShopCarItemVO item : checkedItems) {
                BigDecimal qty = new BigDecimal(item.getQuantity());
                BigDecimal itemPrice = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
                BigDecimal rowTotal = itemPrice.multiply(qty);
                goodsSubTotal = goodsSubTotal.add(rowTotal);

                BigDecimal rowMerchant, rowPartner;
                if ("1".equals(item.getModel()) && Integer.valueOf(1).equals(item.getGetMoneyType())) {
                    rowMerchant = (item.getMerchantEarning() != null ? item.getMerchantEarning() : BigDecimal.ZERO).multiply(qty);
                    rowPartner = (item.getPartnerEarning() != null ? item.getPartnerEarning() : BigDecimal.ZERO).multiply(qty);
                } else {
                    rowMerchant = rowTotal.multiply(merchantRate).setScale(2, RoundingMode.HALF_UP);
                    rowPartner = rowTotal.multiply(partnerRate).setScale(2, RoundingMode.HALF_UP);
                }
                sumMerchant = sumMerchant.add(rowMerchant);
                sumPartner = sumPartner.add(rowPartner);
                sumPlatform = sumPlatform.add(rowTotal.subtract(rowMerchant).subtract(rowPartner));
            }

            BigDecimal deliveryFee = getCachedDeliveryFee(cart.getMerchantId(), defaultAddress.getOutUserAddressId(), cart.getMerchantAddress(), initialFullAddress);

            Order order = new Order();
            order.setOutUserId(outUserId);
            order.setMerchantId(cart.getMerchantId());
            order.setMerchantName(cart.getMerchantName());
            order.setPayBatchNum(currentPayBatchNum);
            order.setPaymentAmount(goodsSubTotal.add(deliveryFee));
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

            List<OrderItemDTO> orderItems = checkedItems.stream().map(item -> OrderItemDTO.builder()
                    .orderId(order.getOrderId()).goodsId(item.getGoodsId()).goodsName(item.getGoodsName())
                    .modelId(item.getModelId()).goodsNum(item.getQuantity())
                    .goodsTypeId(item.getGoodsTypeId()).goodsTypeName(item.getGoodsTypeName())
                    .build()).collect(Collectors.toList());
            shopCarAndGoodsDao.batchInsertOrderItems(orderItems);
            this.clearMerchantCart(outUserId, cart.getMerchantId());

            Map<String, Object> singleOrderData = new HashMap<>();
            singleOrderData.put("orderId", order.getOrderId());
            singleOrderData.put("orderNum", orderNum);
            singleOrderData.put("merchantName", cart.getMerchantName());
            singleOrderData.put("goodsTotal", goodsSubTotal);
            singleOrderData.put("initialDeliveryFee", deliveryFee);
            singleOrderData.put("estimateTime", estimateRange);
            singleOrderData.put("items", checkedItems);
            merchantOrdersInfo.add(singleOrderData);

            totalBatchAmount = totalBatchAmount.add(order.getPaymentAmount());
            redisUtil.setValueEx("ORDER_CONFIRM:" + order.getOrderId(), order.getOrderId(), 900);
            redisUtil.setValueEx("ORDER_ESTIMATE:" + orderNum, estimateRange, 86400);
        }

        Map<String, Object> finalResult = new HashMap<>();
        finalResult.put("payBatchNum", currentPayBatchNum);
        finalResult.put("totalPaymentAmount", totalBatchAmount);
        finalResult.put("defaultAddress", initialFullAddress);
        finalResult.put("contactName", defaultAddress.getContactName());
        finalResult.put("contactTel", defaultAddress.getContactTel());
        finalResult.put("merchantOrders", merchantOrdersInfo);

        return Result.success(finalResult);
    }

    // --- 内部辅助方法 ---
    private BigDecimal getCachedDeliveryFee(Integer merchantId, Integer addressId, String merchantAddr, String userAddr) {
        // 1. 生成基于地址组合的唯一缓存Key
        String addrHash = Integer.toHexString((merchantAddr + userAddr).hashCode());
        String cacheKey = "DELIVERY_FEE_CACHE:" + merchantId + ":" + addressId + ":" + addrHash;

        // 2. 命中缓存直接返回
        Object cached = redisUtil.getValue(cacheKey);
        if (cached != null) {
            return new BigDecimal(cached.toString());
        }

        // 3. 缓存未命中则实时计算
        BigDecimal fee = getCalculateDeliveryFee(merchantAddr, userAddr);

        // 4. 将结果存入缓存 (24小时)
        redisUtil.setValueEx(cacheKey, fee.toString(), 86400);
        return fee;
    }

    private BigDecimal getCalculateDeliveryFee(String merchantAddress, String userAddress) {
        if (merchantAddress == null || userAddress == null) return new BigDecimal("2.00");

        try {
            // 1. 获取计费规则
            RiderRuleDTO rule = shopCarAndGoodsDao.selectRiderRule();
            BigDecimal perKmFee = (rule != null && rule.getPerKmFee() != null)
                    ? new BigDecimal(rule.getPerKmFee().toString()) : new BigDecimal("1.5");
            BigDecimal dayFee = (rule != null && rule.getDayFee() != null)
                    ? new BigDecimal(rule.getDayFee().toString()) : new BigDecimal("1.0");
            BigDecimal nightFee = (rule != null && rule.getNightFee() != null)
                    ? new BigDecimal(rule.getNightFee().toString()) : new BigDecimal("3.0");

            // 2. 调用高德地图接口
            Map<String, String> res = distanceAndTime.generateOrderId(merchantAddress, userAddress);
            String distStr = res.get("totalDistance");

            if (distStr == null || "0米".equals(distStr)) return new BigDecimal("2.00");

            // 3. 解析公里数
            // 建议增加对“公里”单位的兼容性处理
            String numericDist = distStr.replace("米", "").replace("公里", "").trim();
            BigDecimal rawDistance = new BigDecimal(numericDist);
            BigDecimal distanceKm = distStr.contains("公里") ? rawDistance : rawDistance.divide(new BigDecimal("1000"), 4, RoundingMode.HALF_UP);

            // 4. 【核心输出】计算路程费
            BigDecimal baseDistanceFee = distanceKm.multiply(perKmFee).setScale(2, RoundingMode.HALF_UP);

            // 5. 【核心输出】判断时段费
            java.time.LocalTime now = java.time.LocalTime.now();
            boolean isDayTime = now.isAfter(java.time.LocalTime.of(8, 0)) && now.isBefore(java.time.LocalTime.of(20, 0));
            BigDecimal extraTimeFee = isDayTime ? dayFee : nightFee;
            String timeLabel = isDayTime ? "日间" : "夜间";

            return baseDistanceFee.add(extraTimeFee).setScale(2, RoundingMode.HALF_UP);

        } catch (Exception e) {
            logger.error("【运费计算异常】原因：{}", e.getMessage());
            return new BigDecimal("2.00");
        }
    }
}