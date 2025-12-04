package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.GoodstypeDao;
import com.shenkong.dto.GoodstypeDTO;
import com.shenkong.entity.Goodstype;
import com.shenkong.service.GoodstypeService;
import com.shenkong.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GoodstypeServiceImpl implements GoodstypeService {

    @Autowired
    private GoodstypeDao goodstypeDao;

    /**
     * 获取商品分类列表
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 商品分类列表
     */
    @Override
    public IPage<GoodstypeDTO> getGoodstypeList(Integer pageNum, Integer pageSize) {
        Page<Goodstype> page = new Page<>(pageNum, pageSize);
        // 查询顶级分类
        LambdaQueryWrapper<Goodstype> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Goodstype::getPreId,0)
                .orderByAsc(Goodstype::getSort);
        Page<Goodstype> preGoodstypePage = goodstypeDao.selectPage(page,queryWrapper);
        // 顶级列表的id
        List<Integer> preGoodstypeIds = preGoodstypePage.getRecords().stream()
                .map(Goodstype::getGoodsTypeId)
                .toList();
        // 查询每个顶级列表下的子列表
        List<Goodstype> childGoodstype = new ArrayList<>();
        if(!preGoodstypeIds.isEmpty()){
            LambdaQueryWrapper<Goodstype> subQueryWrapper = new LambdaQueryWrapper<>();
            subQueryWrapper.in(Goodstype::getPreId,preGoodstypeIds)
                    .orderByAsc(Goodstype::getSort);
            childGoodstype = goodstypeDao.selectList(subQueryWrapper);
        }
        // Entity 转 DTO (仅顶级)
        List<GoodstypeDTO> preGoodstypeDTOs = convertEntityToDTO(preGoodstypePage.getRecords());
        // Entity 转 DTO (子级)
        List<GoodstypeDTO> childGoodstypeDTOs = convertEntityToDTO(childGoodstype);
        // 构建树形结构
        preGoodstypeDTOs.forEach(preDTO ->{
           List<GoodstypeDTO> childrenDTO = childGoodstypeDTOs.stream()
                   .filter(child -> child.getPreId().equals(preDTO.getGoodsTypeId()))
                   .collect(Collectors.toList());
           preDTO.setChildren(childrenDTO);
        });
        // 将page的Goodstype转成DTO
        Page<GoodstypeDTO> goodstypeDTOPage = new Page<>(pageNum, pageSize);
        BeanUtils.copyProperties(preGoodstypePage, goodstypeDTOPage, "records");
        goodstypeDTOPage.setRecords(preGoodstypeDTOs);
        return goodstypeDTOPage;
    }

    /**
     * 转换为DTO
     * @param goodstypeList 商品分类列表
     * @return 商品分类DTO列表
     */
    private List<GoodstypeDTO> convertEntityToDTO(List<Goodstype> goodstypeList){
        return goodstypeList.stream()
                .map(goodstype ->{
                    GoodstypeDTO goodstypeDTO = new GoodstypeDTO();
                    BeanUtils.copyProperties(goodstype,goodstypeDTO);
                    goodstypeDTO.setPreId(goodstype.getPreId() == null ? 0 : goodstype.getPreId());
                    goodstypeDTO.setChildren(new ArrayList<>());
                    return goodstypeDTO;
                }).collect(Collectors.toList());

    }
    /**
     * 构建树形结构
     * @param allDTOList 所有DTO列表
     * @param preId 父级ID
     * @return 树形结构列表
     */
    private List<GoodstypeDTO> buildTree(List<GoodstypeDTO> allDTOList, Integer preId) {
        // 筛选当前父节点的直接子节点
        List<GoodstypeDTO> childrenDTO = allDTOList.stream()
                // 避免 preId 为 null 时的空指针
                .filter(dto -> preId.equals(dto.getPreId() != null ? dto.getPreId() : 0))
                .collect(Collectors.toList());
        // 递归为每个子节点设置子列表
        childrenDTO.forEach(child -> child.setChildren(buildTree(allDTOList, child.getGoodsTypeId())));
        // 按 sort 字段升序排序
        childrenDTO.sort(Comparator.comparingInt(GoodstypeDTO::getSort));

        return childrenDTO;
    }

    /**
     * 删除商品分类
     * @param goodsTypeId 商品分类ID
     * @return 删除结果
     */
    @Override
    @Transactional
    public Result<Integer> deleteGoodstype(Integer goodsTypeId) {
        if (goodsTypeId == null || goodsTypeId <= 0){
            return Result.error("参数错误");
        }
        deleteChildGoodstype(goodsTypeId);
        UpdateWrapper<Goodstype> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("goodsTypeId", goodsTypeId)
                .set("delflag", "1");
        int row = goodstypeDao.update(null, updateWrapper);

        return row > 0 ? Result. success(row) : Result.error("删除失败");
    }

    /**
     * 递归删除子分类
     * @param preId 父级ID
     */
    private void deleteChildGoodstype(Integer preId) {
        // 查询当前父分类的直接子分类
        List<Integer> childGoodstypeIds = getChildGoodstypeIds(preId);
        if(childGoodstypeIds == null || childGoodstypeIds.isEmpty()){
            return;
        }
        // 遍历子id，递归删除
        for (Integer childId : childGoodstypeIds) {
            deleteChildGoodstype(childId);
            UpdateWrapper<Goodstype> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("goodsTypeId", childId)
                    .set("delflag", "1");
            goodstypeDao.update(null, updateWrapper);
        }

    }
    /**
     * 查询当前父分类的直接子分类ID
     */
    private List<Integer> getChildGoodstypeIds(Integer preId) {
        QueryWrapper<Goodstype> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("preId", preId)   // 父ID匹配
                .select("goodsTypeId");
        List<Goodstype> childGoodstype = goodstypeDao.selectList(queryWrapper);
        List<Integer> childIds = new ArrayList<>();
        for (Goodstype goodstype : childGoodstype) {
            childIds.add(goodstype.getGoodsTypeId());
        }
        return childIds;
    }

    /**
     * 添加商品分类
     * @param goodstype 商品分类
     * @return 添加结果
     */
    @Override
    public Result<Integer> addGoodstype(Goodstype goodstype) {
        if(goodstype == null){
            return Result.error("不能为空");
        }
        String goodsTypeName = goodstype.getGoodsTypeName();
        if(goodsTypeName == null || goodsTypeName.isEmpty()){
            return Result.error("名称不能为空");
        }
        Integer preId = goodstype.getPreId();
        if(preId == null || preId <= 0){
            return Result.error("上级Id不能为空");
        }
        if(preId == 0){
            LambdaQueryWrapper<Goodstype> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Goodstype::getPreId, 0)
                    .eq(Goodstype::getGoodsTypeName, goodsTypeName.trim());
            long count = goodstypeDao.selectCount(queryWrapper);
            if(count > 0){
                return Result.error("已存在同名主分类，请更换名称");
            }
        }else{
            LambdaQueryWrapper<Goodstype> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Goodstype::getPreId, preId)
                    .eq(Goodstype::getGoodsTypeName, goodsTypeName.trim());
            long count = goodstypeDao.selectCount(queryWrapper);
            if(count > 0){
                return Result.error("已存在同名子分类，请更换名称");
            }
        }
        int row = goodstypeDao.insert(goodstype);

        return row > 0 ? Result.success(row) : Result.error("添加失败");
    }

    /**
     * 修改商品分类
     * @param goodstype
     * @return 修改结果
     */
    @Override
    public Result<Integer> updateGoodstype(Goodstype goodstype) {
        if(goodstype == null){
            return Result.error("不能为空");
        }
        if (goodstype.getGoodsTypeId() == null){
            return Result.error("ID不能为空");
        }

        LambdaUpdateWrapper<Goodstype> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Goodstype::getGoodsTypeId, goodstype.getGoodsTypeId());
        if (goodstype.getGoodsTypeName() != null){
            updateWrapper.set(Goodstype::getGoodsTypeName, goodstype.getGoodsTypeName());
        }
        if (goodstype.getPreId() != null){
            updateWrapper.set(Goodstype::getPreId, goodstype.getPreId());
        }
        if (goodstype.getSort() != null){
            updateWrapper.set(Goodstype::getSort, goodstype.getSort());
        }
        if (goodstype.getStatus() != null){
            updateWrapper.set(Goodstype::getStatus, goodstype.getStatus());
        }
        int row = goodstypeDao.update(goodstype, updateWrapper);
        return row > 0 ? Result.success(row) : Result.error("修改失败");
    }

    /**
     * 获取顶级分类列表
     * @return 商品分类列表
     */
    @Override
    public Result<List<GoodstypeDTO>> getPreGoodstype() {
        LambdaQueryWrapper<Goodstype> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Goodstype::getPreId, 0);
        List<Goodstype> goodstypeList = goodstypeDao.selectList(queryWrapper);
        List<GoodstypeDTO> goodstypeDTOList = convertEntityToDTO(goodstypeList);
        return Result.success(goodstypeDTOList);
    }
}
