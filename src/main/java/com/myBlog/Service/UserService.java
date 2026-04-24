package com.myBlog.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.myBlog.Dao.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserService extends IService<User> {
    void register(String phoneNumber, String username, String password);
    User login(String phoneNumber, String password, String code);
    void updateUser(String phoneNumber, String username, String password);
    void updateAvatar(String phoneNumber, String avatar);
}
