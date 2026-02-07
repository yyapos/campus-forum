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
import com.shenkong.entity.Merchant;
import com.shenkong.service.GoodstypeService;
import com.shenkong.util.Result;
import com.shenkong.vo.GoodstypeSimpleVO;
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
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> addGoodstype(Goodstype goodstype) {
        // 1. 基础非空校验
        if (goodstype == null) {
            return Result.error("分类对象不能为空");
        }
        String goodsTypeName = goodstype.getGoodsTypeName();
        if (goodsTypeName == null || goodsTypeName.trim().isEmpty()) {
            return Result.error("分类名称不能为空");
        }
        Integer preId = goodstype.getPreId();
        if (preId == null || preId < 0) {
            return Result.error("上级Id参数不合法");
        }

        // 2. 归属权初始化：后台手动添加时，若前端未传归属ID，则默认设为系统公共分类(0)
        if (goodstype.getMerchantId() == null) {
            goodstype.setMerchantId(0);
        }

        // 3. 查重逻辑优化
        // 规则：在同一个父级 ID 下，且同一个归属（系统或某个商家）内，不允许重名
        LambdaQueryWrapper<Goodstype> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Goodstype::getPreId, preId)
                .eq(Goodstype::getMerchantId, goodstype.getMerchantId())
                .eq(Goodstype::getGoodsTypeName, goodsTypeName.trim());

        long count = goodstypeDao.selectCount(queryWrapper);
        if (count > 0) {
            String levelMsg = (preId == 0) ? "主分类" : "子分类";
            String ownerMsg = (goodstype.getMerchantId() == 0) ? "系统" : "该商家";
            return Result.error(ownerMsg + levelMsg + "下已存在同名项，请更换名称");
        }

        // 4. 执行插入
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

    /**
     * 商家端：获取可选分类名称列表（平级列表，过滤自身主分类）
     */
    @Override
    public Result<List<String>> getMerchantGoodstypeNames(Integer currentMerchantId) {
        if (currentMerchantId == null) {
            return Result.error("商家ID不能为空");
        }

        LambdaQueryWrapper<Goodstype> queryWrapper = new LambdaQueryWrapper<Goodstype>()
                // 优化1：用in替代or，语义更清晰，性能更优
                .in(Goodstype::getMerchantId, 0, currentMerchantId)
                // 优化2：明确字段匹配，避免空值风险
                .eq(Goodstype::getStatus, "0")
                .eq(Goodstype::getDelflag, "0")
                // 优化3：排序字段判空（避免sort为null导致排序异常）
                .orderByAsc(Goodstype::getSort);

        List<Goodstype> entities = goodstypeDao.selectList(queryWrapper);

        List<String> nameList = entities.stream()
                .filter(item -> {
                    // 修改点：只有当是一个真正的商家(id > 0)时，才屏蔽他自己的顶级店名
                    // 如果是系统管理员(id = 0)，则保留所有 preId = 0 的项
                    if (currentMerchantId > 0) {
                        boolean isCurrentMerchantRoot = item.getPreId() == 0
                                && item.getMerchantId().equals(currentMerchantId);
                        return !isCurrentMerchantRoot;
                    }
                    // 管理员身份下，保留所有查出来的数据
                    return true;
                })
                .map(Goodstype::getGoodsTypeName)
                .distinct()
                .collect(Collectors.toList());

        return Result.success(nameList);
    }



    /**
     * 商家端：添加私有子分类（自动寻根 + 自动排序逻辑）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> addMerchantPrivateType(Goodstype goodstype, Integer currentMerchantId) {
        if (goodstype == null || currentMerchantId == null) {
            return Result.error("参数不能为空");
        }

        // 1. 自动获取商家名作为根节点名称
        String merchantName = goodstypeDao.selectMerchantNameById(currentMerchantId);
        String rootTypeName = null;
        if (merchantName == null) {
            rootTypeName = goodstypeDao.selectMerchantTelById(currentMerchantId);
            int i = goodstypeDao.updateMerchantNameById(rootTypeName, currentMerchantId);
            return Result.success();
        }

        // 2. 寻找或创建商家主分类
        LambdaQueryWrapper<Goodstype> rootWrapper = new LambdaQueryWrapper<>();
        rootWrapper.eq(Goodstype::getPreId, 0)
                .eq(Goodstype::getMerchantId, currentMerchantId)
                .eq(Goodstype::getGoodsTypeName, merchantName.trim());

        Goodstype rootType = goodstypeDao.selectOne(rootWrapper);

        Integer rootId;
        if (rootType == null) {
            rootType = Goodstype.builder()
                    .goodsTypeName(merchantName.trim())
                    .preId(0)
                    .merchantId(currentMerchantId)
                    .sort(1) // 商家自己的根节点默认为 1
                    .status("0").build();
            goodstypeDao.insert(rootType);
            rootId = rootType.getGoodsTypeId();
        } else {
            rootId = rootType.getGoodsTypeId();
        }

        // 3. 设置父级并查重
        goodstype.setPreId(rootId);
        goodstype.setMerchantId(currentMerchantId);

        LambdaQueryWrapper<Goodstype> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(Goodstype::getPreId, rootId)
                .eq(Goodstype::getMerchantId, currentMerchantId)
                .eq(Goodstype::getGoodsTypeName, goodstype.getGoodsTypeName().trim());

        if (goodstypeDao.selectCount(checkWrapper) > 0) {
            return Result.error("该私有分类名称已存在");
        }

        // 4. 自动排序逻辑：查询当前 rootId 下最大的 sort 值
        LambdaQueryWrapper<Goodstype> sortWrapper = new LambdaQueryWrapper<>();
        sortWrapper.eq(Goodstype::getPreId, rootId)
                .orderByDesc(Goodstype::getSort)
                .last("limit 1");
        Goodstype maxSortItem = goodstypeDao.selectOne(sortWrapper);

        // 如果已有分类，则在最大值基础上 +1；如果没有，则从 1 开始
        int nextSort = (maxSortItem != null) ? maxSortItem.getSort() + 1 : 1;
        goodstype.setSort(nextSort);

        // 5. 执行插入
        int row = goodstypeDao.insert(goodstype);
        return row > 0 ? Result.success(row) : Result.error("添加失败");
    }


}
