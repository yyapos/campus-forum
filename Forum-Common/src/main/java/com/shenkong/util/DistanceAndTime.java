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

    @Value("${baidu.map.key}")
    private String key;

    public Map<String,String> generateOrderId(String StartLocation , String EndLocation){
        String url1 = "https://api.map.baidu.com/geocoding/v3/?address="+StartLocation+"&output=json&ak="+key;
        String url2 =  "https://api.map.baidu.com/geocoding/v3/?address="+EndLocation+"&output=json&ak="+key;
        String response = HttpUtil.get(url1);
        String response2 = HttpUtil.get(url2);
        Map<String, Double> lngAndLat = getLngAndLat(response);
        Map<String, Double> lngAndLat2 = getLngAndLat(response2);
        String Startingpoint = lngAndLat.get("lat")+","+lngAndLat.get("lng");
        String Endpoint = lngAndLat2.get("lat")+","+lngAndLat2.get("lng");
        String url3 ="https://api.map.baidu.com/directionlite/v1/riding?origin="+Startingpoint+"&destination="+Endpoint+"&ak="+key;
        String response3 = HttpUtil.get(url3);
        int totalDistance = 0;
        int totalDuration = 0;
        JSONObject routeResult = JSONObject.parseObject(response3);
        int responsestatus3 = routeResult.getIntValue("status");
        if(responsestatus3 == 0){
            if (routeResult.getIntValue("status") == 0) {
                JSONObject resultObj = routeResult.getJSONObject("result");
                JSONArray routesArray = resultObj.getJSONArray("routes");
                if (routesArray.size() > 0) {
                    JSONObject route = routesArray.getJSONObject(0);
                    // 提取总距离（米）和总时长（秒）
                    totalDistance = route.getIntValue("distance");
                    totalDuration = route.getIntValue("duration");
                }
            }
        }else {
            System.out.println("路线查询失败：" + routeResult.getString("message"));
        }
        HashMap<String, String> map = new HashMap<>();
        map.put("totalDistance", totalDistance+"米");
        map.put("totalDuration", totalDuration+"秒");
        return map;
    }

    public  Map<String,Double> getLngAndLat(String response) {
        HashMap<String, Double> map = new HashMap<>();
        JSONObject jsonObj = JSONObject.parseObject(response);
        double lng1 = 0;
        double lat2 = 0;
        if(jsonObj.getIntValue("status") == 0){
            JSONObject resultObj = jsonObj.getJSONObject("result");
            JSONObject locationObj = resultObj.getJSONObject("location");
            double lng = locationObj.getDouble("lng");
            double lat = locationObj.getDouble("lat");
            lng1 = new BigDecimal(lng).setScale(6, RoundingMode.DOWN).doubleValue();
            lat2 = new BigDecimal(lat).setScale(6, RoundingMode.DOWN).doubleValue();
        }else {
            System.out.println("路线查询失败：" + jsonObj.getString("message"));
        }
        map.put("lng",lng1);
        map.put("lat",lat2);
        return map;

    }
}
