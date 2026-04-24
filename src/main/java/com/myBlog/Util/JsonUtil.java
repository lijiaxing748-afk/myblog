package com.myBlog.Util;

import cn.hutool.json.JSONUtil;

import java.util.List;
import java.util.Map;

public class JsonUtil {
    public static String toJson(Object obj){
        return JSONUtil.toJsonStr(obj);
    }
    public static <T> T fromJson(String json,Class<T> classofT){
        return JSONUtil.toBean(json,classofT);
    }
    public static <T>List<T>  fromJsonToList(String json,Class<T> elementType){
        return JSONUtil.toList(json,elementType);
    }
    public static <K,V> Map<K,V> fromJsonToMap(String json,Class<K> keyType, Class<V> valueType){
        return JSONUtil.toBean(json,Map.class);
    }
    public static boolean isValidJson(String json){
        try{
            JSONUtil.parse(json);
            return  true;
        } catch (Exception e){
            return false;
        }
    }
}
