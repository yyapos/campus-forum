# 校邦手 (Campus-Forum) 开发文档

> 一站式校园服务协同平台 — 技术架构与开发指南

---

## 一、项目概述

**校邦手**是一款基于 Spring Boot 3.5.7 + MyBatis-Plus 构建的一站式校园服务协同平台，支持用户、商家、合伙人、骑手、管理员**五大角色**协同运作，涵盖校园社交、活动管理、电商交易、外卖配送、微信支付等核心业务模块。

### 1.1 基本信息

| 项目 | 说明 |
|------|------|
| **项目名称** | Campus-Forum（校邦手） |
| **GroupId** | com.shenkong |
| **Java版本** | JDK 17 |
| **Spring Boot** | 3.5.7 |
| **构建工具** | Maven（多模块） |
| **数据库** | MySQL 8.0 |
| **ORM框架** | MyBatis-Plus 3.5.7 |
| **缓存** | Redis |
| **安全框架** | Spring Security 6 + JWT |

### 1.2 项目特色

- 🔐 **RBAC 权限模型**：用户→角色→权限→菜单四级联动，支持动态权限校验
- 👥 **多角色体系**：管理员、用户、商家、合伙人、骑手，各自独立认证体系
- 💰 **微信支付集成**：JSAPI 支付 + 支付回调 + 批量订单状态更新
- 🗺️ **高德地图集成**：位置定位、距离计算、附近商家推荐
- 📊 **多维度统计**：平台流水、商家日/月/年报表、品类销售统计
- ⏱️ **Redis 过期监听**：订单超时自动取消机制

---

## 二、项目架构

### 2.1 模块划分

```
campus-forum/
├── Forum-Common/          # 公共工具模块
│   └── com.shenkong.util
│       ├── JwtHelper         # JWT 令牌生成/验证/解析
│       ├── RedisUtil         # Redis 操作工具
│       ├── Result            # 统一响应封装
│       ├── DistanceAndTime   # 高德地图距离/时间计算
│       ├── FileUploadUtil    # 文件上传工具
│       ├── QrCodeUtil        # 二维码生成
│       ├── WxAesDecryptUtil  # 微信 AES 解密
│       └── UploadUtil        # 图片上传工具
│
├── Forum-Pojo/            # 数据对象模块
│   └── com.shenkong
│       ├── entity/           # 数据库实体（50+ 张表）
│       ├── dto/              # 数据传输对象（60+ 个）
│       └── vo/               # 视图展示对象（50+ 个）
│
└── Forum-Server/          # 主服务模块
    └── com.shenkong
        ├── controller/       # 控制器层（48 个 Controller）
        ├── service/          # 服务接口层（50+ 个 Service）
        │   └── impl/         # 服务实现层（50+ 个 ServiceImpl）
        ├── dao/              # 数据访问层（50+ 个 Dao/Mapper）
        ├── config/           # 配置类（WebMvc/Redis/Page/RiderFilter）
        ├── security/         # 安全认证模块
        ├── filter/           # JWT 过滤器（用户/商家/合伙人/骑手）
        ├── listener/         # Redis 过期监听器
        ├── exception/        # 全局异常处理
        └── pay/              # 微信支付工具类
```

### 2.2 分层架构图

```
┌─────────────────────────────────────────────────┐
│                  前端层 (Vue3/小程序)              │
├─────────────────────────────────────────────────┤
│                  控制器层 (Controller)            │
│   48 个 Controller，RESTful API                 │
├─────────────────────────────────────────────────┤
│                  安全过滤层 (Filter)              │
│   4 个 JWT 过滤器 + 动态权限管理器                │
├─────────────────────────────────────────────────┤
│                  业务服务层 (Service)             │
│   50+ 个 Service 接口 + 实现类                   │
├─────────────────────────────────────────────────┤
│                  数据访问层 (Dao/Mapper)          │
│   MyBatis-Plus BaseMapper + 自定义 SQL          │
├─────────────────────────────────────────────────┤
│                  数据库与缓存                     │
│   MySQL 8.0 + Redis + Druid 连接池              │
└─────────────────────────────────────────────────┘
```

