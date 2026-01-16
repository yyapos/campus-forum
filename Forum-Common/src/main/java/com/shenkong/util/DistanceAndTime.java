package com.shenkong.util;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Component
public class DistanceAndTime {

    // 高德地图key配置
    @Value("${amap.key}")
    private String key;

    /**
     * 生成订单相关的距离和时长信息
     * @param StartLocation 起点地址
     * @param EndLocation 终点地址
     * @return 包含totalDistance(米)、totalDuration(秒)的Map
     */
    public Map<String,String> generateOrderId(String StartLocation , String EndLocation){
        // 1. 高德地理编码API：解析起点/终点地址为经纬度
        String url1 = "https://restapi.amap.com/v3/geocode/geo?address="+StartLocation+"&output=JSON&key="+key;
        String url2 =  "https://restapi.amap.com/v3/geocode/geo?address="+EndLocation+"&output=JSON&key="+key;
        System.out.println(key);
        String response = HttpUtil.get(url1);
        String response2 = HttpUtil.get(url2);

        // 2. 解析经纬度
        Map<String, Double> lngAndLat = getLngAndLat(response);
        Map<String, Double> lngAndLat2 = getLngAndLat(response2);

        // 高德路线API要求：origin/destination为 经度,纬度
        String Startingpoint = lngAndLat.get("lng")+","+lngAndLat.get("lat");
        String Endpoint = lngAndLat2.get("lng")+","+lngAndLat2.get("lat");

        // 3. 高德骑行路线规划API
        String url3 ="https://restapi.amap.com/v5/direction/bicycling?origin="+Startingpoint+"&destination="+Endpoint+"&key="+key;
        String response3 = HttpUtil.get(url3);

        int totalDistance = 0;
        int totalDuration = 0;
        JSONObject routeResult = JSONObject.parseObject(response3);
        int responsestatus3 = routeResult.getIntValue("status");

        // 4. 解析高德路线返回结果（保留原有逻辑结构，仅适配字段）
        if(responsestatus3 == 1){ // 高德status=1表示成功（百度是0）
            JSONObject resultObj = routeResult.getJSONObject("route");
            if (resultObj != null) {
                JSONArray pathsArray = resultObj.getJSONArray("paths");
                if (pathsArray.size() > 0) {
                    JSONObject path = pathsArray.getJSONObject(0);
                    // 提取总距离（米）和总时长（秒）（保留原有注释）
                    totalDistance = path.getIntValue("distance");
                    totalDuration = path.getIntValue("duration");
                }
            }
        }else {
            System.out.println("路线查询失败：" + routeResult.getString("info")); // 高德用info返回错误信息
        }

        HashMap<String, String> map = new HashMap<>();
        map.put("totalDistance", totalDistance+"米");
        map.put("totalDuration", totalDuration+"秒");
        return map;
    }

    /**
     * 解析地理编码返回结果，提取经纬度（保留原有方法名和返回值）
     * @param response API返回的JSON字符串
     * @return 包含lng(经度)、lat(纬度)的Map
     */
    public  Map<String,Double> getLngAndLat(String response) {
        HashMap<String, Double> map = new HashMap<>();
        double lng1 = 0;
        double lat2 = 0;

        JSONObject jsonObj = JSONObject.parseObject(response);
        // 高德地理编码status=1表示成功（百度是0）
        if(jsonObj.getIntValue("status") == 1){
            JSONArray geocodesArray = jsonObj.getJSONArray("geocodes");
            if (geocodesArray.size() > 0) {
                JSONObject resultObj = geocodesArray.getJSONObject(0);
                String location = resultObj.getString("location");
                if (location != null && location.contains(",")) {
                    // 高德location格式：经度,纬度（与百度相反）
                    String[] lngLatArr = location.split(",");
                    double lng = Double.parseDouble(lngLatArr[0]);
                    double lat = Double.parseDouble(lngLatArr[1]);
                    // 保留原有精度处理逻辑：保留6位小数
                    lng1 = new BigDecimal(lng).setScale(6, RoundingMode.DOWN).doubleValue();
                    lat2 = new BigDecimal(lat).setScale(6, RoundingMode.DOWN).doubleValue();
                }
            }
        }else {
            System.out.println("地理编码查询失败：" + jsonObj.getString("info")); // 高德用info返回错误信息
        }

        map.put("lng",lng1);
        map.put("lat",lat2);
        return map;
    }
}