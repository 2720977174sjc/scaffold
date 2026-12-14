package com.aurora.scaffold.service;


import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.dto.LoginRequest;
import com.aurora.scaffold.dto.RegisterUserRequest;
import com.aurora.scaffold.dto.UpdateUserRequest;
import com.aurora.scaffold.entity.User;
import com.mybatisflex.core.service.IService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


public interface UserService extends IService<User> {
    /**
     * 用户登录
     * @param loginRequest 用户登录请求
     * @return
     */
    ApiResponse<?> login(LoginRequest loginRequest);

    /**
     * 注册用户
     * @param registerUserRequest 用户注册请求
     * @return 注册成功后的用户实体
     */
    ApiResponse<?> register(RegisterUserRequest registerUserRequest);

    /**
     * 批量导入用户
     * @param file Excel文件
     * @return 导入结果
     */
    ApiResponse<?> batchImportUsers(MultipartFile file);


    /**
     * 注销登录
     * @return 注销成功
     */
    ApiResponse<?> logout(HttpServletRequest request);




    /**
     * 分页查询用户列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param userName 用户名
     * @param phone 手机号
     * @param status 状态
     * @return 用户列表
     */
     ApiResponse<?> selectUserList(Integer pageNum, Integer pageSize, String userName, String phone, Integer status);

    /**
     * 删除用户
     * @param userId 用户ID
     * @return 删除结果
     */
    ApiResponse<?> deleteUser(String userId);

    /**
     * 批量删除
     * @param userIds 用户ID列表
     * @return 删除结果
     */
     ApiResponse<?> batchDeleteUsers(List<String> userIds);

     /**
      * 修改用户
      * @param updateUserRequest 用户更新请求
      * @return 修改结果
      */
    ApiResponse<?> updateUser(UpdateUserRequest updateUserRequest);


    /**
     * 启用/禁用用户
     * @param userId 用户ID
     * @param status 状态
     * @return 操作结果
     */
    ApiResponse<?> enableDisableUser(String userId, Integer status);

}
