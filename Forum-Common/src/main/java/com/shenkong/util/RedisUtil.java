package com.shenkong.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/11/11  12:14
 * @Version: 1.0
 */
@Component
public class RedisUtil {

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 存值 key-value
     */
    public void setValue(String key,Object value){
        this.redisTemplate.opsForValue().set(key,value);
    }

    /**
     * 存在过期时间
     */
    public void setValueEx(String key,Object value,long time){
        this.redisTemplate.opsForValue().set(key,value,time, TimeUnit.SECONDS);
    }

    /**
     * 如果存在，则不插入
     *
     */
    public void setValueIfAbsent(String key,Object value){
        this.redisTemplate.opsForValue().setIfAbsent(key,value);
    }


    /**
     * 根据可获取值
     * @param key
     * @return
     */
    public Object getValue(String key){
        return this.redisTemplate.opsForValue().get(key);
    }

    public void setList(String key, List<Object> value){
        //TODO 如果需要验证重复。 List<String>
        //从这个方法中验证列表中的内容是否存在，key是已经存在的。如何去获取已经已经存在的列表中的值
        List<Object> list = getAllList(key);
        List<Object> reduce1 = value.stream().filter(item -> !list.contains(item)).collect(Collectors.toList());
        if(!reduce1.isEmpty()){
            this.redisTemplate.opsForList().rightPushAll(key,reduce1);
        }

    }
    public List<Object> getAllList(String key){
        return this.redisTemplate.opsForList().range(key,0,-1);
    }

    public Object getAllListObject(String key){
        return this.redisTemplate.opsForList().range(key,0,-1);
    }

    public Object getPage(String key, Long pageIndex,Long pageSize){
        pageIndex = (pageIndex - 1) * pageSize;
        return this.redisTemplate.opsForList().range(key,pageIndex,pageSize);
    }

    public boolean containsKey(String key){
        return this.redisTemplate.hasKey(key);
    }

    /**
     * 在方法 中 可以通过...的方式允许传入单值或者多个参数。】
     * 传入时可以使用，隔开或者使用数组
     * @param key
     * @param value
     */
    public void setSetList(String key, Object... value){
        this.redisTemplate.opsForSet().add(key,value);
    }

    public Object getSetList(String key){
        return this.redisTemplate.opsForSet().members(key);
    }

    public Object getSetList(String key,String key2){
        return this.redisTemplate.opsForSet().intersect(key,key2);
    }

    //TODO 删除某个key
    public boolean delKey(String key){
        boolean flag = this.redisTemplate.delete(key);
        return flag;
    }

}
