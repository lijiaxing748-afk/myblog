package com.myBlog.Controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.myBlog.Dao.User;
import com.myBlog.Service.UserService;
import com.myBlog.Util.Content;
import com.myBlog.Util.ImageUtil;
import com.myBlog.Vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import com.myBlog.Util.TokenUtil;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@RestController
@ResponseBody
@RequestMapping("/api/user")
@Slf4j
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private ImageUtil imageUtil;

    @PostMapping("/register")
    public Result<String> register(@RequestBody User user) {
        try {
            userService.register(user.getPhoneNumber(), user.getUsername(), user.getPassword());
            return Result.success("注册成功");
        } catch (Exception e) {
            log.error("注册失败：{}", e.getMessage());
            return Result.fail("注册失败");
        }
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        try {
            String phoneNumber = request.get("phoneNumber");
            String password = request.get("password");
            String code = request.get("code");
            //调用登录方法
            User loginUser = userService.login(phoneNumber, password, code);
            String token = TokenUtil.generateToken(loginUser.getId().toString(), loginUser.getUsername());
            //构造返回数据
            Map<String, Object> resultData = new HashMap<>();
            resultData.put("token", token);
            resultData.put("user", loginUser);
            return Result.success(resultData);
        } catch (RuntimeException e) {
            log.error("登录失败：{}", e.getMessage());
            return Result.fail(e.getMessage());
        }
    }
    @GetMapping("/code")
    public Result<Map<String, Object>> getCode(@RequestParam String phoneNumber) {
        try {
            // 检查用户是否存在
            LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(User::getPhoneNumber, phoneNumber);
            if (userService.getOne(lambdaQueryWrapper, false) == null) {
                return Result.fail("用户不存在");
            }
    
            // 生成 4 位验证码
            String code = String.format("%04d", (int) (Math.random() * 10000));
            // 存入 Redis，10 分钟过期
            redisTemplate.opsForValue().set(Content.USER_LOGIN_CODE_KEY + phoneNumber, code, Duration.ofMinutes(10));
    
            // 实际项目中应通过短信服务发送验证码
            // 开发环境下，直接返回验证码给前端（生产环境务必删除此行为！）
            log.info("验证码已生成：{}", code);
                
            Map<String, Object> result = new HashMap<>();
            result.put("message", "验证码已发送");
            result.put("code", code); // 开发环境专用，生产环境请删除
                
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取验证码失败：{}", e.getMessage());
            return Result.fail("获取验证码失败");
        }
    }
    @PutMapping("/update")
    public Result<String> updateUser(@RequestBody User user) {
        try {
            userService.updateUser(user.getPhoneNumber(), user.getUsername(), user.getPassword());
            return Result.success("修改成功");
        } catch (Exception e) {
            log.error("修改失败：{}", e.getMessage());
            return Result.fail("修改失败");
        }
    }
    @PostMapping("/avatar/upload")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) throws IOException {
        try {
            String uploadDirPath = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "avatar";
            File uploadDir = new File(uploadDirPath);
            
            if (!ImageUtil.isValidImage(file)) {
                return Result.fail("不支持的文件类型");
            }
            // 确保目录存在
            if (!uploadDir.exists()) {
                boolean dirsCreated = uploadDir.mkdirs();
                if (!dirsCreated) {
                    log.error("无法创建上传目录: {}", uploadDirPath);
                    return Result.fail("无法创建上传目录");
                }
            }
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = System.currentTimeMillis() + extension;
            //保存文件
            File dest = new File(uploadDir, fileName);
            file.transferTo(dest);
            //返回访问路径
            return Result.success(Content.AVATAR_URL_PREFIX + fileName);
        } catch (Exception e) {
            log.error("头像上传失败", e);
            return Result.fail("上传失败: " + e.getMessage());
        }
    }
    @PostMapping("/avatar/cleanup")
    public Result<String> cleanupAvatarFiles() {
        try {
            imageUtil.cleanupAvatarFiles();
            return Result.success("清理任务已执行");
        } catch (Exception e) {
            log.error("清理任务执行失败", e);
            return Result.fail("清理任务执行失败: " + e.getMessage());
        }
    }
    @PutMapping("/avatar/update")
    public Result<String> updateAvatar(@RequestBody Map<String, String> request) {
        try {
            String phoneNumber = request.get("phoneNumber");
            String avatar = request.get("avatarUrl");
            userService.updateAvatar(phoneNumber, avatar);
            return Result.success("修改成功");
        } catch (Exception e) {
            log.error("修改失败：{}", e.getMessage());
            return Result.fail("修改头像失败失败");
        }
    }

}