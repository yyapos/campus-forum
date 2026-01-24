package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.PartnerCountDTO;
import com.shenkong.dto.PartnerCountQueryDTO;
import com.shenkong.dto.PartnerCountSchoolQueryDTO;
import com.shenkong.util.Result;
import com.shenkong.service.PartnerCountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/partnerCount")
public class PartnerCountController {

    @Autowired
    private PartnerCountService partnerCountService;

    //查询合伙人关联学校的订单统计
    @PostMapping("/schoolOrderCount")
    public Result<?> getSchoolOrderCountJson(@RequestBody PartnerCountQueryDTO queryDTO) {

        // 调用Service方法，传递参数
        return partnerCountService.getSchoolOrderCountByPartnerId(
                queryDTO.getPartnerId(),
                queryDTO.getPageNum(),
                queryDTO.getPageSize()
        );
    }
    //查询今天和7天的数据
    @PostMapping("/schoolPartnerStats")
    public Result<?> getSchoolPartnerStatsJson(@RequestBody PartnerCountSchoolQueryDTO queryDTO) {

        return partnerCountService.getSchoolPartnerStats(queryDTO.getSchoolId());
    }
    //查询校区7天每日收益
    @PostMapping("/schoolSevenDayProfit")
    public Result<?> getSchoolSevenDayProfitJson(@RequestBody PartnerCountSchoolQueryDTO queryDTO) {
        return partnerCountService.getSchoolSevenDayProfit(queryDTO.getSchoolId());
    }
    //根据合伙人ID查询关联的校区列表
    @PostMapping("/querySchoolByPartnerId")
    public Result<?> querySchoolByPartnerId(@RequestBody Map<String, Integer> paramMap) {
        Integer partnerId = paramMap.get("partnerId");
        return partnerCountService.getSchoolListByPartnerId(partnerId);
    }
}