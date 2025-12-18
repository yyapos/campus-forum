package com.shenkong.service.impl;

import cn.hutool.http.HttpUtil;
import com.shenkong.util.DistanceAndTime;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.OrderUserDao;
import com.shenkong.dto.OrderCreateDTO;
import com.shenkong.dto.OrderUserDTO;
import com.shenkong.entity.Order;
import com.shenkong.entity.OrderUserAddress;
import com.shenkong.service.OrderUserService;
import com.shenkong.util.Result;
import com.shenkong.vo.*;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.StringUtils;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class OrderUserServiceImpl implements OrderUserService {
    //直接注入高德地图key（保留原有注释格式，仅修改配置项）
    @Value("${amap.key}")
    private String amapKey;
    @Resource
    private OrderUserDao orderUserDao;

    // 注入百度地图工具类（后续需适配高德解析逻辑，见下方注释）
    @Resource
    private DistanceAndTime distanceAndTime;
    @Resource
    private StringRedisTemplate stringRedisTemplate; // 复用yml中的Redis配置
    // 类级别本地缓存：校区ID -> 经纬度（避免重复调用百度API）
    private static final Map<Integer, Map<String, Double>> SCHOOL_LAT_LNG_CACHE = new ConcurrentHashMap<>();
    //校区范围校验方法
    /**
     * 从Redis获取地址经纬度（无则调用SDK并缓存，缓存有效期7天）
     * 修改点：set(redisKey, saveStr, 7, TimeUnit.DAYS)
     */
    private Map<String, Double> getAddressLatLngFromCache(String address) throws UnsupportedEncodingException {
        String addressMd5 = md5(address);
        String redisKey = "address:latlng:" + addressMd5;
        Map<String, Double> latLngMap = new HashMap<>();

        String latLngStr = stringRedisTemplate.opsForValue().get(redisKey);
        if (latLngStr != null) {
            String[] latLngArr = latLngStr.split(",");
            latLngMap.put("lat", Double.parseDouble(latLngArr[0]));
            latLngMap.put("lng", Double.parseDouble(latLngArr[1]));
            return latLngMap;
        }

        // ======== 关键修改：用注入的amapKey替代原百度key ========
        String url = "https://restapi.amap.com/v3/geocode/geo?address=" +
                URLEncoder.encode(address, StandardCharsets.UTF_8.name()) +
                "&output=JSON&key=" + amapKey;
        String response = HttpUtil.get(url);
        latLngMap = parseAmapGeocodeResponse(response); // 替换为高德解析方法
        double lat = latLngMap.get("lat");
        double lng = latLngMap.get("lng");

        stringRedisTemplate.opsForValue().set(redisKey, lat + "," + lng, 7, TimeUnit.DAYS);

        if (lat == 0 && lng == 0) {
            stringRedisTemplate.opsForValue().set("address:invalid:" + addressMd5, "1", 30, TimeUnit.MINUTES);
            //直接返回error Map（或抛出异常）
            latLngMap.put("lat", 0.0);
            latLngMap.put("lng", 0.0);
        }
        return latLngMap;
    }

    // ======== MD5工具方法（完整保留） ========
    private String md5(String content) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            // 异常时降级：替换特殊字符，保证Key合法性
            return content.replaceAll("[^a-zA-Z0-9]", "");
        }
    }

    // ======== 校区经纬度缓存方法（完整保留，永久缓存） ========
    private String getSchoolLatLngFromCache(Integer schoolId) throws UnsupportedEncodingException {
        String redisKey = "school:latlng:" + schoolId;
        String latLngStr = stringRedisTemplate.opsForValue().get(redisKey);
        if (latLngStr != null) {
            return latLngStr;
        }

        Map<String, String> schoolInfo = orderUserDao.selectSchoolInfoBySchoolId(schoolId);
        String fullSchoolAddress = schoolInfo.get("province") + schoolInfo.get("city") + schoolInfo.get("address");
        // ======== 关键修改：用注入的amapKey ========
        String url = "https://restapi.amap.com/v3/geocode/geo?address=" +
                URLEncoder.encode(fullSchoolAddress, StandardCharsets.UTF_8.name()) +
                "&output=JSON&key=" + amapKey;
        String response = HttpUtil.get(url);
        Map<String, Double> latLngMap = parseAmapGeocodeResponse(response);
        double lat = latLngMap.get("lat");
        double lng = latLngMap.get("lng");

        if (lat != 0 && lng != 0) {
            latLngStr = lat + "," + lng;
            stringRedisTemplate.opsForValue().set(redisKey, latLngStr);
        }
        return latLngStr;
    }

    // ======== 项目启动预加载校区缓存（完整保留） ========
    @PostConstruct
    public void initSchoolLatLngCache() {
        try {
            // 查询所有未删除的校区
            List<Map<String, Object>> schoolList = orderUserDao.selectAllValidSchool(); // 注意：Map值类型改为Object
            for (Map<String, Object> school : schoolList) {
                // 直接强转Integer，避免String转换错误
                Integer schoolId = (Integer) school.get("schoolId");
                getSchoolLatLngFromCache(schoolId); // 自动存入Redis
            }
            System.out.println("校区经纬度缓存预加载完成，共缓存" + schoolList.size() + "个校区");
        } catch (Exception e) {
            System.err.println("校区缓存预加载失败：" + e.getMessage());
            e.printStackTrace(); // 打印详细堆栈，方便排查
        }
    }

    /**
     * 解析高德地理编码返回结果
     * 高德返回格式：{"geocodes":[{"location":"经度,纬度"}]}
     * 关键：高德返回 lng,lat，需转换为 lat,lng 适配原有逻辑
     */
    private Map<String, Double> parseAmapGeocodeResponse(String response) {
        Map<String, Double> latLngMap = new HashMap<>();
        latLngMap.put("lat", 0.0);
        latLngMap.put("lng", 0.0);

        try {
            // 简易JSON解析（也可替换为FastJSON/Jackson）
            if (response.contains("\"status\":\"1\"") && response.contains("\"location\":\"")) {
                int locStart = response.indexOf("\"location\":\"") + 11;
                int locEnd = response.indexOf("\"", locStart);
                String location = response.substring(locStart, locEnd);
                if (location.contains(",")) {
                    String[] lngLat = location.split(",");
                    double lng = Double.parseDouble(lngLat[0]); // 高德先返回经度
                    double lat = Double.parseDouble(lngLat[1]); // 高德后返回纬度
                    latLngMap.put("lat", lat);
                    latLngMap.put("lng", lng);
                }
            }
        } catch (Exception e) {
            System.err.println("解析高德地理编码失败：" + e.getMessage());
        }
        return latLngMap;
    }

    // ======== 校区范围校验核心方法（完整保留，依赖上述缓存方法） ========
    private Result<Object> checkSchoolRange(Integer outUserId, String pickAddress, String receiveAddress) {
        System.err.println("===== 开始执行校区校验 =====");
        // ========== 1. 强制空值校验（绝对阻断） ==========
        if (outUserId == null) {
            System.err.println("校区校验失败：用户ID为空");
            return Result.error("用户ID不能为空，禁止下单");
        }
        if (!StringUtils.hasText(pickAddress)) {
            System.err.println("校区校验失败：取件地址为空");
            return Result.error("取件地址不能为空，禁止下单");
        }
        if (!StringUtils.hasText(receiveAddress)) {
            System.err.println("校区校验失败：收件地址为空");
            return Result.error("收件地址不能为空，禁止下单");
        }

        // ========== 2. 查询用户所属校区（绝对阻断） ==========
        Integer schoolId = orderUserDao.selectSchoolIdByOutUserId(outUserId);
        if (schoolId == null) {
            System.err.println("校区校验失败：用户" + outUserId + "未查询到所属校区");
            return Result.error("未查询到用户所属校区，禁止下单");
        }

        // ========== 3. 查询校区信息（绝对阻断） ==========
        Map<String, String> schoolInfo = orderUserDao.selectSchoolInfoBySchoolId(schoolId);
        if (schoolInfo == null) {
            System.err.println("校区校验失败：校区ID" + schoolId + "信息不存在");
            return Result.error("校区信息不存在，禁止下单");
        }
        String schoolProvince = schoolInfo.get("province");
        String schoolCity = schoolInfo.get("city");
        String schoolFullAddr = schoolProvince + schoolCity + schoolInfo.get("address");
        System.err.println("用户" + outUserId + "所属校区：" + schoolProvince + schoolCity + "，地址：" + schoolFullAddr);

        // ========== 4. 兜底校验：地址必须包含校区省市（100%生效，核心阻断跨市） ==========
        boolean pickHasProvince = pickAddress.contains(schoolProvince);
        boolean pickHasCity = pickAddress.contains(schoolCity);
        boolean receiveHasProvince = receiveAddress.contains(schoolProvince);
        boolean receiveHasCity = receiveAddress.contains(schoolCity);

        System.err.println("取件地址包含校区省份：" + pickHasProvince + "，包含校区城市：" + pickHasCity);
        System.err.println("收件地址包含校区省份：" + receiveHasProvince + "，包含校区城市：" + receiveHasCity);

        if (!pickHasProvince || !pickHasCity) {
            String msg = "取件地址必须在" + schoolProvince + schoolCity + "范围内，禁止跨市下单";
            System.err.println("校区校验失败：" + msg);
            return Result.error(msg);
        }
        if (!receiveHasProvince || !receiveHasCity) {
            String msg = "收件地址必须在" + schoolProvince + schoolCity + "范围内，禁止跨市下单";
            System.err.println("校区校验失败：" + msg);
            return Result.error(msg);
        }

        // ========== 5. 智能降级的API距离校验（适配额度耗尽，不写死经纬度） ==========
        boolean isDistanceCheckSuccess = true; // 标记距离校验是否成功
        try {
            // 5.1 校区经纬度：优先读Redis缓存，无缓存则尝试调用API（而非直接判定额度耗尽）
            String schoolLatLngStr = stringRedisTemplate.opsForValue().get("school:latlng:" + schoolId);
            double schoolLat = 0.0, schoolLng = 0.0;

            // 缓存有值则直接用
            if (schoolLatLngStr != null) {
                String[] latLngArr = schoolLatLngStr.split(",");
                schoolLat = Double.parseDouble(latLngArr[0]);
                schoolLng = Double.parseDouble(latLngArr[1]);
                System.err.println("从Redis缓存读取校区经纬度：" + schoolLat + "," + schoolLng);
            } else {
                // 缓存无值 → 尝试调用API获取（额度未耗尽时能正常获取）
                System.err.println("校区经纬度无缓存，尝试调用高德API获取...");
                try {
                    schoolInfo = orderUserDao.selectSchoolInfoBySchoolId(schoolId);
                    String fullSchoolAddress = schoolInfo.get("province") + schoolInfo.get("city") + schoolInfo.get("address");
                    String url = "https://restapi.amap.com/v3/geocode/geo?address=" +
                            URLEncoder.encode(fullSchoolAddress, StandardCharsets.UTF_8.name()) +
                            "&output=JSON&key=" + amapKey;
                    String response = HttpUtil.get(url);
                    Map<String, Double> latLngMap = parseAmapGeocodeResponse(response);
                    schoolLat = latLngMap.get("lat");
                    schoolLng = latLngMap.get("lng");

                    // API调用成功：缓存经纬度（永久）
                    if (schoolLat != 0 && schoolLng != 0) {
                        schoolLatLngStr = schoolLat + "," + schoolLng;
                        stringRedisTemplate.opsForValue().set("school:latlng:" + schoolId, schoolLatLngStr);
                        System.err.println("调用高德API获取校区经纬度成功：" + schoolLat + "," + schoolLng + "（已缓存）");
                    } else {
                        System.err.println("高德API返回校区经纬度为空，跳过距离校验");
                        isDistanceCheckSuccess = false;
                    }
                } catch (Exception e) {
                    // 仅当API调用失败（额度耗尽/网络错）时，才判定为跳过
                    System.err.println("调用高德API失败（可能额度耗尽/网络错误）：" + e.getMessage() + "，跳过距离校验");
                    isDistanceCheckSuccess = false;
                }
            }

            // 5.2 只有缓存有校区经纬度，才继续校验（避免调用API消耗额度）
            if (schoolLat != 0 && schoolLng != 0) {
                // 取件地址经纬度：优先读Redis缓存，无缓存则尝试调用API
                String pickAddrMd5 = md5(pickAddress);
                String pickLatLngStr = stringRedisTemplate.opsForValue().get("address:latlng:" + pickAddrMd5);
                double pickLat = 0.0, pickLng = 0.0;

                if (pickLatLngStr != null) {
                    String[] latLngArr = pickLatLngStr.split(",");
                    pickLat = Double.parseDouble(latLngArr[0]);
                    pickLng = Double.parseDouble(latLngArr[1]);
                    System.err.println("从Redis缓存读取取件地址经纬度：" + pickLat + "," + pickLng);
                } else {
                    System.err.println("取件地址经纬度无缓存，尝试调用高德API获取...");
                    try {
                        Map<String, Double> latLngMap = getAddressLatLngFromCache(pickAddress); // 复用原有缓存方法
                        pickLat = latLngMap.get("lat");
                        pickLng = latLngMap.get("lng");
                        if (pickLat == 0 || pickLng == 0) {
                            System.err.println("高德API返回取件地址经纬度为空，跳过距离校验");
                            isDistanceCheckSuccess = false;
                        } else {
                            System.err.println("调用高德API获取取件地址经纬度成功：" + pickLat + "," + pickLng + "（已缓存7天）");
                        }
                    } catch (Exception e) {
                        System.err.println("调用高德API失败：" + e.getMessage() + "，跳过取件地址距离校验");
                        isDistanceCheckSuccess = false;
                    }
                }

                // 收件地址经纬度：优先读Redis缓存，无缓存则尝试调用API
                String receiveAddrMd5 = md5(receiveAddress);
                String receiveLatLngStr = stringRedisTemplate.opsForValue().get("address:latlng:" + receiveAddrMd5);
                double receiveLat = 0.0, receiveLng = 0.0;

                if (receiveLatLngStr != null) {
                    String[] latLngArr = receiveLatLngStr.split(",");
                    receiveLat = Double.parseDouble(latLngArr[0]);
                    receiveLng = Double.parseDouble(latLngArr[1]);
                    System.err.println("从Redis缓存读取收件地址经纬度：" + receiveLat + "," + receiveLng);

                    // 校验缓存的经纬度是否为无效值
                    if (receiveLat == 0.0 || receiveLng == 0.0) {
                        String msg = "收件地址经纬度解析无效（0.0,0.0），无法校验距离范围，禁止下单";
                        System.err.println("校区校验失败：" + msg);
                        return Result.error(msg);
                    }
                }else {
                    System.err.println("收件地址经纬度无缓存，尝试调用高德API获取...");
                    try {
                        Map<String, Double> latLngMap = getAddressLatLngFromCache(receiveAddress);
                        receiveLat = latLngMap.get("lat");
                        receiveLng = latLngMap.get("lng");
                        if (receiveLat == 0 || receiveLng == 0) {
                            String msg = "高德API返回收件地址经纬度为空，无法校验距离范围，禁止下单";
                            System.err.println("校区校验失败：" + msg);
                            return Result.error(msg);
                        }
                    } catch (Exception e) {
                        System.err.println("调用高德API失败：" + e.getMessage());
                        return Result.error("收件地址解析失败，禁止下单"); // ✅ 改为直接返回失败，而非跳过
                    }
                }

                // 5.3 只有所有经纬度都有值，才计算距离（1500米阈值）
                if (isDistanceCheckSuccess && pickLat != 0 && pickLng != 0 && receiveLat != 0 && receiveLng != 0) {
                    int pickDistance = calculateStraightDistance(schoolLat, schoolLng, pickLat, pickLng);
                    int receiveDistance = calculateStraightDistance(schoolLat, schoolLng, receiveLat, receiveLng);
                    System.err.println("取件地址距校区：" + pickDistance + "米，收件地址距校区：" + receiveDistance + "米");

                    if (pickDistance > 1500 || receiveDistance > 1500) {
                        String msg = String.format("仅支持校区周边1500米内下单！取件地址距校区%s米，收件地址距校区%s米", pickDistance, receiveDistance);
                        System.err.println("校区校验失败：" + msg);
                        return Result.error(msg);
                    }
                    if (!isDistanceCheckSuccess) {
                        String msg = "无法完成距离校验（API额度耗尽/经纬度无效），禁止下单";
                        System.err.println("校区校验失败：" + msg);
                        return Result.error(msg);
                    }
                }
            }

        } catch (Exception e) {
            // 任意异常（API额度耗尽/网络错误/解析失败），都跳过距离校验
            System.err.println("高德API调用异常（大概率额度耗尽）：" + e.getMessage() + "，跳过距离校验，仅保留省市校验");
        }

        // 所有校验通过（或距离校验降级）
        System.err.println("校区校验通过：地址在" + schoolProvince + schoolCity + "范围内（高德API额度耗尽，跳过1500米距离校验）");
        return Result.success();
    }

    // ======== 工具方法：计算两点直线距离（完整保留） ========
    private int calculateStraightDistance(double lat1, double lng1, double lat2, double lng2) {
        final double EARTH_RADIUS = 6371000; // 地球半径（米）
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double a = radLat1 - radLat2;
        double b = Math.toRadians(lng1) - Math.toRadians(lng2);
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a/2),2) +
                Math.cos(radLat1)*Math.cos(radLat2)*Math.pow(Math.sin(b/2),2)));
        s = s * EARTH_RADIUS;
        return (int) Math.round(s);
    }

    /**
     * 解析距离字符串（例："1200米" → 1200；"0米"/空 → 0）
     */
    private int parseDistance(String distanceStr) {
        if (distanceStr == null || !distanceStr.contains("米")) {
            return Integer.MAX_VALUE; // 解析失败视为超出范围
        }
        try {
            String numPart = distanceStr.replace("米", "").trim();
            int distance = Integer.parseInt(numPart);
            // 新增：0米判定为解析失败
            if (distance == 0) {
                return Integer.MAX_VALUE;
            }
            return distance;
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }
    /**
     * 核心：计算timeRange（sendTime值）和骑行距离
     * @param pickAddress 取件地址
     * @param receiveAddress 收件地址
     * @param orderTime 下单时间
     * @return Map：key=timeRange（时间范围）、distance（骑行距离）、isValid（是否有效）
     * 判定跨城市/0米距离等异常场景，避免返回无效数据
     */
    private Map<String, Object> calculateTimeRangeAndDistance(String pickAddress, String receiveAddress, LocalDateTime orderTime) {
        Map<String, Object> resultMap = new HashMap<>();
        // 兜底值（默认+30分钟，距离空）
        String defaultTimeRange = getDefaultTimeRange(orderTime);
        resultMap.put("timeRange", defaultTimeRange);
        resultMap.put("distance", "");
        resultMap.put("isValid", true); // 标记是否为有效路线
        resultMap.put("errorMsg", "");  // 异常提示信息

        // 地址/时间为空，直接返回兜底值（标记为无效）
        if (!StringUtils.hasText(pickAddress) || !StringUtils.hasText(receiveAddress) || orderTime == null) {
            resultMap.put("isValid", false);
            resultMap.put("errorMsg", "取件/收件地址不能为空");
            return resultMap;
        }

        try {
            // 1. 调用高德地图工具类，获取骑行时间和距离（已适配高德）
            Map<String, String> baiduResult = distanceAndTime.generateOrderId(pickAddress, receiveAddress); // 工具类已适配高德
            String totalDurationStr = baiduResult.get("totalDuration"); // 格式："XXX秒"
            String totalDistanceStr = baiduResult.get("totalDistance"); // 格式："XXX米"

            // 2. 判定异常场景：跨城市/距离0米/时间无效
            boolean isCrossCity = isCrossCity(pickAddress, receiveAddress); // 跨城市判定
            boolean isDistanceInvalid = "0米".equals(totalDistanceStr) || totalDistanceStr == null; // 距离无效
            boolean isDurationInvalid = totalDurationStr == null || !totalDurationStr.endsWith("秒") || "0秒".equals(totalDurationStr); // 时间无效

            if (isCrossCity) {
                // 跨城市直接标记无效
                resultMap.put("isValid", false);
                resultMap.put("errorMsg", "暂不支持跨城市配送路线计算");
                return resultMap;
            }
            if (isDistanceInvalid || isDurationInvalid) {
                // 距离/时间无效标记
                resultMap.put("isValid", false);
                resultMap.put("errorMsg", "地址无法解析/距离过近，无法计算有效配送路线");
                return resultMap;
            }

            // 3. 处理距离（直接返回高德结果）
            resultMap.put("distance", totalDistanceStr);

            // 4. 处理时间范围（骑行时间+5分钟）
            int totalDuration = Integer.parseInt(totalDurationStr.replace("秒", ""));
            int rideMinute = totalDuration / 60; // 秒转分钟（取整）
            // 额外判定：骑行时间过短（<1分钟）也标记无效
            if (rideMinute <= 0) {
                resultMap.put("isValid", false);
                resultMap.put("errorMsg", "配送地址距离过近，无法计算有效配送时间");
                return resultMap;
            }
            int finalDeliverMinute = rideMinute + 5; // 骑行时间+5分钟冗余

            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            String orderTimePart = orderTime.format(timeFormatter);
            LocalDateTime finalTime = orderTime.plusMinutes(finalDeliverMinute);
            String finalTimePart = finalTime.format(timeFormatter);
            resultMap.put("timeRange", orderTimePart + "-" + finalTimePart);
        } catch (Exception e) {
            e.printStackTrace(); // 异常时保留兜底值
            resultMap.put("isValid", false);
            resultMap.put("errorMsg", "路线计算失败：" + e.getMessage());
        }
        return resultMap;
    }
    /**
     * 兜底方法：返回固定+30分钟的时间范围
     */
    private String getDefaultTimeRange(LocalDateTime orderTime) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        String start = orderTime.format(fmt);
        String end = orderTime.plusMinutes(30).format(fmt);
        return start + "-" + end;
    }

    /**
     * 简易判定是否跨城市（纯字符串解析，不依赖第三方API/工具类）
     * @param addr1 取件地址
     * @param addr2 收件地址
     * @return true=跨城市，false=同城市
     */
    private boolean isCrossCity(String addr1, String addr2) {
        if (!StringUtils.hasText(addr1) || !StringUtils.hasText(addr2)) {
            return false;
        }
        // 提取城市关键词（匹配XX市/直辖市）
        String city1 = extractCityFromAddress(addr1);
        String city2 = extractCityFromAddress(addr2);
        // 城市为空/不一致则判定为跨城市
        return !StringUtils.hasText(city1) || !StringUtils.hasText(city2) || !city1.equals(city2);
    }

    /**
     * 从地址中提取城市名称（简易版）
     * @param addr 地址字符串
     * @return 城市名称（如"石家庄市"、"北京市"）
     */
    private String extractCityFromAddress(String addr) {
        // 匹配直辖市（北京/上海/天津/重庆）
        if (addr.contains("北京")) return "北京";
        if (addr.contains("上海")) return "上海";
        if (addr.contains("天津")) return "天津";
        if (addr.contains("重庆")) return "重庆";
        // 匹配XX市格式（如石家庄市、郑州市）
        int cityIndex = addr.indexOf("市");
        if (cityIndex > 0) {
            // 向前截取2-4个字符（匹配"石家庄市"等）
            int startIndex = Math.max(0, cityIndex - 3);
            return addr.substring(startIndex, cityIndex + 1);
        }
        return "";
    }

    /**
     * 查询用户默认地址
     */
    @Override
    public Result<Object> getDefaultAddressByOutUserId(Integer outUserId) {
        try {
            if (outUserId == null) {
                return Result.error("用户ID不能为空");
            }
            Integer exists = orderUserDao.checkOutUserIdExists(outUserId);
            if (exists == null || exists == 0) {
                return Result.error("用户ID（outUserId=" + outUserId + "）不存在");
            }
            List<OrderUserDTO> data = orderUserDao.selectDefaultAddressByOutUserId(outUserId);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("查询默认地址失败：" + e.getMessage());
        }
    }

    /**
     * 分页查询用户地址（纯XML实现）
     */
    @Override
    public Result<IPage<OrderUserDTO>> getAddressByOutUserIdWithPage(Integer outUserId, Integer pageNum, Integer pageSize) {
        try {
            if (outUserId == null) {
                return Result.error("用户ID不能为空");
            }
            Integer exists = orderUserDao.checkOutUserIdExists(outUserId);
            if (exists == null || exists == 0) {
                return Result.error("用户ID（outUserId=" + outUserId + "）不存在");
            }
            pageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
            pageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;

            IPage<OrderUserDTO> page = new Page<>(pageNum, pageSize);
            IPage<OrderUserDTO> resultPage = orderUserDao.selectAddressByOutUserIdWithPage(page, outUserId);
            return Result.success(resultPage);
        } catch (Exception e) {
            return Result.error("分页查询地址失败：" + e.getMessage());
        }
    }

    /**
     * 处理发货信息
     */
    @Override
    public Result<OrderUserDTO> handleDeliveryInfo(Map<String, Object> paramMap) {
        try {
            // 1. 提取参数
            Integer outUserId = (Integer) paramMap.get("outUserId");
            String contactName = (String) paramMap.get("contactName");
            String contactTel = (String) paramMap.get("contactTel");
            String contactAddress = (String) paramMap.get("contactAddress");
            Integer isSave = (Integer) paramMap.get("isSave");

            // 2. 参数校验
            if (outUserId == null) return Result.error("用户ID不能为空");
            if (!StringUtils.hasText(contactName)) return Result.error("联系人姓名不能为空");
            if (!StringUtils.hasText(contactTel)) return Result.error("联系人手机号不能为空");
            if (!StringUtils.hasText(contactAddress)) return Result.error("联系人地址不能为空");

            // 3. 校验用户存在
            Integer exists = orderUserDao.checkOutUserIdExists(outUserId);
            if (exists == null || exists == 0) {
                return Result.error("用户ID（outUserId=" + outUserId + "）不存在");
            }

            // 4. 手机号脱敏
            String desensitizedTel = contactTel.length() >= 7
                    ? contactTel.substring(0, 3) + "****" + contactTel.substring(contactTel.length() - 4)
                    : contactTel;

            // 5. 构造返回DTO
            OrderUserDTO resultDTO = new OrderUserDTO();
            resultDTO.setContactName(contactName);
            resultDTO.setDesensitizedTel(desensitizedTel);
            resultDTO.setContactAddress(contactAddress);
            resultDTO.setOutUserAddressId(null); // 未插入则为null

            // 6. 勾选存入地址簿则入库（修复ID类型转换）
            if (isSave != null && isSave == 1) {
                Map<String, Object> insertParam = new HashMap<>();
                insertParam.put("outUserId", outUserId);
                insertParam.put("contactName", contactName);
                insertParam.put("contactTel", contactTel);
                insertParam.put("contactAddress", contactAddress);

                // 执行插入（XML实现自增ID回写）
                orderUserDao.insertOutUserAddress(insertParam);

                // 先转为BigInteger，再转Integer（解决类型转换异常）
                Object idObj = insertParam.get("outUserAddressId");
                Integer addressId = null;
                if (idObj != null) {
                    if (idObj instanceof BigInteger) {
                        addressId = ((BigInteger) idObj).intValue(); // BigInteger转Integer
                    } else if (idObj instanceof Integer) {
                        addressId = (Integer) idObj; // 兼容Integer类型
                    }
                }

                // 校验插入结果
                if (addressId == null || addressId <= 0) {
                    return Result.error("地址存入地址簿失败");
                }
                resultDTO.setOutUserAddressId(addressId);
            }

            // 7. 返回结果
            return Result.success(resultDTO);
        } catch (Exception e) {
            return Result.error("处理发货信息失败：" + e.getMessage());
        }
    }

    /**
     * 编辑地址核心逻辑
     */
    @Override
    public Result<IPage<OrderUserDTO>> editAddress(Map<String, Object> paramMap) {
        try {
            // 1. 提取请求参数
            Integer outUserAddressId = (Integer) paramMap.get("outUserAddressId");
            String contactAddress = (String) paramMap.get("contactAddress");
            String doorNumber = (String) paramMap.get("doorNumber");
            String contactName = (String) paramMap.get("contactName");
            String contactTel = (String) paramMap.get("contactTel");
            Integer isSave = (Integer) paramMap.get("isSave");
            Integer pageNum = (Integer) paramMap.get("pageNum");
            Integer pageSize = (Integer) paramMap.get("pageSize");

            // 2. 校验必填参数
            if (outUserAddressId == null) {
                return Result.error("地址ID（outUserAddressId）不能为空");
            }
            if (isSave == null) {
                return Result.error("是否存入地址簿（isSave）不能为空");
            }

            // 3. 校验地址ID是否存在 + 查询原始地址详情
            OrderUserAddress originalAddress = orderUserDao.selectAddressDetailById(outUserAddressId);
            if (originalAddress == null) {
                return Result.error("地址ID（outUserAddressId=" + outUserAddressId + "）不存在");
            }
            Integer outUserId = originalAddress.getOutUserId();

            // 4. 内存中合并修改字段（不管isSave是否为1，先合并）
            OrderUserAddress modifiedAddress = new OrderUserAddress();
            // 复制原始字段
            BeanUtils.copyProperties(originalAddress, modifiedAddress);
            // 覆盖前端传递的修改字段（传哪个改哪个）
            if (StringUtils.hasText(contactAddress)) {
                modifiedAddress.setContactAddress(contactAddress);
            }
            if (StringUtils.hasText(doorNumber)) {
                modifiedAddress.setDoorNumber(doorNumber);
            }
            if (StringUtils.hasText(contactName)) {
                modifiedAddress.setContactName(contactName);
            }
            if (StringUtils.hasText(contactTel)) {
                modifiedAddress.setContactTel(contactTel);
            }

            // 5. 勾选存入地址簿（isSave=1）则执行数据库修改
            if (isSave == 1) {
                Map<String, Object> updateParam = new HashMap<>();
                updateParam.put("outUserAddressId", outUserAddressId);
                if (StringUtils.hasText(contactAddress)) updateParam.put("contactAddress", contactAddress);
                if (StringUtils.hasText(doorNumber)) updateParam.put("doorNumber", doorNumber);
                if (StringUtils.hasText(contactName)) updateParam.put("contactName", contactName);
                if (StringUtils.hasText(contactTel)) updateParam.put("contactTel", contactTel);

                int updateCount = orderUserDao.updateAddress(updateParam);
                if (updateCount <= 0) {
                    return Result.error("地址修改失败，请重试");
                }
            }

            // 6. 分页查询该用户的全部地址（数据库原始数据）
            pageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
            pageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
            IPage<OrderUserDTO> page = new Page<>(pageNum, pageSize);
            IPage<OrderUserDTO> pageResult = orderUserDao.selectAddressByOutUserIdWithPage(page, outUserId);

            // 7. 替换分页列表中对应地址ID的数据为「合并后」的修改数据
            List<OrderUserDTO> finalRecords = pageResult.getRecords().stream().map(dto -> {
                if (dto.getOutUserAddressId().equals(outUserAddressId)) {
                    // 重新构造DTO：使用合并后的字段 + 脱敏手机号 + 拼接地址
                    OrderUserDTO newDto = new OrderUserDTO();
                    newDto.setOutUserAddressId(modifiedAddress.getOutUserAddressId());
                    newDto.setContactName(modifiedAddress.getContactName());
                    // 手机号脱敏
                    String desensitizedTel = modifiedAddress.getContactTel().length() >= 7
                            ? modifiedAddress.getContactTel().substring(0, 3) + "****" + modifiedAddress.getContactTel().substring(modifiedAddress.getContactTel().length() - 4)
                            : modifiedAddress.getContactTel();
                    newDto.setDesensitizedTel(desensitizedTel);
                    // 拼接地址+门牌号
                    newDto.setContactAddress(String.join("-",
                            Optional.ofNullable(modifiedAddress.getContactAddress()).orElse(""),
                            Optional.ofNullable(modifiedAddress.getDoorNumber()).orElse("")
                    ).replaceAll("^-|-$", "")); // 去除首尾多余的-
                    return newDto;
                }
                return dto;
            }).collect(Collectors.toList());
            pageResult.setRecords(finalRecords);

            // 8. 返回结果
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error("编辑地址失败：" + e.getMessage());
        }
    }

    /**
     * 删除地址
     */
    @Override
    public Result<Object> deleteAddress(Map<String, Object> paramMap) {
        try {
            // 1. 提取参数
            Integer outUserAddressId = (Integer) paramMap.get("outUserAddressId");

            // 2. 校验必填参数
            if (outUserAddressId == null) {
                return Result.error("地址ID（outUserAddressId）不能为空");
            }

            // 3. 校验地址是否存在（未删除状态）
            Integer addressExists = orderUserDao.selectCountByAddressId(outUserAddressId);
            if (addressExists == null || addressExists == 0) {
                return Result.error("地址ID（outUserAddressId=" + outUserAddressId + "）不存在或已删除");
            }

            // 4. 执行逻辑删除（更新delflag='1'）
            int deleteCount = orderUserDao.deleteAddressById(outUserAddressId);
            if (deleteCount <= 0) {
                return Result.error("地址删除失败，请重试");
            }

            // 5. 返回成功结果
            return Result.success("地址删除成功");
        } catch (Exception e) {
            return Result.error("删除地址失败：" + e.getMessage());
        }
    }

    /**
     * 创建订单核心逻辑（事务控制，保证两表插入原子性）
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<OrderCreateVO> createOrder(OrderCreateDTO dto) {
        try {
            // 1. 执行校区范围校验（新增API兜底+缓存）
            Result<Object> schoolCheckResult = checkSchoolRange(dto.getOutUserId(), dto.getPickAddress(), dto.getReceiveAddress());
            if (schoolCheckResult.getCode() != 200) { // ✅ 正确判断：非200即为校验失败
                System.err.println("【拦截成功】校验不通过，阻止订单创建：" + schoolCheckResult.getMsg());
                return Result.error(schoolCheckResult.getMsg());
            }

            // 2. 原有基础参数校验（保留不变）
            if (dto.getOutUserId() == null) {
                return Result.error("用户ID（outUserId）不能为空");
            }
            if (!StringUtils.hasText(dto.getPickName())) {
                return Result.error("取件人姓名（pickName）不能为空");
            }
            if (!StringUtils.hasText(dto.getPickAddress())) {
                return Result.error("取件地址（pickAddress）不能为空");
            }
            if (!StringUtils.hasText(dto.getPickTel())) {
                return Result.error("取件人电话（pickTel）不能为空");
            }
            if (!StringUtils.hasText(dto.getReceiveName())) {
                return Result.error("收件人姓名（receiveName）不能为空");
            }
            if (!StringUtils.hasText(dto.getReceiveAddress())) {
                return Result.error("收件地址（receiveAddress）不能为空");
            }
            if (!StringUtils.hasText(dto.getReceiveTel())) {
                return Result.error("收件人电话（receiveTel）不能为空");
            }
            if (!StringUtils.hasText(dto.getServiceName())) {
                return Result.error("订单名称（serviceName）不能为空");
            }
            if (dto.getPaymentAmount() == null || dto.getPaymentAmount().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("付款金额（paymentAmount）必须大于0");
            }
            if (dto.getOrderDetailsType() == null || (dto.getOrderDetailsType() != 0 && dto.getOrderDetailsType() != 1)) {
                return Result.error("订单类型（orderDetailsType）必须为0（帮我送）或1（帮我取）");
            }
            if (!StringUtils.hasText(dto.getIsSetVolume())) {
                return Result.error("是否设置体积（isSetVolume）不能为空");
            }
            if ("1".equals(dto.getIsSetVolume())) {
                if (dto.getDlength() == null || dto.getDlength().compareTo(BigDecimal.ZERO) <= 0) {
                    return Result.error("设置体积时，长度（dlength）必须大于0");
                }
                if (dto.getWidth() == null || dto.getWidth().compareTo(BigDecimal.ZERO) <= 0) {
                    return Result.error("设置体积时，宽度（width）必须大于0");
                }
                if (dto.getHeight() == null || dto.getHeight().compareTo(BigDecimal.ZERO) <= 0) {
                    return Result.error("设置体积时，高度（height）必须大于0");
                }
            }

            // 3. 原有订单创建逻辑（保留不变）
            String orderNum = generateOrderNum();
            BigDecimal runRate = orderUserDao.selectCommissionRateByName("跑腿类");
            if (runRate == null) {
                return Result.error("未配置跑腿类分佣比例");
            }
            String commissionName = dto.getOrderDetailsType() == 0 ? "代寄快递" : "代取快递";
            BigDecimal typeRate = orderUserDao.selectCommissionRateByName(commissionName);
            if (typeRate == null) {
                return Result.error("未配置" + commissionName + "分佣比例");
            }
            BigDecimal serviceProfit = dto.getPaymentAmount().multiply(runRate).multiply(typeRate).setScale(2, BigDecimal.ROUND_HALF_UP);
            BigDecimal partnerRate = orderUserDao.selectPartnerRate();
            if (partnerRate == null) {
                return Result.error("未配置合伙人费率");
            }
            BigDecimal partnerProfit = dto.getPaymentAmount().multiply(partnerRate).setScale(2, BigDecimal.ROUND_HALF_UP);
            BigDecimal platformProfit = dto.getPaymentAmount().subtract(serviceProfit).subtract(partnerProfit).setScale(2, BigDecimal.ROUND_HALF_UP);

            Order order = new Order();
            order.setOrderNum(orderNum);
            order.setOrderTime(LocalDateTime.now());
            order.setPaymentAmount(dto.getPaymentAmount());
            order.setAddress(dto.getOrderDetailsType() == 0 ? dto.getPickAddress() : dto.getReceiveAddress());
            order.setOrderStatus("1");
            order.setServiceProfit(serviceProfit);
            order.setPartnerProfit(partnerProfit);
            order.setPlatformProfit(platformProfit);
            order.setMerchantProfit(null);
            order.setServiceStaffName(null);
            order.setOutUserName(dto.getOrderDetailsType() == 0 ? dto.getPickName() : dto.getReceiveName());
            order.setServiceName(dto.getServiceName());
            order.setMerchantName(null);
            order.setDelflag("0");
            order.setMerchantId(null);
            order.setServiceStaffId(null);
            order.setOutUserId(dto.getOutUserId());
            orderUserDao.insertOrder(order);
            Integer orderId = order.getOrderId();
            if (orderId == null || orderId <= 0) {
                return Result.error("订单插入失败");
            }

            Map<String, Object> detailParam = new HashMap<>();
            detailParam.put("orderId", orderId);
            detailParam.put("pickName", dto.getPickName());
            detailParam.put("pickAddress", dto.getPickAddress());
            detailParam.put("pickTel", dto.getPickTel());
            detailParam.put("receiveName", dto.getReceiveName());
            detailParam.put("receiveAddress", dto.getReceiveAddress());
            detailParam.put("receiveTel", dto.getReceiveTel());
            detailParam.put("serviceStaffTel", null);
            detailParam.put("payWay", "在线支付");
            detailParam.put("orderDetailsType", dto.getOrderDetailsType());
            detailParam.put("weight", dto.getWeight());
            detailParam.put("dlength", dto.getIsSetVolume().equals("1") ? dto.getDlength() : null);
            detailParam.put("width", dto.getIsSetVolume().equals("1") ? dto.getWidth() : null);
            detailParam.put("height", dto.getIsSetVolume().equals("1") ? dto.getHeight() : null);
            detailParam.put("isSetVolume", dto.getIsSetVolume());
            orderUserDao.insertOrderDetails(detailParam);

            OrderCreateVO vo = new OrderCreateVO();
            BeanUtils.copyProperties(dto, vo);
            vo.setOrderId(orderId);
            vo.setOrderNum(orderNum);
            vo.setOrderTime(order.getOrderTime());
            vo.setPayWay("在线支付");
            vo.setPaymentAmount(dto.getPaymentAmount());
            vo.setServiceStaffName(null);
            vo.setServiceStaffTel(null);

            return Result.success(vo);
        } catch (Exception e) {
            return Result.error("创建订单失败：" + e.getMessage());
        }
    }
    /**
     * 生成订单编号：ORDER+yyyyMMddHHmmss+6位随机数
     */
    private String generateOrderNum() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timeStr = LocalDateTime.now().format(formatter);
        Random random = new Random();
        int randomNum = random.nextInt(900000) + 100000; // 6位随机数
        return "ORDER" + timeStr + randomNum;
    }

    /**
     * 查询用户的全部服务人员订单（分组返回帮我送/帮我取）
     */
    @Override
    public Result<Map<String, Object>> getStaffOrderByOutUserId(Map<String, Object> paramMap) {
        try {
            // 1. 解析参数
            Integer outUserId = null;
            if (paramMap.get("outUserId") != null) {
                outUserId = paramMap.get("outUserId") instanceof Integer
                        ? (Integer) paramMap.get("outUserId")
                        : Integer.parseInt(paramMap.get("outUserId").toString());
            }
            Integer pageNum = 1;
            if (paramMap.get("pageNum") != null) {
                pageNum = paramMap.get("pageNum") instanceof Integer
                        ? (Integer) paramMap.get("pageNum")
                        : Integer.parseInt(paramMap.get("pageNum").toString());
                pageNum = pageNum < 1 ? 1 : pageNum;
            }
            Integer pageSize = 10;
            if (paramMap.get("pageSize") != null) {
                pageSize = paramMap.get("pageSize") instanceof Integer
                        ? (Integer) paramMap.get("pageSize")
                        : Integer.parseInt(paramMap.get("pageSize").toString());
                pageSize = pageSize < 1 ? 10 : (pageSize > 100 ? 100 : pageSize);
            }

            // 2. 参数校验
            if (outUserId == null) {
                return Result.error("用户ID（outUserId）不能为空");
            }

            // 3. 分页查询订单
            IPage<OrderStaffVO> page = new Page<>(pageNum, pageSize);
            IPage<OrderStaffVO> orderPage = orderUserDao.selectStaffOrderByOutUserId(page, outUserId);
            List<OrderStaffVO> orderList = orderPage.getRecords();

            // 4. 处理字段格式化
            orderList.forEach(vo -> {
                vo.setOrderTimeStr();          // 格式化订单时间
                vo.setOrderDetailsTypeDesc();  // 设置订单类型描述
//                vo.generateSendTime();         // 兜底生成sendTime（实际会被覆盖）
            });

            // 5. 构造分页Map
            Map<String, Object> pageResult = new LinkedHashMap<>();
            pageResult.put("records", orderList);    // 订单列表（第一）
            pageResult.put("total", orderPage.getTotal());  // 总条数（第二）
            pageResult.put("current", orderPage.getCurrent()); // 当前页（第三）
            pageResult.put("pages", orderPage.getPages());   // 总页数（第四）
            pageResult.put("size", orderPage.getSize());     // 每页条数（第五）

            return Result.success(pageResult);
        } catch (NumberFormatException e) {
            return Result.error("参数格式错误：outUserId/pageNum/pageSize必须为整数");
        } catch (Exception e) {
            return Result.error("查询服务人员订单失败：" + e.getMessage());
        }
    }

    /**
     * 根据orderId查询订单详情
     */
    @Override
    public Result<OrderDetailVO> getOrderDetailByOrderId(Integer orderId) {
        try {
            // 1. 参数校验
            if (orderId == null) {
                return Result.error("订单ID（orderId）不能为空");
            }

            // 2. 查询订单详情
            OrderDetailVO orderDetail = orderUserDao.selectOrderDetailByOrderId(orderId);
            if (orderDetail == null) {
                return Result.error("未查询到该订单（orderId=" + orderId + "）");
            }

            //查询订单所属用户ID，校验校区范围
            Integer outUserId = orderUserDao.selectOutUserIdByOrderId(orderId);
            if (outUserId != null) {
                Result<Object> schoolCheckResult = checkSchoolRange(outUserId, orderDetail.getPickAddress(), orderDetail.getReceiveAddress());
                if (schoolCheckResult.getCode() != 200) {
                    return Result.error(schoolCheckResult.getMsg());
                }
            }

            //原路线计算 + sendTime/distance赋值
            /*
            Map<String, Object> timeDistanceMap = calculateTimeRangeAndDistance(
                    orderDetail.getPickAddress(),
                    orderDetail.getReceiveAddress(),
                    orderDetail.getOrderTime()
            );
            boolean isValid = (boolean) timeDistanceMap.get("isValid");
            if (!isValid) {
                return Result.error((String) timeDistanceMap.get("errorMsg"));
            }
            orderDetail.setSendTime((String) timeDistanceMap.get("timeRange"));
            orderDetail.setDistance((String) timeDistanceMap.get("distance"));
            */

            return Result.success(orderDetail);
        } catch (Exception e) {
            return Result.error("查询订单详情失败：" + e.getMessage());
        }
    }
    /**
     * 更新订单状态为3，并查询详情
     */
    @Override
    public Result<OrderDetailVO> updateStatusTo3AndQuery(Integer orderId) {
        try {
            // 1. 参数校验
            if (orderId == null) {
                return Result.error("订单ID（orderId）不能为空");
            }

            // 2. 更新订单状态：1→3
            int updateCount = orderUserDao.updateOrderStatusTo3(orderId);
            if (updateCount == 0) {
                return Result.error("更新失败！订单不存在/状态非1/已删除");
            }

            // 3. 查询更新后的订单详情
            OrderDetailVO orderDetail = orderUserDao.selectOrderDetailWithStatusName(orderId);
            if (orderDetail == null) {
                return Result.error("更新成功，但未查询到订单详情");
            }

            // 4.校区范围校验
            Integer outUserId = orderUserDao.selectOutUserIdByOrderId(orderId);
            if (outUserId != null) {
                Result<?> schoolCheckResult = checkSchoolRange(outUserId, orderDetail.getPickAddress(), orderDetail.getReceiveAddress());
                if (schoolCheckResult.getCode() != 0) {
                    return Result.error(schoolCheckResult.getMsg());
                }
            }

            //路线计算和字段赋值（解决set方法找不到问题）
            /*
            Map<String, Object> timeDistanceMap = calculateTimeRangeAndDistance(
                    orderDetail.getPickAddress(),
                    orderDetail.getReceiveAddress(),
                    orderDetail.getOrderTime()
            );
            boolean isValid = (boolean) timeDistanceMap.get("isValid");
            if (!isValid) {
                return Result.error((String) timeDistanceMap.get("errorMsg"));
            }
            orderDetail.setSendTime((String) timeDistanceMap.get("timeRange"));
            orderDetail.setDistance((String) timeDistanceMap.get("distance"));
            */

            return Result.success(orderDetail);
        } catch (Exception e) {
            return Result.error("更新并查询订单失败：" + e.getMessage());
        }
    }

    /**
     * 查询待支付的订单
     */
    @Override
    public Result<Map<String, Object>> getOrderListByOutUserIdAndStatus1(Map<String, Object> paramMap) {
        try {
            Integer outUserId = null;
            if (paramMap.get("outUserId") != null) {
                outUserId = paramMap.get("outUserId") instanceof Integer
                        ? (Integer) paramMap.get("outUserId")
                        : Integer.parseInt(paramMap.get("outUserId").toString());
            }
            Integer pageNum = 1;
            if (paramMap.get("pageNum") != null) {
                pageNum = paramMap.get("pageNum") instanceof Integer
                        ? (Integer) paramMap.get("pageNum")
                        : Integer.parseInt(paramMap.get("pageNum").toString());
                pageNum = pageNum < 1 ? 1 : pageNum;
            }
            Integer pageSize = 10;
            if (paramMap.get("pageSize") != null) {
                pageSize = paramMap.get("pageSize") instanceof Integer
                        ? (Integer) paramMap.get("pageSize")
                        : Integer.parseInt(paramMap.get("pageSize").toString());
                pageSize = pageSize < 1 ? 10 : (pageSize > 100 ? 100 : pageSize);
            }

            if (outUserId == null) {
                return Result.error("用户ID（outUserId）不能为空");
            }

            // 分页查询订单（原有逻辑保留）
            IPage<OrderListByOutUserIdVO> page = new Page<>(pageNum, pageSize);
            IPage<OrderListByOutUserIdVO> orderPage = orderUserDao.selectOrderListByOutUserIdAndStatus1(page, outUserId);
            List<OrderListByOutUserIdVO> orderList = orderPage.getRecords();

            // ========== 注释：原sendTime/distance赋值逻辑 ==========
            /*
            orderList.forEach(vo -> {
                vo.setOrderDetailsTypeDesc();
                Map<String, Object> timeDistanceMap = calculateTimeRangeAndDistance(
                        vo.getPickAddress(),
                        vo.getReceiveAddress(),
                        vo.getOrderTime()
                );
                boolean isValid = (boolean) timeDistanceMap.get("isValid");
                if (isValid) {
                    vo.setSendTime((String) timeDistanceMap.get("timeRange"));
                    vo.setDistance((String) timeDistanceMap.get("distance"));
                } else {
                    vo.setSendTime("路线无法计算");
                    vo.setDistance((String) timeDistanceMap.get("errorMsg"));
                }
            });
            */
            // 仅保留订单类型描述设置
            orderList.forEach(vo -> {
                vo.setOrderTimeStr();          // 格式化订单时间
                vo.setOrderDetailsTypeDesc();  // 设置订单类型描述
            });
            // 构造分页Map（原有逻辑保留）
            Map<String, Object> pageResult = new LinkedHashMap<>();
            pageResult.put("records", orderList);
            pageResult.put("total", orderPage.getTotal());
            pageResult.put("current", orderPage.getCurrent());
            pageResult.put("pages", orderPage.getPages());
            pageResult.put("size", orderPage.getSize());

            return Result.success(pageResult);
        } catch (NumberFormatException e) {
            return Result.error("参数格式错误：outUserId/pageNum/pageSize必须为整数");
        } catch (Exception e) {
            return Result.error("查询订单列表失败：" + e.getMessage());
        }
    }

    /**
     * 查询待收货的订单
     */
    @Override
    public Result<Map<String, Object>> getOrderListByOutUserIdAndStatus2(Map<String, Object> paramMap) {
        try {
            Integer outUserId = null;
            if (paramMap.get("outUserId") != null) {
                outUserId = paramMap.get("outUserId") instanceof Integer
                        ? (Integer) paramMap.get("outUserId")
                        : Integer.parseInt(paramMap.get("outUserId").toString());
            }
            Integer pageNum = 1;
            if (paramMap.get("pageNum") != null) {
                pageNum = paramMap.get("pageNum") instanceof Integer
                        ? (Integer) paramMap.get("pageNum")
                        : Integer.parseInt(paramMap.get("pageNum").toString());
                pageNum = pageNum < 1 ? 1 : pageNum;
            }
            Integer pageSize = 10;
            if (paramMap.get("pageSize") != null) {
                pageSize = paramMap.get("pageSize") instanceof Integer
                        ? (Integer) paramMap.get("pageSize")
                        : Integer.parseInt(paramMap.get("pageSize").toString());
                pageSize = pageSize < 1 ? 10 : (pageSize > 100 ? 100 : pageSize);
            }

            if (outUserId == null) {
                return Result.error("用户ID（outUserId）不能为空");
            }

            IPage<OrderListByOutUserIdVO> page = new Page<>(pageNum, pageSize);
            IPage<OrderListByOutUserIdVO> orderPage = orderUserDao.selectOrderListByOutUserIdAndStatus2(page, outUserId);
            List<OrderListByOutUserIdVO> orderList = orderPage.getRecords();

            // ========== 注释：原sendTime/distance赋值 ==========
            /*
            orderList.forEach(vo -> {
                vo.setOrderDetailsTypeDesc();
                Map<String, Object> timeDistanceMap = calculateTimeRangeAndDistance(
                        vo.getPickAddress(),
                        vo.getReceiveAddress(),
                        vo.getOrderTime()
                );
                boolean isValid = (boolean) timeDistanceMap.get("isValid");
                if (isValid) {
                    vo.setSendTime((String) timeDistanceMap.get("timeRange"));
                    vo.setDistance((String) timeDistanceMap.get("distance"));
                } else {
                    vo.setSendTime("路线无法计算");
                    vo.setDistance((String) timeDistanceMap.get("errorMsg"));
                }
            });
            */
            orderList.forEach(vo -> {
                vo.setOrderTimeStr();          // 格式化订单时间
                vo.setOrderDetailsTypeDesc();  // 设置订单类型描述
            });

            Map<String, Object> pageResult = new LinkedHashMap<>();
            pageResult.put("records", orderList);
            pageResult.put("total", orderPage.getTotal());
            pageResult.put("current", orderPage.getCurrent());
            pageResult.put("pages", orderPage.getPages());
            pageResult.put("size", orderPage.getSize());

            return Result.success(pageResult);
        } catch (NumberFormatException e) {
            return Result.error("参数格式错误：outUserId/pageNum/pageSize必须为整数");
        } catch (Exception e) {
            return Result.error("查询orderStatus=2的订单列表失败：" + e.getMessage());
        }
    }


    /**
     * 查询已完成的订单
     */
    @Override
    public Result<Map<String, Object>> getOrderListByOutUserIdAndStatus4(Map<String, Object> paramMap) {
        try {
            Integer outUserId = null;
            if (paramMap.get("outUserId") != null) {
                outUserId = paramMap.get("outUserId") instanceof Integer
                        ? (Integer) paramMap.get("outUserId")
                        : Integer.parseInt(paramMap.get("outUserId").toString());
            }
            Integer pageNum = 1;
            if (paramMap.get("pageNum") != null) {
                pageNum = paramMap.get("pageNum") instanceof Integer
                        ? (Integer) paramMap.get("pageNum")
                        : Integer.parseInt(paramMap.get("pageNum").toString());
                pageNum = pageNum < 1 ? 1 : pageNum;
            }
            Integer pageSize = 10;
            if (paramMap.get("pageSize") != null) {
                pageSize = paramMap.get("pageSize") instanceof Integer
                        ? (Integer) paramMap.get("pageSize")
                        : Integer.parseInt(paramMap.get("pageSize").toString());
                pageSize = pageSize < 1 ? 10 : (pageSize > 100 ? 100 : pageSize);
            }

            if (outUserId == null) {
                return Result.error("用户ID（outUserId）不能为空");
            }

            IPage<OrderListByOutUserIdVO> page = new Page<>(pageNum, pageSize);
            IPage<OrderListByOutUserIdVO> orderPage = orderUserDao.selectOrderListByOutUserIdAndStatus4(page, outUserId);
            List<OrderListByOutUserIdVO> orderList = orderPage.getRecords();

            // ========== 注释：原sendTime/distance赋值 ==========
            /*
            orderList.forEach(vo -> {
                vo.setOrderDetailsTypeDesc();
                Map<String, Object> timeDistanceMap = calculateTimeRangeAndDistance(
                        vo.getPickAddress(),
                        vo.getReceiveAddress(),
                        vo.getOrderTime()
                );
                boolean isValid = (boolean) timeDistanceMap.get("isValid");
                if (isValid) {
                    vo.setSendTime((String) timeDistanceMap.get("timeRange"));
                    vo.setDistance((String) timeDistanceMap.get("distance"));
                } else {
                    vo.setSendTime("路线无法计算");
                    vo.setDistance((String) timeDistanceMap.get("errorMsg"));
                }
            });
            */
            orderList.forEach(vo -> {
                vo.setOrderTimeStr();          // 格式化订单时间
                vo.setOrderDetailsTypeDesc();  // 设置订单类型描述
            });

            Map<String, Object> pageResult = new LinkedHashMap<>();
            pageResult.put("records", orderList);
            pageResult.put("total", orderPage.getTotal());
            pageResult.put("current", orderPage.getCurrent());
            pageResult.put("pages", orderPage.getPages());
            pageResult.put("size", orderPage.getSize());

            return Result.success(pageResult);
        } catch (NumberFormatException e) {
            return Result.error("参数格式错误：outUserId/pageNum/pageSize必须为整数");
        } catch (Exception e) {
            return Result.error("查询orderStatus=4的订单列表失败：" + e.getMessage());
        }
    }
}