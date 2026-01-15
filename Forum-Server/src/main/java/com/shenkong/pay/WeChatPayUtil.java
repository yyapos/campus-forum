package com.shenkong.pay;

import lombok.Data;
import okhttp3.HttpUrl;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

@Data
public class WeChatPayUtil {
    //一下参数转成JSON字符串
    //小程序appid
    private String appid;
    //商品描述
    private String description;
    private String mchid;

    //回调通知地址
    private String notify_url;
    //订单号
    private String out_trade_no;
    private Amount amount;
    private Payer payer;



    public static Map<String,Object> httpRequestPay(String outputStr, Map<String,Object> params,String nonceStr,long timestamp){
        // 创建SSLContext
        StringBuffer buffer=null;
        String res = null;
        String requestUrl = "https://api.mch.weixin.qq.com/v3/pay/transactions/jsapi";
        String requestMethod = "POST";
        try{

            URL url = new URL(requestUrl);
            HttpUrl httpUrl = HttpUrl.parse(requestUrl);
            //TODO 生成签名认证信息
            res = AuthorizationHeaderUtil.getSign(params.get("mchid").toString(),"POST",httpUrl,outputStr,(String)params.get("serialno"),nonceStr,timestamp);
//            System.out.println(res);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//            System.out.println();
//            String auth = params.get("schema")+"\n"+res;
//            auth = auth.replace("\n","");
//            System.out.println("WECHATPAY2-SHA256-RSA2048 "+res);
//            Map<String,String> header = new HashMap<>();
//            header.put("Authorization","WECHATPAY2-SHA256-RSA2048 "+res);
//            header.put("Content-Type","application/json");
//            header.put("Accept","application/json");
//            HttpRequest content = HttpRequest.post(requestUrl)
//                                        .addHeaders(header)
//                                        .body(outputStr);

            System.out.println(res);
            conn.setRequestProperty("Authorization","WECHATPAY2-SHA256-RSA2048 "+res);
            conn.setRequestProperty("Content-type","application/json");
            conn.setRequestProperty("Accept","application/json");
            conn.setRequestMethod(requestMethod);
            conn.setDoOutput(true);
            conn.setDoInput(true);
            conn.connect();
            //往服务器端写内容
            if(null != outputStr){
                OutputStream os=conn.getOutputStream();
                os.write(outputStr.getBytes("utf-8"));
                os.close();
            }
            // 读取服务器端返回的内容
            InputStream is = conn.getInputStream();
            InputStreamReader isr = new InputStreamReader(is, "utf-8");
            BufferedReader br = new BufferedReader(isr);
            buffer = new StringBuffer();
            String line = null;
            while ((line = br.readLine()) != null) {
                buffer.append(line);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        Map<String,Object> result = new HashMap<>();
        result.put("response",buffer.toString());
        result.put("sign",res);
        return result;
    }
}
