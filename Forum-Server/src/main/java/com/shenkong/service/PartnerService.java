package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.Map;

public interface PartnerService {
    //查询合伙人
    IPage<Map<String,Object>> getAllPartners(Integer pageNum,Integer pageSize);
}