---

## 三、核心技术栈

### 3.1 依赖一览

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.5.7 | 核心框架 |
| MyBatis-Plus | 3.5.7 | ORM + 分页 |
| Spring Security | 6.x | 认证授权 |
| jjwt | 0.12.4 | JWT 令牌 |
| Redis | Lettuce | 缓存 + 用户状态 + 分布式锁 |
| Druid | 1.2.20 | 数据库连接池 |
| MySQL | 8.0.33 | 关系型数据库 |
| Fastjson | 1.2.83 | JSON 序列化 |
| Lombok | 1.18.30 | 代码简化 |
| Hutool | 5.8.16 | 通用工具集 |
| ZXing | 3.5.1 | 二维码生成 |
| OkHttp | 4.12.0 | HTTP 客户端 |
| WebFlux | — | 响应式 HTTP（微信 API 调用） |
| wechatpay-java | 0.2.17 | 微信支付 V3 API |
| BouncyCastle | 1.70 | 加密算法支持 |

---

## 四、数据库设计

### 4.1 核心数据表（50+ 张）

#### 用户与权限
| 表名 | 说明 |
|------|------|
| `user` | 普通用户 |
| `outuser` | 外部用户（小程序用户） |
| `role` | 角色表 |
| `user_role` | 用户-角色关联 |
| `menu` | 菜单/权限表 |
| `role_menu` | 角色-菜单关联 |
| `identity` | 身份/角色类型 |

#### 内容社交
| 表名 | 说明 |
|------|------|
| `post` | 帖子 |
| `post_picture` | 帖子图片 |
| `comment` | 评论 |
| `activity` | 活动 |
| `activity_comment` | 活动评论 |
| `activity_picture` | 活动图片 |
| `activitydetails` | 活动详情（报名记录） |
| `notice` | 系统通知 |
| `p_notice` | 合伙人通知 |
| `usual_notice` | 日常公告 |

#### 电商商城
| 表名 | 说明 |
|------|------|
| `goods` | 商品 |
| `goods_image` | 商品图片 |
| `goods_model` | 商品型号/SKU |
| `goodstype` | 商品品类（两级分类） |
| `shop_car` | 购物车 |
| `shop_car_and_goods` | 购物车-商品关联 |
| `model` | 规格模板 |
| `model_type` | 规格类型 |

#### 交易支付
| 表名 | 说明 |
|------|------|
| `order` | 订单主表 |
| `order_user_address` | 用户收货地址 |
| `pay` | 支付记录 |
| `pay_history` | 支付历史 |
| `commission` | 佣金记录 |
| `withdrawal` | 提现记录 |

#### 商家与合伙人
| 表名 | 说明 |
|------|------|
| `merchant` | 商家 |
| `merchant_rate` | 商家评分 |
| `merchantdailytotal` | 商家日流水 |
| `partner` | 合伙人 |
| `school` | 学校 |

#### 配送骑手
| 表名 | 说明 |
|------|------|
| `rider` | 骑手 |
| `rider_image` | 骑手证件图片 |
| `rider_order` | 骑手接单记录 |
| `rider_notice` | 骑手通知 |
| `t_rider_rule` | 骑手规则 |

#### 统计分析
| 表名 | 说明 |
|------|------|
| `platform` | 平台账户 |
| `platformdailytotal` | 平台日汇总 |
| `goodstypedailytotal` | 品类日销售统计 |
| `servicestaff` | 服务人员 |
| `servicestaffdailytotal` | 服务人员日统计 |

---

## 五、安全认证体系

### 5.1 多角色认证架构

本项目实现了 **4 套独立的 JWT 认证体系**：

