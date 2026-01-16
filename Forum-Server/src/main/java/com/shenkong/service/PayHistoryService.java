package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.PayHistoryDTO;
import com.shenkong.entity.PayHistory;
import com.shenkong.util.Result;
import org.apache.coyote.Request;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/3  14:53
 * @Version: 1.0
 */
@Service
public interface PayHistoryService {

       HashMap<String,Object> payhistoryList(Integer pageNum, Integer pageSize);

       int addPayHistory(PayHistory payHistory);

       Result<IPage<PayHistory>> getpayhistoryByCondition(PayHistoryDTO payHistoryDTO);
}
