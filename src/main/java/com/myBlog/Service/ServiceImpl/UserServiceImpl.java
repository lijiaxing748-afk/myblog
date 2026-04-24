package com.myBlog.Service.ServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.myBlog.Dao.User;
import com.myBlog.Mapper.UserMapper;
import com.myBlog.Service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.myBlog.Util.*;

import java.time.Duration;

@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;
    @Autowired
    private PasswordEncoder passwordEncoder;
    //注册功能
    public void register(String phoneNumber,String username, String password) {
        if(username==null||password==null||phoneNumber==null){
            throw new RuntimeException("参数错误");
        }
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(User::getPhoneNumber,phoneNumber);
        if(userMapper.exists(lambdaQueryWrapper)){
            throw new RuntimeException("用户已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPhoneNumber(phoneNumber);
        user.setPassword(passwordEncoder.encode(password));
        user.setAvatar("");
        save(user);
        log.info("用户注册成功");
    }
    //登录功能
    // 修改 login 方法，添加验证码参数
    public User login(String phoneNumber, String password, String code){
        if(phoneNumber==null||password==null||code==null){
            throw new RuntimeException("参数错误");
        }
        // 验证码校验
        String cachedCode = (String) redisTemplate.opsForValue().get(Content.USER_LOGIN_CODE_KEY + phoneNumber);
        if(cachedCode == null || !cachedCode.equals(code)) {
            throw new RuntimeException("验证码错误或已过期");
        }
        // 其余登录逻辑保持不变
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(User::getPhoneNumber,phoneNumber);
        User user = userMapper.selectOne(lambdaQueryWrapper);
        if(user == null){
            throw new RuntimeException("用户不存在");
        }
        if(!passwordEncoder.matches(password,user.getPassword())){
            throw new RuntimeException("密码错误");
        }
        // 登录成功后清除验证码
        redisTemplate.delete(Content.USER_LOGIN_CODE_KEY + phoneNumber);
        redisTemplate.opsForValue().set(Content.USER_LOGIN_KEY + phoneNumber,user, Duration.ofDays(30));
        log.info("用户登录成功");
        return user;
    }

    //修改用户信息
    public void updateUser(String phoneNumber,String username, String password) {
        if(phoneNumber == null){
            throw new RuntimeException("参数错误");
        }
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(User::getPhoneNumber,phoneNumber);
        User user = userMapper.selectOne(lambdaQueryWrapper);
        if( user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        userMapper.update(user,lambdaQueryWrapper);
        redisTemplate.opsForValue().set(Content.USER_LOGIN_KEY + phoneNumber, user, Duration.ofDays(30));
        log.info("用户信息更新成功");
    }
    //修改头像url
    public void updateAvatar(String phoneNumber, String avatar) {
        if(phoneNumber == null || avatar == null){
            throw new RuntimeException("参数错误");
        }
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(User::getPhoneNumber,phoneNumber);
        User user =userMapper.selectOne(lambdaQueryWrapper);
        if( user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setAvatar(avatar);
        userMapper.update(user,lambdaQueryWrapper);
        redisTemplate.opsForValue().set(Content.USER_LOGIN_KEY + phoneNumber, user, Duration.ofDays(30));
        log.info("用户头像更新成功");
    }

}
