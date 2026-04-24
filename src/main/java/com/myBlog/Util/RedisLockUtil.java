package com.myBlog.Util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

import static cn.hutool.core.thread.ThreadUtil.sleep;

@Component
public class RedisLockUtil {
    @Autowired
    private RedisTemplate<String,String> redisTemplate;
    private static final String LOCK_PREFIX="lock:";
    private static final long EXPIRATION_TIME=30;
    public boolean acquireLock(String lockKey,long expirationTime){
        String LockName=LOCK_PREFIX+lockKey;
        Boolean success=redisTemplate.opsForValue().setIfAbsent(LockName,"locked",expirationTime, TimeUnit.SECONDS);
        return success!=null&&success;
    }
    public boolean acquireLock(String lockKey){
        return  acquireLock(lockKey,EXPIRATION_TIME);
    }
    public boolean releaseLock(String lockKey){
        String lockName=LOCK_PREFIX+lockKey;
        return redisTemplate.delete(lockKey);
    }
    public boolean tryAcquireLock(String lockKey,long timeout,long expirationTime){
        long startTime=System.currentTimeMillis();
        while(System.currentTimeMillis()-startTime<timeout*1000){
            if(acquireLock(lockKey,expirationTime)){
                return true;
            }try{
                sleep(100);
            }catch (Exception e){
                Thread.currentThread().interrupt();;
            }
        }
        return false;
    }
    public boolean tryAcquireLock(String lockKey, long timeout) {
        return tryAcquireLock(lockKey, timeout, EXPIRATION_TIME);
    }


}