```
请求 → ┌──────────────────────────────────┐
       │  RiderTokenFilter      (骑手)     │
       │  JwtPartnerTokenFilter (合伙人)   │
       │  JwtMerchantTokenFilter(商家)     │
       │  JwtAuthenticationTokenFilter(管理员/用户) │
       └──────────────────────────────────┘
                    ↓
       ┌──────────────────────────────────┐
       │  DynamicAuthorizationManager     │
       │  (动态 RBAC 权限校验)             │
       └──────────────────────────────────┘
```

### 5.2 JWT 令牌设计

**Token 结构 (Payload)：**
```json
{
  "userId": 1001,
  "clientType": "admin",  // admin | merchant | partner | rider
  "iat": 1718000000,
  "exp": 1718001800
}
```

**关键配置：**
```yaml
config:
  jwt:
    secret: abcdefghijklmnopqrstuvwxyzABCDEF
    expire: 1800  # 30分钟过期
```

### 5.3 RBAC 动态权限

权限模型链路：**用户 → 角色 → 菜单权限 → 接口匹配**

1. 用户登录后，从数据库查询角色和权限列表
2. 权限信息存入 Redis（key: `login:user:{userId}`）
3. `DynamicAuthorizationManager` 拦截请求，通过 URL 匹配所需权限
4. 超级管理员（`*:*:*` 权限）直接放行

### 5.4 多端登录态管理

| 端 | Token Header | Redis Key | 认证主体 |
|----|-------------|-----------|---------|
| 管理后台 | `token` | `login:user:{userId}` | UserLogin |
| 商家端 | `token` | `login:merchant:{merchantId}` | MerchantLogin |
| 合伙人端 | `token` | — | PartnerLogin |
| 骑手端 | `riderToken` | — | Rider 自定义认证 |

---

## 六、核心业务模块

### 6.1 帖子社交模块

**Controller:** `PostController` → `PostServiceimpl`

**核心功能：**
- 帖子 CRUD（发布/查看/编辑/删除）
- 点赞/取消点赞
- 转发/取消转发
- 热门帖子（按点赞数排序）
- 帖子详情（含图片列表）
- 按学校统计帖子数/用户数

**API 列表：**
```
GET    /post/showAllPost       — 查询全部帖子（分页+搜索）
GET    /post/showMyPost        — 我的帖子
GET    /post/showHotPost       — 热门帖子
POST   /post/addPost           — 发布帖子
POST   /post/updatePost        — 更新帖子状态（审核/删除）
GET    /post/getPostById       — 帖子详情（含图片）
GET    /post/deletePost?id=    — 逻辑删除帖子
GET    /post/likePost          — 点赞
GET    /post/unlikePost        — 取消点赞
GET    /post/sharePost         — 转发
GET    /post/unsharePost       — 取消转发
GET    /post/getPostAndUserMessage — 学校维度统计
```

**数据特点：**
- 逻辑删除（`delflag=0/1`）
- 帖子状态：0-待审核, 1-已发布
- 点赞记录存 `like` 关联表，异步更新 `likeNum` 计数器

### 6.2 活动管理模块

**Controller:** `ActivityController` + `ActivitydetailsController` + `ActivityCommentController` + `ActivityPictureController`

**核心功能：**
- 活动发布/编辑（含图片批量上传）
- 活动报名/取消报名
- 活动评论
- 我创建的活动/我报名的活动
- 管理员活动管理（审核、状态控制）

**关键设计：**
- 活动状态自动管理（通过 `Activitydetails` 记录报名人数）
- 图片支持批量上传，独立存储到 `activity_picture` 表

### 6.3 电商商城模块

**商品管理：**

| Controller | 功能 |
|-----------|------|
| `GoodsController` | 商品 CRUD、上下架 |
| `GoodstypeController` | 两级品类管理（树形结构） |
| `ShopCarController` | 购物车 |
| `ShopCarAndGoodsController` | 购物车-商品关联 |

**商品品类树形结构：**
```
GoodstypeServiceImpl:
  1. 查询 preId=0 的顶级分类
  2. 根据顶级 ID 批量查子级分类
  3. DTO 转 VO 构建树形结构返回前端
```

