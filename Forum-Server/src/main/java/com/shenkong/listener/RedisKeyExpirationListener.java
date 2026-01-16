package com.shenkong.listener;

import com.shenkong.dao.ShopCarAndGoodsDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

/**
 * Redis Key 过期监听器
 * 当 ORDER_CONFIRM:xxx 过期时，检查订单状态并执行自动取消
 */
@Component
public class RedisKeyExpirationListener extends KeyExpirationEventMessageListener {

    @Autowired
    private ShopCarAndGoodsDao shopCarAndGoodsDao;

    // 构造方法：自动注入您在 RedisConfiguration 中定义的 container Bean
    public RedisKeyExpirationListener(RedisMessageListenerContainer listenerContainer) {
        super(listenerContainer);
    }

    /**
     * 当监听到 Key 过期事件时触发
     */
    @Override
    public void onMessage(Message message, byte[] pattern) {
        // 1. 获取过期的 Key 名称 (例如: "ORDER_CONFIRM:1001")
        String expiredKey = message.toString();

        // 2. 校验前缀，确保只处理订单超时的 Key
        if (expiredKey != null && expiredKey.startsWith("ORDER_CONFIRM:")) {
            try {
                // 3. 提取订单 ID
                String[] parts = expiredKey.split(":");
                Integer orderId = Integer.parseInt(parts[1]);

                // 4. 执行核心安全取消逻辑
                // 只有 orderStatus = '1' 且 delflag = '0' 时才改为逻辑删除 '1'
                int rows = shopCarAndGoodsDao.cancelOrderIfUnpaid(orderId);

                if (rows > 0) {
                    System.out.println("【系统通知】订单 " + orderId + " 支付超时，已自动取消并设为逻辑删除。");
                }
            } catch (Exception e) {
                System.err.println("处理 Redis 过期事件异常: " + e.getMessage());
            }
        }
    }
}