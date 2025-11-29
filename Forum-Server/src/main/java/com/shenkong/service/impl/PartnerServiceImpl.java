package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.service.PartnerService;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PartnerServiceImpl implements PartnerService {

    @Override
    public IPage<Map<String, Object>> getAllPartners(Integer pageNum, Integer pageSize) {
        IPage<Map<String, Object>> page = new Page<>(pageNum,pageSize);

        return null;
    }
}