### 6.4 订单与支付模块

**Controller:** `OrderController` → `OrderServiceImpl`

**订单流程：**
```
下单 → 待支付(1) → 已支付/待接单(3) → 配送中 → 已完成
                  ↘ 超时取消(通过 Redis 过期监听)
```

**微信支付：**

| API | 说明 |
|-----|------|
| `GET /wx/pay?payBatchNum=` | 发起 JSAPI 支付 |
| `POST /wx/notify` | 支付异步回调 |

**支付流程：**
1. 前端下单 → 生成 `payBatchNum`（批次号，多个订单可合并支付）
2. 后端调用微信支付 API 生成预支付参数
3. 用户支付完成 → 微信回调 `POST /wx/notify`
4. 回调解密验证 → 批量更新订单状态为 3（待接单）
5. Redis `ORDER_CONFIRM:{orderId}` Key 设置过期时间，过期自动取消

**订单超时取消机制：**
```java
// RedisKeyExpirationListener
// 监听 ORDER_CONFIRM:xxx Key 过期事件
// 仅当 orderStatus=1 且 delflag=0 时才取消
```

### 6.5 骑手配送模块

**Controller:** `RiderController` + `RiderOrderController` + `RiderUserController`

**核心功能：**
- 骑手注册/审核
- 附近订单查询（基于高德地图距离计算）
- 接单/取货/送达状态流转
- 骑手收入统计

**独立认证：** 骑手端有独立的 Token 过滤器 `RiderTokenFilter`

### 6.6 统计分析模块

| Controller | 功能 |
|-----------|------|
| `PlatformFlowController` | 平台流水统计 |
| `RevenueController` | 收入统计 |
| `CategoryStatController` | 品类销售统计 |
| `StaffFlowStatController` | 服务人员流水统计 |
| `PartnerCountController` | 合伙人数据统计 |
| `MerchantdailytotalController` | 商家日汇总 |

**统计维度：**
- 日/月/年流水
- 按品类/商家/学校/服务人员分组
- 7 日收入趋势

### 6.7 高德地图集成

**配置：**
```yaml
amap:
  key: af67fbe5cd8e8b32a403045a95c71f78
```

**功能实现 (`DistanceAndTime.java`)：**
- 经纬度 → 地址描述（逆地理编码）
- 两点间驾车距离计算
- 两点间预计时间计算
- 附近商家按距离排序

### 6.8 微信小程序集成

**Controller:** `WeixinController`

**功能：**
- 微信登录（code → openid）
- 手机号解密（AES）
- 用户信息同步

---

## 七、配置说明

### 7.1 环境配置

项目支持多环境配置，通过 `spring.profiles.active` 切换：

| 文件 | 环境 |
|------|------|
| `application.yml` | 公共配置 + profile 选择 |
| `application-dev.yml` | 开发环境（本地 MySQL+Redis） |
| `application-prod.yml` | 生产环境 |

### 7.2 开发环境数据库

```yaml
# application-dev.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campusdb
    username: root
    password: 123456
  data:
    redis:
      host: localhost
      port: 6379
      database: 15
      password: admin
```

### 7.3 文件上传

```yaml
file:
  upload:
    base-path: ${user.dir}     # 项目根目录
    sub-dir: images/campus     # 图片子目录
    access-path: /images/partners/
    default-avatar: /images/partners/default-avatar.png
```

图片目录：`activityImg/`（活动图片）、`postImg/`（帖子图片）、`images/`（静态资源）

---

## 八、启动说明

### 8.1 前置条件

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- IntelliJ IDEA / VS Code

### 8.2 启动步骤

```bash
# 1. 克隆项目
git clone <repository-url>
cd campus-forum

# 2. 初始化数据库
# 在 MySQL 中创建 campusdb 数据库，导入 SQL 脚本

# 3. 修改配置
# 编辑 Forum-Server/src/main/resources/application-dev.yml
# 设置正确的数据库和 Redis 连接信息

# 4. Maven 编译
mvn clean install -DskipTests

# 5. 启动服务
cd Forum-Server
mvn spring-boot:run
# 或直接在 IDEA 中运行 ForumServerApplication.java
```

