package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.GoodsDao;
import com.shenkong.dao.ModelDao;
import com.shenkong.dao.ModelTypeDao;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Goodstype;
import com.shenkong.entity.Model;
import com.shenkong.entity.ModelType;
import com.shenkong.service.GoodsImageService;
import com.shenkong.service.GoodsModelService;
import com.shenkong.service.GoodsService;
import com.shenkong.util.Result;
import com.shenkong.util.UploadUtil;
import com.shenkong.vo.GoodsInfoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/4  9:37
 * @Version: 1.0
 */
@Service
public class GoodsServiceImpl implements GoodsService {

    @Autowired
    private GoodsModelService goodsModelService;

    @Autowired
    private UploadUtil uploadUtil;

    @Autowired
    private GoodsDao goodsDao;

    @Autowired
    private GoodsImageService goodsImageService;

    @Autowired
    private ModelDao modelDao;

    @Autowired
    private ModelTypeDao modelTypeDao;

    @Override
    @Transactional(rollbackFor = Exception.class) // 新增事务注解
    public Result<Integer> addGoods(Goods goods) throws IOException {
        // 原有校验逻辑保留不动
        if (!StringUtils.hasText(goods.getGoodsName())) {
            return Result.error("商品名称不能为空");
        }
        if (goods.getPrice() == null || goods.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("商品单价必须大于0");
        }
        Integer merchantId = goods.getMerchantId();
        if (merchantId == null) {
            return Result.error("请选择商家");
        }

        BigDecimal rate = goods.getRate();
        BigDecimal price = goods.getPrice();
        BigDecimal merchantEarningRate = this.goodsDao.getMerchantEarningRate();
        BigDecimal partnerEarningRate = this.goodsDao.getThePartnerEarningRate();
        if(goods.getRate()==null || goods.getRate().compareTo(BigDecimal.ZERO)==0){
            Double merchantEarning = price.doubleValue() * merchantEarningRate.doubleValue();
            Double partnerEarning = (price.doubleValue() -merchantEarning) * partnerEarningRate.doubleValue();
            goods.setMerchantEarning(BigDecimal.valueOf(merchantEarning));
            goods.setPartnerEarning(BigDecimal.valueOf(partnerEarning));
        }else{
            Double merchantEarning = price.doubleValue() * rate.doubleValue();
            Double partnerEarning = (price.doubleValue() -merchantEarning) * partnerEarningRate.doubleValue();
            goods.setMerchantEarning(BigDecimal.valueOf(merchantEarning));
            goods.setPartnerEarning(BigDecimal.valueOf(partnerEarning));
        }



        String goodsPictureUrl = null;
        if (goods.getImg() != null && !goods.getImg().isEmpty()) {
            goodsPictureUrl = uploadUtil.uploadAvatar(goods.getImg());
            goods.setGoodsPicture(goodsPictureUrl);
        }

        // 原有插入逻辑保留
        int insertCount = goodsDao.insert(goods);

        Integer goodsId = goods.getGoodsId();
        goodsDao.addGoodsAndMerchant(goodsId,merchantId);
        if (insertCount <= 0) {
            return Result.error("商品入库失败");
        }

        // ========== 修改：处理型号关联（新增型号+关联商品） ==========
        if (goods.getModelTypes() != null && !goods.getModelTypes().isEmpty()) {
            // 第一步：新增型号，获取自增modelId
            List<Integer> modelIds = parseAndSaveModelTypeAndModel(goods.getModelTypes(), goodsId);
            System.out.println("解析后待关联的型号ID：" + modelIds);

            // 第二步：关联商品和型号
            if (!modelIds.isEmpty()) {
                Result<Integer> modelResult = goodsModelService.saveGoodsModels(goodsId, modelIds);
                if (modelResult.getCode() != 200) {
                    throw new RuntimeException("型号关联保存失败：" + modelResult.getMsg());
                }
                System.out.println("商品关联型号成功，数量：" + modelResult.getData());
            } else {
                System.out.println("无有效型号ID，跳过关联");
            }
        } else {
            System.out.println("modelTypes为空，跳过型号处理");
        }

        return Result.success(goodsId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> updateGoods(Goods goods) {
        // 基础校验
        if (goods.getGoodsId() == null) {
            return Result.error("商品ID不能为空");
        }
        Integer goodsId = goods.getGoodsId();

        BigDecimal rate = goods.getRate();
        BigDecimal price = goods.getPrice();
        BigDecimal merchantEarningRate = this.goodsDao.getMerchantEarningRate();
        BigDecimal partnerEarningRate = this.goodsDao.getThePartnerEarningRate();
        if(goods.getRate()==null || goods.getRate().compareTo(BigDecimal.ZERO)==0){
            Double merchantEarning = price.doubleValue() * merchantEarningRate.doubleValue();
            Double partnerEarning = (price.doubleValue() -merchantEarning) * partnerEarningRate.doubleValue();
            goods.setMerchantEarning(BigDecimal.valueOf(merchantEarning));
            goods.setPartnerEarning(BigDecimal.valueOf(partnerEarning));
        }else{
            Double merchantEarning = price.doubleValue() * rate.doubleValue();
            Double partnerEarning = (price.doubleValue() -merchantEarning) * partnerEarningRate.doubleValue();
            goods.setMerchantEarning(BigDecimal.valueOf(merchantEarning));
            goods.setPartnerEarning(BigDecimal.valueOf(partnerEarning));
        }


        // 1. 原有商品基础信息更新（不动）
        LambdaUpdateWrapper<Goods> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(StringUtils.hasText(goods.getGoodsName()),Goods::getGoodsName,goods.getGoodsName())
                .set(goods.getImg()!=null,Goods::getGoodsPicture,goods.getGoodsPicture())
                .set(goods.getPrice()!=null,Goods::getPrice,goods.getPrice())
                .set(goods.getMerchantEarning()!=null,Goods::getMerchantEarning,goods.getMerchantEarning())
                .set(goods.getPartnerEarning()!=null,Goods::getPartnerEarning,goods.getPartnerEarning())
                .set(StringUtils.hasText(goods.getShelfStatus()),Goods::getShelfStatus,goods.getShelfStatus())
                .set(StringUtils.hasText(goods.getStatus()),Goods::getStatus,goods.getStatus())
                .set(goods.getModelId()!=null,Goods::getModelId,goods.getModelId())
                .set(goods.getSort()!=null,Goods::getSort,goods.getSort())
                .set(StringUtils.hasText(goods.getSellingPoint()),Goods::getSellingPoint,goods.getSellingPoint())
                .set(goods.getGraphicDetails()!=null,Goods::getGraphicDetails,goods.getGraphicDetails())
                .set(StringUtils.hasText(goods.getDelflag()),Goods::getDelflag,goods.getDelflag())
                .set(goods.getGoodsTypeId()!=null,Goods::getGoodsTypeId,goods.getGoodsTypeId())
                .set(goods.getRate()!=null,Goods::getRate,goods.getRate())
                .set(goods.getGetMoneyType()!=null,Goods::getGetMoneyType,goods.getGetMoneyType())
                .set(goods.getModel()!=null,Goods::getModel,goods.getModel())
                .eq(Goods::getGoodsId,goodsId);
        int update = this.goodsDao.update(lambdaUpdateWrapper);
        if (update <= 0) {
            return Result.error("商品更新失败");
        }

        // ===================== 核心：绕开外键约束，只逻辑删+全量新增 =====================
        if (goods.getModelTypes() != null && !goods.getModelTypes().isEmpty()) {
            // 步骤1：删当前商品的 商品-规格关联表（t_goods_model）→ 只删当前商品的关联
            goodsModelService.deleteByGoodsId(goodsId);

            // 步骤2：逻辑删除当前商品关联的旧Model（不删物理数据，只改delflag）
            // 2.1 查当前商品关联的所有Model ID
            List<Integer> oldModelIds = goodsModelService.getModelIdsByGoodsId(goodsId);
            if (!oldModelIds.isEmpty()) {
                LambdaUpdateWrapper<Model> modelLogicDelWrapper = new LambdaUpdateWrapper<>();
                modelLogicDelWrapper.set(Model::getDelflag, "1") // 逻辑删除
                        .in(Model::getModelId, oldModelIds);
                modelDao.update(modelLogicDelWrapper);
            }

            // 步骤3：逻辑删除当前商品的旧ModelType
            LambdaUpdateWrapper<ModelType> typeLogicDelWrapper = new LambdaUpdateWrapper<>();
            typeLogicDelWrapper.set(ModelType::getDelflag, "1") // 给ModelType加delflag字段
                    .eq(ModelType::getGoodsId, goodsId);
            modelTypeDao.update(typeLogicDelWrapper);

            // 步骤4：复用新增逻辑，插入全新的规格（新ID，不影响旧数据）
            List<Integer> newModelIds = parseAndSaveModelTypeAndModel(goods.getModelTypes(), goodsId);

            // 步骤5：重新关联新规格（只关联新ID，和旧数据无关）
            if (!newModelIds.isEmpty()) {
                Result<Integer> modelResult = goodsModelService.saveGoodsModels(goodsId, newModelIds);
                if (modelResult.getCode() != 200) {
                    throw new RuntimeException("规格关联更新失败：" + modelResult.getMsg());
                }
            }
        }

        return Result.success(update);
    }

    private List<Integer> parseAndSaveModelTypeAndModel(Map<String, Map<String, Map<String, Object>>> modelTypes, Integer goodsId) {
        List<Integer> allModelIds = new ArrayList<>();
        if (modelTypes == null || modelTypes.isEmpty()) {
            return allModelIds;
        }

        for (Map.Entry<String, Map<String, Map<String, Object>>> typeEntry : modelTypes.entrySet()) {
            String typeName = typeEntry.getKey(); // 辣度/容量
            Map<String, Map<String, Object>> modelMap = typeEntry.getValue();

            // 1. 新增型号类型（t_modeltype）
            ModelType modelType = new ModelType();
            modelType.setModelTypeName(typeName);
            modelType.setGoodsId(goodsId);
            modelTypeDao.insert(modelType);
            Integer modelTypeId = modelType.getModelTypeId();
            System.out.println("新增型号类型成功：" + typeName + " → modelTypeId=" + modelTypeId);

            // 2. 新增型号（核心修改：添加modelPrice处理）
            List<Integer> modelIds = new ArrayList<>();
            for (Map.Entry<String, Map<String, Object>> modelEntry : modelMap.entrySet()) {
                String modelKey = modelEntry.getKey();
                Map<String, Object> modelDetail = modelEntry.getValue();

                String modelName = (String) modelDetail.get("modelName");
                String modelPicture = (String) modelDetail.get("modelPicture");
                // ===== 新增：读取modelPrice并处理 =====
                String modelPriceStr = (String) modelDetail.get("modelPrice");
                BigDecimal modelPrice = null;
                if (modelPriceStr != null && !modelPriceStr.trim().isEmpty()) {
                    // 去掉前缀"+"（比如"+1" → "1"），转换为BigDecimal
                    String cleanPrice = modelPriceStr.replace("+", "").trim();
                    try {
                        modelPrice = new BigDecimal(cleanPrice);
                    } catch (NumberFormatException e) {
                        System.out.println("型号" + modelName + "的modelPrice格式错误：" + modelPriceStr + "，忽略该价格");
                        modelPrice = null;
                    }
                }

                if (modelName == null || modelName.trim().isEmpty()) {
                    continue;
                }

                Model model = new Model();
                model.setModelName(modelName.trim());
                model.setModelPicture(modelPicture);
                // ===== 新增：设置modelPrice =====
                model.setModelPrice(modelPrice);
                model.setStatus("0");
                model.setDelflag("0");
                modelDao.insert(model);
                Integer modelId = model.getModelId();
                modelIds.add(modelId);
                allModelIds.add(modelId);
                System.out.println("新增型号成功：" + modelName + " → modelId=" + modelId + "，modelPrice=" + modelPrice);
            }

            // 3. 关联型号类型和型号
            if (!modelIds.isEmpty()) {
                modelTypeDao.insertModelType(modelTypeId, modelIds);
                System.out.println("关联型号类型[" + typeName + "]和型号成功，数量：" + modelIds.size());
            }
        }

        return allModelIds;
    }



    @Override
    public Result<IPage<Goods>> getGoodsList(Integer pageNum, Integer pageSize, String goodsName, String shelfStatus, String status, Integer merchantId) {
        // 1. 初始化分页对象
        Page<Goods> page = new Page<>(pageNum, pageSize);
        List<Integer> goodsIds;

        // 2. 动态查询商品ID
        if (merchantId == null) {
            goodsIds = this.goodsDao.getAllGoodsIds();
        } else {
            goodsIds = this.goodsDao.getGoodsIds(merchantId);
        }

        // 3. 无商品时返回空分页
        if (goodsIds.isEmpty()) {
            return Result.success(page);
        }

        // 4. 构建查询条件 (改用 QueryWrapper，且用字符串列名)
        QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("delflag", "0");

        if (StringUtils.hasText(goodsName)) {
            queryWrapper.like("goodsName", goodsName);
        }
        if (StringUtils.hasText(shelfStatus)) {
            queryWrapper.like("shelfStatus", shelfStatus);
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.like("status", status);
        }
        queryWrapper.in("goodsId", goodsIds);

        // 5. 核心修复：用 last() 方法直接拼接 ORDER BY 子句
        // 这个方法在所有版本的 QueryWrapper 中都存在
        queryWrapper.last("ORDER BY CASE WHEN status = '1' THEN 0 ELSE 1 END ASC, sort ASC");

        // 6. 执行查询
        IPage<Goods> goodsPage = this.goodsDao.selectPage(page, queryWrapper);

        // 7. 组装类型名称
        goodsPage.getRecords().forEach(goods -> {
            goods.setTypeName(this.goodsDao.getType(goods.getGoodsTypeId()));
        });

        // 8. 返回结果
        return Result.success(goodsPage);
    }


    @Override
    public Goods showGoods(Integer id) {
        // 1. 查询商品基础信息
        Goods goods = this.goodsDao.showGoods(id);
        if (goods == null) {
            return null;
        }

        // ===================== 真正支持多规格类型：全部查询、全部返回 =====================
        // 查询当前商品 所有未删除的规格类型（辣度、容量、last1、last2…全都查）
        LambdaQueryWrapper<ModelType> typeQueryWrapper = new LambdaQueryWrapper<>();
        typeQueryWrapper.eq(ModelType::getGoodsId, id)
                .eq(ModelType::getDelflag, "0")          // 只查未删除
                .orderByAsc(ModelType::getModelTypeId); // 按顺序返回

        List<ModelType> modelTypeList = modelTypeDao.selectList(typeQueryWrapper);

        // 用来装 所有规格类型（多组）
        List<Map<String, Object>> allTypeModelList = new ArrayList<>();

        // 遍历每一个规格类型，全部组装
        for (ModelType type : modelTypeList) {
            Integer typeId = type.getModelTypeId();
            String typeName = type.getModelTypeName();

            // 查询该类型下的所有规格
            List<Model> modelList = goodsDao.getModelListByModelTypeId(typeId);

            Map<String, Object> typeMap = new HashMap<>();
            typeMap.put("typename", typeName);

            // 组装该类型下的所有 model
            Map<String, Object> modelMap = new HashMap<>();
            for (int i = 0; i < modelList.size(); i++) {
                Model m = modelList.get(i);
                Map<String, Object> item = new HashMap<>();
                item.put("modelId", m.getModelId());
                item.put("modelName", m.getModelName());
                item.put("modelPicture", m.getModelPicture());
                item.put("price", m.getModelPrice() != null ? "+" + m.getModelPrice() : null);
                modelMap.put("model" + (i + 1), item);
            }

            typeMap.put("models", modelMap);
            allTypeModelList.add(typeMap);
        }

        // 把所有多组规格塞给商品对象
        goods.setModelTypesList(allTypeModelList);
        return goods;
    }

    @Override
    public Result<Integer> deleteGoods(int goodsId) {
        LambdaUpdateWrapper<Goods> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(Goods::getDelflag,"1")
                .eq(Goods::getGoodsId,goodsId);
        return Result.success(this.goodsDao.update(lambdaUpdateWrapper));
    }

    @Override
    public Result<Integer> changeGoodsShelfStatus(Integer goodsId,String shelfStatus) {
        LambdaUpdateWrapper<Goods> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(Goods::getShelfStatus,shelfStatus)
                .eq(Goods::getGoodsId,goodsId);
        return Result.success(this.goodsDao.update(lambdaUpdateWrapper));
    }

    @Override
    public Result<Integer> insertModel(Model model) {
        int insert = this.modelDao.insert(model);
        return Result.success(insert);
    }

    @Override
    public Result<List<Model>> getAlltModel() {
        LambdaQueryWrapper<Model> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Model::getDelflag,"0");
        List<Model> models = this.modelDao.selectList(lambdaQueryWrapper);
        return Result.success(models);
    }

    @Override
    public Result<Integer> updateModel(Model model) {
        LambdaUpdateWrapper<Model> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(StringUtils.hasText(model.getModelName()),Model::getModelName,model.getModelName())
                .set(model.getModelPrice()!=null&&!model.equals(""),Model::getModelPrice,model.getModelPrice())
                .set(StringUtils.hasText(model.getStatus()),Model::getStatus,model.getStatus())
                .eq(Model::getModelId,model.getModelId());
        int update = this.modelDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<Integer> insertModelType(@RequestBody ModelType modeltype) {
        System.out.println(modeltype);
        int insert = this.modelTypeDao.insert(modeltype);
        List<Integer> ids = modeltype.getModelIds();
        System.out.println(modeltype);
        int i = this.modelTypeDao.insertModelType(modeltype.getModelTypeId(),ids);
        return Result.success(insert);
    }




    /**
     * 通过商品类型id查询商品信息
     * @param goodsTypeId 商品类型id
     * @return 商品信息
     */
    @Override
    public Result<List<Goods>> getGoodsListByTypeId(Integer goodsTypeId) {
        List<Goods> goodsList = goodsDao.getGoodsListByTypeId(goodsTypeId);

        if (goodsList == null || goodsList.isEmpty()) {
            return Result.success(Collections.emptyList());
        }

        return Result.success(goodsList);
    }


    /**
     * 通过商户id查询商品信息实现
     * 该方法直接调用 DAO 层重写后的多表联查 SQL
     * @param merchantId 商户id
     * @return 商品信息封装结果
     */
    @Override
    public Result<List<GoodsInfoVo>> getGoodsListByMerchantId(Integer merchantId) {
        // 1. 业务参数校验
        if (merchantId == null) {
            return Result.error("商户ID不能为空");
        }
        // 2. 调用 DAO 层进行多表关联查询
        // 该查询已在 XML 中处理了 status='2' 和 delflag='0' 的过滤逻辑
        List<GoodsInfoVo> goodsInfoVoList = goodsDao.getGoodsListByMerchantId(merchantId);
        // 3. 返回数据处理
        if (goodsInfoVoList != null && !goodsInfoVoList.isEmpty()) {
            return Result.success(goodsInfoVoList);
        } else {
            return Result.success(Collections.emptyList());
        }
    }

     /**
      * 查询商品类型列表
      * @return 商品类型列表
      */
     @Override
     public Result<List<Goodstype>> getGoodsTypes(Integer merchantId) {
         // 1. 空值防护
         if (merchantId == null) {
             return Result.success(Collections.emptyList());
         }

         // 2. 获取原始ID（此时是["13,14,37"]，1个字符串元素）
         List<String> businessIds = this.goodsDao.getIdsByMerchanId(merchantId);
         System.out.println("原始businessIds：" + businessIds); // 打印：[13,14,37]（实际是1个元素）

         // 3. 核心修复：拆分逗号字符串为独立ID列表
         List<String> cleanBusinessIds = new ArrayList<>();
         if (!CollectionUtils.isEmpty(businessIds)) {
             // 遍历唯一的字符串元素，按逗号拆分
             String idStr = businessIds.get(0); // 取唯一的元素："13,14,37"
             if (idStr != null && !idStr.trim().isEmpty()) {
                 // 拆分成独立ID
                 String[] idArray = idStr.split(",");
                 for (String id : idArray) {
                     if (id != null && !id.trim().isEmpty()) {
                         cleanBusinessIds.add(id.trim());
                     }
                 }
             }
         }
         System.out.println("拆分后cleanBusinessIds：" + cleanBusinessIds); // 打印：[13,14,37]（3个元素）

         // 4. 空值防护
         if (cleanBusinessIds.isEmpty()) {
             return Result.success(Collections.emptyList());
         }

         // 5. 调用Mapper查询（此时传入的是3个独立ID）
         List<Goodstype> goodstypes = goodsDao.getGoodsTypes(cleanBusinessIds);

         return Result.success(goodstypes == null ? Collections.emptyList() : goodstypes);
     }




}


