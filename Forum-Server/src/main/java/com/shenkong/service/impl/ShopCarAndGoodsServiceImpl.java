package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.shenkong.dao.ShopCarAndGoodsDao;
import com.shenkong.dao.ShopCarDao;
import com.shenkong.dto.*;
import com.shenkong.entity.Model;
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
import org.springframework.context.annotation.Lazy;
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
    @Lazy
    @Autowired
    private ShopCarService shopCarService;
    @Autowired
    private ShopCarDao shopCarDao;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private DistanceAndTime distanceAndTime;

    /**
     * 内部辅助方法：将规格ID字符串还原为展示文本（如 "10,20" -> "1000克、微辣"）
     * 该方法已设为 public，以便在 ShopCarServiceImpl 中调用以解决 modelName 为 null 的问题
     */
    @Override
    public List<ShopCarItemVO> handleItemModels(List<ShopCarItemVO> items) {
        if (items == null || items.isEmpty()) return items;

        // 1. 提取去重后的规格ID
        List<Integer> allModelIds = items.stream()
                .filter(item -> item.getModelIds() != null && !item.getModelIds().isEmpty())
                .flatMap(item -> Arrays.stream(item.getModelIds().split(",")).map(Integer::valueOf))
                .distinct()
                .collect(Collectors.toList());

        if (allModelIds.isEmpty()) return items;

        // 2. 批量查询规格实体并转为Map
        Map<Integer, String> nameMap = shopCarAndGoodsDao.selectModelNamesByIds(allModelIds).stream()
                .collect(Collectors.toMap(Model::getModelId, Model::getModelName));

        // 3. 拼接展示文本
        for (ShopCarItemVO item : items) {
            if (item.getModelIds() != null && !item.getModelIds().isEmpty()) {
                String combinedName = Arrays.stream(item.getModelIds().split(","))
                        .map(id -> nameMap.getOrDefault(Integer.valueOf(id), "未知规格"))
                        .collect(Collectors.joining("、"));
                item.setModelName(combinedName);
            } else {
                item.setModelName("无规格");
            }
        }
        return items;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> addGoodsToCart(ShopCarAddGoodsDTO dto) {
        // 1. 基础参数校验
        if (dto.getQuantity() == null || dto.getQuantity() == 0) return Result.error("数量变动不能为0");
        if (dto.getGoodsId() == null || dto.getMerchantId() == null || dto.getOutUserId() == null) return Result.error("请求参数不完整");

        // 2. 处理规格ID拼接
        String modelIdsStr = "";
        if (dto.getModelIds() != null && !dto.getModelIds().isEmpty()) {
            modelIdsStr = dto.getModelIds().stream()
                    .sorted()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
        }

        // 3. 获取/创建子购物车ID
        Result<BigInteger> cartResult = shopCarService.ensureSubCartExists(dto.getOutUserId(), dto.getMerchantId());
        if (cartResult.getCode() != 200) {
            return Result.error("购物车初始化失败：" + cartResult.getMsg());
        }
        Long subCartId = cartResult.getData().longValue();

        // 4. 联查商品信息
        GoodsRealInfoDTO goodsInfo = shopCarAndGoodsDao.selectGoodsRealInfo(dto.getGoodsId(), dto.getModelIds());

        // --- 增加诊断日志，帮助你排查为什么 Total: 0 或 状态不匹配 ---
        if (goodsInfo == null) {
            logger.error("【添加购物车失败】SQL查询不到商品: goodsId={}, delFlag需为0", dto.getGoodsId());
            return Result.error("商品已下架或不存在(查询失败)");
        }

        // 使用 trim() 增加容错性，防止数据库存的是 "0 " 导致匹配失败
        String shelfStatus = goodsInfo.getGoodsShelfStatus() != null ? goodsInfo.getGoodsShelfStatus().trim() : "";
        String modelStatus = goodsInfo.getGoodsModelStatus() != null ? goodsInfo.getGoodsModelStatus().trim() : "";

        // 5. 状态校验
        if (!"0".equals(shelfStatus)) {
            logger.warn("【商品下架】goodsId={}, shelfStatus={}", dto.getGoodsId(), shelfStatus);
            return Result.error("商品已下架或不存在");
        }
        if (!"0".equals(modelStatus)) {
            logger.warn("【规格停售】goodsId={}, modelIds={}, modelStatus={}", dto.getGoodsId(), dto.getModelIds(), modelStatus);
            return Result.error("选中的规格组合部分已停售");
        }

        // 6. 查找现有商品项
        LambdaQueryWrapper<ShopCarAndGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopCarAndGoods::getShopcarId, subCartId)
                .eq(ShopCarAndGoods::getGoodsId, dto.getGoodsId())
                .eq(ShopCarAndGoods::getModelIds, modelIdsStr);

        ShopCarAndGoods existingItem = shopCarAndGoodsDao.selectOne(wrapper);

        if (existingItem != null) {
            int newQuantity = existingItem.getQuantity() + dto.getQuantity();
            if (newQuantity <= 0) {
                shopCarAndGoodsDao.deleteById(existingItem.getItemId());
            } else {
                existingItem.setQuantity(newQuantity);
                existingItem.setPriceAtAddition(goodsInfo.getRealPrice());
                existingItem.setGoodsStatus(shelfStatus);
                existingItem.setModelStatus(modelStatus);
                shopCarAndGoodsDao.updateById(existingItem);
            }
        } else {
            if (dto.getQuantity() < 0) return Result.error("商品不存在，无法减少数量");

            ShopCarAndGoods newItem = ShopCarAndGoods.builder()
                    .shopcarId(subCartId)
                    .goodsId(dto.getGoodsId())
                    .modelIds(modelIdsStr)
                    .quantity(dto.getQuantity())
                    .goodsTypeId(goodsInfo.getGoodsTypeId())
                    .priceAtAddition(goodsInfo.getRealPrice())
                    .ischeck("1")
                    .goodsStatus(shelfStatus)
                    .modelStatus(modelStatus)
                    .build();
            shopCarAndGoodsDao.insert(newItem);
        }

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
            return Result.success("购物车已清空");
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

        // 4. 更新总价
        shopCarService.updateCartSummary(subCartId, true);

        return Result.success("购物车清空成功");
    }

    // --- 第一阶段：初始化订单 (单商家版) ---

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> initOrder(Integer outUserId, Integer merchantId) {
        // 1. 获取预览数据并处理规格文本
        Result<ShopCarListResponseVO> preview = shopCarService.getMerchantCart(outUserId, merchantId);
        if (preview.getCode() != 200 || preview.getData().getMerchantCarts().isEmpty()) {
            return Result.error("获取结算数据失败");
        }

        ShopCarVO cart = preview.getData().getMerchantCarts().get(0);

        // 商家营业状态校验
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

        // 过滤购物车商品，仅计算用户选中的商品
        List<ShopCarItemVO> checkedItems = cart.getItems().stream()
                .filter(item -> "1".equals(item.getIscheck()))
                .collect(Collectors.toList());

        if (checkedItems.isEmpty()) {
            return Result.error("请先勾选要结算的商品");
        }

        // 规格文本转换
        List<ShopCarItemVO> items = handleItemModels(checkedItems);

        // 2. 预查收货地址
        OrderUserAddress defaultAddress = shopCarAndGoodsDao.selectOrderAddress(outUserId, null);
        if (defaultAddress == null) return Result.error("您的地址库为空，请先添加收货地址");

        String initialFullAddress = defaultAddress.getContactAddress() +
                (defaultAddress.getDoorNumber() != null ? defaultAddress.getDoorNumber() : "");

        // 3. 收益费率与分账计算 (直接使用快照价格 price)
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
            if (Integer.valueOf(1).equals(item.getGetMoneyType())) {
                // 费率计算方式
                // 1. 确定商品费率
                BigDecimal itemRate = item.getRate();
                if (itemRate == null) {
                    // 如果商品没有费率，从 t_merchantrate 表查询商家的分佣比例
                    itemRate = shopCarAndGoodsDao.selectMerchantCommissionRateByName(cart.getMerchantName());
                }
                itemRate = (itemRate == null) ? BigDecimal.ZERO : itemRate;

                // 2. 计算商家收益
                rowMerchant = rowTotal.multiply(itemRate).setScale(2, RoundingMode.HALF_UP);

                // 3. 计算剩余金额
                BigDecimal remainingAmount = rowTotal.subtract(rowMerchant);

                // 4. 计算合伙人收益
                rowPartner = remainingAmount.multiply(partnerRate).setScale(2, RoundingMode.HALF_UP);

                // 5. 平台收益在循环外累加时计算
            } else {
                // 固定收益方式
                rowMerchant = (item.getMerchantEarning() != null ? item.getMerchantEarning() : BigDecimal.ZERO).multiply(qty);
                rowPartner = (item.getPartnerEarning() != null ? item.getPartnerEarning() : BigDecimal.ZERO).multiply(qty);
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

        // 7. 明细迁移 (存入拼接后的ID串)
        List<OrderItemDTO> orderItems = items.stream().map(item -> OrderItemDTO.builder()
                .orderId(orderId).goodsId(item.getGoodsId())
                .goodsName(item.getGoodsName())
                .modelIds(item.getModelIds())
                .goodsNum(item.getQuantity())
                .goodsTypeId(item.getGoodsTypeId())
                .goodsTypeName(item.getGoodsTypeName())
                .price(item.getPrice())
                .build()).collect(Collectors.toList());
        shopCarAndGoodsDao.batchInsertOrderItems(orderItems);

        // 仅移除已勾选结算的商品，保留未勾选商品
        this.deleteCheckedItems(outUserId, merchantId);

        // 8. 返回 UI 渲染数据
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("orderId", orderId);
        resultMap.put("merchantId", merchantId);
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

        Map<String, String> remarkMap = new HashMap<>();
        try {
            if (remark != null && remark.startsWith("{") && remark.endsWith("}")) {
                remarkMap = com.alibaba.fastjson.JSON.parseObject(remark, Map.class);
            }
        } catch (Exception e) {
            logger.warn("备注解析失败");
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
        // 1. 获取全量数据并处理规格文本
        Result<ShopCarListResponseVO> preview = shopCarService.getCartList(outUserId);
        if (preview == null || preview.getCode() != 200 || preview.getData() == null) {
            return Result.error("获取结算数据失败");
        }

        // 2. 筛选选中的购物车项
        List<ShopCarVO> checkedCarts = preview.getData().getMerchantCarts().stream()
                .filter(cart -> cart.getItems() != null && cart.getItems().stream().anyMatch(item -> "1".equals(item.getIscheck())))
                .collect(Collectors.toList());

        if (checkedCarts.isEmpty()) return Result.error("请先勾选要结算的商品");

        LocalTime nowTime = LocalTime.now();
        for (ShopCarVO cart : checkedCarts) {
            if (!"1".equals(cart.getIsopen())) return Result.error("商家[" + cart.getMerchantName() + "]休息中");
            if (cart.getOpentime() != null && cart.getClosetime() != null) {
                if (nowTime.isBefore(cart.getOpentime()) || nowTime.isAfter(cart.getClosetime())) {
                    return Result.error("商家[" + cart.getMerchantName() + "]不在营业时间");
                }
            }
            if (!"1".equals(cart.getIsReachMinOrder())) return Result.error("商家[" + cart.getMerchantName() + "]未达起送价");
        }

        // 3. 收货地址准备
        OrderUserAddress defaultAddress = shopCarAndGoodsDao.selectOrderAddress(outUserId, null);
        if (defaultAddress == null) return Result.error("地址库为空");

        String initialFullAddress = defaultAddress.getContactAddress() +
                (defaultAddress.getDoorNumber() != null ? defaultAddress.getDoorNumber() : "");

        // 4. 初始化
        String currentPayBatchNum = "PAY" + System.currentTimeMillis() + (int)((Math.random() * 9 + 1) * 1000);
        BigDecimal totalBatchAmount = BigDecimal.ZERO;
        List<Map<String, Object>> merchantOrdersInfo = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        String estimateRange = now.plusMinutes(30).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")) + "-" + now.plusMinutes(60).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));

        // 5. 商家订单循环
        for (ShopCarVO cart : checkedCarts) {
            // 过滤并处理规格文本，仅针对已选中的商品项
            List<ShopCarItemVO> checkedItems = handleItemModels(cart.getItems().stream()
                    .filter(item -> "1".equals(item.getIscheck())).collect(Collectors.toList()));

            BigDecimal merchantRate = shopCarAndGoodsDao.selectMerchantRateByName(cart.getMerchantName());
            BigDecimal partnerRate = shopCarAndGoodsDao.selectPartnerRate();
            merchantRate = (merchantRate == null) ? BigDecimal.ZERO : merchantRate;
            partnerRate = (partnerRate == null) ? BigDecimal.ZERO : partnerRate;

            BigDecimal sumMerchant = BigDecimal.ZERO, sumPartner = BigDecimal.ZERO, sumPlatform = BigDecimal.ZERO, goodsSubTotal = BigDecimal.ZERO;

            for (ShopCarItemVO item : checkedItems) {
                BigDecimal qty = new BigDecimal(item.getQuantity());
                BigDecimal rowTotal = (item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO).multiply(qty);
                goodsSubTotal = goodsSubTotal.add(rowTotal);

                BigDecimal rowMerchant, rowPartner;
                if ("1".equals(item.getModel()) && Integer.valueOf(1).equals(item.getGetMoneyType())) {
                    rowMerchant = rowTotal.multiply(merchantRate).setScale(2, RoundingMode.HALF_UP);
                    rowPartner = rowTotal.multiply(partnerRate).setScale(2, RoundingMode.HALF_UP);
                } else {
                    rowMerchant = (item.getMerchantEarning() != null ? item.getMerchantEarning() : BigDecimal.ZERO).multiply(qty);
                    rowPartner = (item.getPartnerEarning() != null ? item.getPartnerEarning() : BigDecimal.ZERO).multiply(qty);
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
                    .modelIds(item.getModelIds())
                    .goodsNum(item.getQuantity())
                    .goodsTypeId(item.getGoodsTypeId()).goodsTypeName(item.getGoodsTypeName())
                    .price(item.getPrice())
                    .build()).collect(Collectors.toList());
            shopCarAndGoodsDao.batchInsertOrderItems(orderItems);

            // 仅清理已结算的商品，保留未选中商品
            this.deleteCheckedItems(outUserId, cart.getMerchantId());

            Map<String, Object> singleOrderData = new HashMap<>();
            singleOrderData.put("orderId", order.getOrderId());
            singleOrderData.put("merchantId", cart.getMerchantId());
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
        String addrHash = Integer.toHexString((merchantAddr + userAddr).hashCode());
        String cacheKey = "DELIVERY_FEE_CACHE:" + merchantId + ":" + addressId + ":" + addrHash;

        Object cached = redisUtil.getValue(cacheKey);
        if (cached != null) return new BigDecimal(cached.toString());

        BigDecimal fee = getCalculateDeliveryFee(merchantAddr, userAddr);
        redisUtil.setValueEx(cacheKey, fee.toString(), 30);
        return fee;
    }

    private BigDecimal getCalculateDeliveryFee(String merchantAddress, String userAddress) {
        if (merchantAddress == null || userAddress == null) return new BigDecimal("2.00");
        try {
            RiderRuleDTO rule = shopCarAndGoodsDao.selectRiderRule();
            BigDecimal perKmFee = (rule != null && rule.getPerKmFee() != null)
                    ? new BigDecimal(rule.getPerKmFee().toString()) : new BigDecimal("1.5");
            BigDecimal dayFee = (rule != null && rule.getDayFee() != null)
                    ? new BigDecimal(rule.getDayFee().toString()) : new BigDecimal("1.0");
            BigDecimal nightFee = (rule != null && rule.getNightFee() != null)
                    ? new BigDecimal(rule.getNightFee().toString()) : new BigDecimal("3.0");

            Map<String, String> res = distanceAndTime.generateOrderId(merchantAddress, userAddress);
            String distStr = res.get("totalDistance");
            if (distStr == null || "0米".equals(distStr)) return new BigDecimal("2.00");

            String numericDist = distStr.replace("米", "").replace("公里", "").trim();
            BigDecimal rawDistance = new BigDecimal(numericDist);
            BigDecimal distanceKm = distStr.contains("公里") ? rawDistance : rawDistance.divide(new BigDecimal("1000"), 4, RoundingMode.HALF_UP);

            BigDecimal baseDistanceFee = distanceKm.multiply(perKmFee).setScale(2, RoundingMode.HALF_UP);
            java.time.LocalTime now = java.time.LocalTime.now();
            boolean isDayTime = now.isAfter(java.time.LocalTime.of(8, 0)) && now.isBefore(java.time.LocalTime.of(20, 0));
            BigDecimal extraTimeFee = isDayTime ? dayFee : nightFee;

            return baseDistanceFee.add(extraTimeFee).setScale(2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            return new BigDecimal("2.00");
        }
    }

    /**
     * 内部辅助方法：结算完成后，仅删除购物车中已勾选的商品
     */
    private void deleteCheckedItems(Integer outUserId, Integer merchantId) {
        // 1. 查找主购物车ID
        Long mainCartId = shopCarDao.selectMainCartId(outUserId);
        if (mainCartId == null) return;

        // 2. 查找子购物车ID
        Long subCartId = shopCarDao.selectSubCartId(mainCartId, merchantId);
        if (subCartId == null) return;

        // 3. 执行删除：仅删除该子购物车下 ischeck = '1' 的商品
        LambdaQueryWrapper<ShopCarAndGoods> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(ShopCarAndGoods::getShopcarId, subCartId)
                .eq(ShopCarAndGoods::getIscheck, "1");
        shopCarAndGoodsDao.delete(deleteWrapper);

        // 4. 重要：更新购物车汇总金额（因为删除了商品，总价会变）
        shopCarService.updateCartSummary(subCartId, true);
    }
}