服务启动后访问: `http://localhost:8001`

### 8.3 默认端口

| 服务 | 端口 |
|------|------|
| 校邦手 API | 8001 |

---

## 九、API 接口概览

### 9.1 接口分类统计

| 模块 | Controller 数量 | 主要功能 |
|------|:---:|------|
| 用户认证 | 3 | 登录/注册/Token刷新 |
| 帖子社交 | 2 | 帖子/评论 CRUD |
| 活动管理 | 4 | 活动/报名/评论/图片 |
| 电商商品 | 5 | 商品/品类/购物车/型号 |
| 订单支付 | 4 | 订单/支付/退款 |
| 商家管理 | 4 | 商家/评分/日统计 |
| 骑手配送 | 4 | 骑手/接单/配送 |
| 合伙人 | 2 | 合伙人/统计 |
| 统计分析 | 6 | 平台/品类/人员流水 |
| 系统管理 | 5 | 菜单/角色/字典/通知 |
| 其他 | 9 | 学校/地址/微信等 |

---

## 十、关键设计模式与最佳实践

### 10.1 统一响应格式

```json
{
  "code": 200,
  "msg": "success",
  "data": { }
}
```

所有 Controller 通过 `Result<T>` 封装返回。

### 10.2 MyBatis-Plus 最佳实践

- **LambdaQueryWrapper** 进行类型安全的动态查询
- **分页插件** 通过 `Page<T>` 对象统一分页
- **逻辑删除** 字段 `delflag` 手动控制（非 MP 自动逻辑删除）
- **批量查询优化**：先查主数据，再批量查关联数据，避免 N+1 问题

### 10.3 事务管理

使用 `@EnableTransactionManagement` + `@Transactional` 保证关键业务原子性：
- 帖子发布 + 图片关联（同一事务）
- 支付回调 + 订单状态更新
- 购物车下单 + 库存扣减

### 10.4 Redis 应用场景

| 场景 | Key 格式 | 说明 |
|------|---------|------|
| 用户登录态 | `login:user:{userId}` | 存储 UserLogin 对象 |
| 商家登录态 | `login:merchant:{id}` | 存储 MerchantLogin 对象 |
| 订单确认计时 | `ORDER_CONFIRM:{orderId}` | 过期自动取消订单 |
| 权限缓存 | (MenuService 动态加载) | URL→权限映射 |

---

## 十一、注意事项

> ⚠️ **安全提醒：**
> - 生产环境部署前务必更换 `application.yml` 中的 JWT Secret
> - 微信支付 `key`、`privateKeyPath` 证书需妥善保管
> - 高德地图 API Key 需替换为自己的密钥
> - 数据库密码不应使用 `123456`
> - `application-dev.yml` 已在 `.gitignore` 中配置排除

> 📝 **代码规范：**
> - 部分 Controller 使用 `@RequestMapping` 而非更语义化的 `@GetMapping/@PostMapping`
> - 部分接口参数使用 `@RequestParam` 而非 `@RequestBody`（RESTful 风格改进空间）
> - `PostController.getPostById` 强制转换为实现类，建议在接口中声明

---

## 十二、项目统计

| 指标 | 数量 |
|------|:---:|
| Java 源文件 | 250+ |
| Controller 类 | 48 |
| Service 接口 | 52 |
| Service 实现类 | 50 |
| Dao/Mapper | 52 |
| MyBatis XML | 40+ |
| Entity 实体 | 50+ |
| DTO 对象 | 60+ |
| VO 对象 | 50+ |
| 数据库表 | 50+ |

---

*文档生成时间：2026-06-21*
*项目：Campus-Forum（校邦手）v0.0.1-SNAPSHOT*
