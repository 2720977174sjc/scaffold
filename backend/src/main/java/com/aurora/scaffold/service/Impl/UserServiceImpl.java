package com.aurora.scaffold.service.Impl;

import cn.dev33.satoken.stp.StpUtil;
import com.aurora.scaffold.common.constant.ResultCode;
import com.aurora.scaffold.common.constant.ResultMessage;
import com.aurora.scaffold.common.exception.BusinessException;
import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.common.util.Encryption;
import com.aurora.scaffold.common.util.ExcelUtils;
import com.aurora.scaffold.dto.*;
import com.aurora.scaffold.entity.Role;
import com.aurora.scaffold.entity.User;
import com.aurora.scaffold.entity.UserRole;
import com.aurora.scaffold.mapper.RoleMapper;
import com.aurora.scaffold.mapper.UserMapper;
import com.aurora.scaffold.mapper.UserRoleMapper;
import com.aurora.scaffold.service.CaptchaService;
import com.aurora.scaffold.service.UserService;
import com.aurora.scaffold.vo.UserVO;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private UserRoleMapper userRoleMapper;
    @Autowired
    private CaptchaService captchaService;



    /**
     * 用户登录
     *
     * @param loginRequest 用户登录请求
     * @return 登录成功后的用户实体
     */
    @Override
    public ApiResponse<?> login(LoginRequest loginRequest) {
        // 1.验证验证码
        boolean captchaValid = captchaService.validateCaptcha(loginRequest.getCaptchaId(), loginRequest.getCaptcha());
        if (!captchaValid) {
            throw new BusinessException(ResultMessage.CAPTCHA_ERROR);
        }


        // 2. 检查用户是否存在
        String encryptedPhone = Encryption.aesEncrypt(loginRequest.getPhone());
        User user = this.getOne(new QueryWrapper().where(User::getPhone).eq(encryptedPhone));
        if (user == null) {
            throw new BusinessException(ResultMessage.ACCOUNT_NOT_FOUND);
        }

        // 3. 验证密码
        if (!Encryption.checkPassword(loginRequest.getPassWord(), user.getPassWord())) {
            throw new BusinessException(ResultMessage.PASSWORD_ERROR);
        }

        //4. 检查用户状态(是否被禁用，数据库和saToken双重检查)
        StpUtil.checkDisable(user.getId());
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED, ResultMessage.ACCOUNT_DISABLED);
        }


        List<Role> roles = roleMapper.selectRolesByUserId(user.getId());

        StpUtil.login(user.getId());
        String token = StpUtil.getTokenValue();

        Map<String, Object> result = new HashMap<>();
        Map<String, Object> userInfo = new HashMap<>(
                        Map.of(
                                "userId", user.getId(),
                                "userName", user.getUserName(),
                                "email", user.getEmail(),
                                "phone", Encryption.aesDecrypt(user.getPhone()),
                                "roles", roles.stream().map(Role::getRoleCode).toList()
                        )
        );
        result.put("token", token);
        result.put("userInfo", userInfo);
        return ApiResponse.success(ResultMessage.LOGIN_SUCCESSFULLY, result);
    }

    /**
     * 注册用户
     *
     * @param registerUserRequest 用户注册请求
     * @return 注册成功后的用户实体
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> register(RegisterUserRequest registerUserRequest) {
        try {
            // 1. 检查邮箱是否已存在
            boolean emailExists = false;
            if (registerUserRequest.getEmail() != null && !registerUserRequest.getEmail().isEmpty()) {
                emailExists = this.exists(new QueryWrapper().where(User::getEmail).eq(registerUserRequest.getEmail()));
            }

            // 2. 检查手机号是否已存在
            boolean phoneExists = false;
            if (registerUserRequest.getPhone() != null && !registerUserRequest.getPhone().isEmpty()) {
                String encryptedPhone = Encryption.aesEncrypt(registerUserRequest.getPhone());
                phoneExists = this.exists(new QueryWrapper().where(User::getPhone).eq(encryptedPhone));
            }

            if (emailExists) {
                return ApiResponse.error(ResultCode.USER_EMAIL_EXISTS, "邮箱已被注册");
            }

            if (phoneExists) {
                return ApiResponse.error(ResultCode.USER_PHONE_EXISTS, "手机号已被注册");
            }

            // 保存用户信息（对手机号进行加密）
            boolean saved = this.save(new User(
                    registerUserRequest.getUserName(),
                    Encryption.hashPassword(registerUserRequest.getPassWord()),
                    registerUserRequest.getEmail(),
                    Encryption.aesEncrypt(registerUserRequest.getPhone())
            ));

            if (!saved) {
                log.warn("用户注册失败，save 返回 false，请求参数: {}", registerUserRequest);
                return ApiResponse.error(ResultCode.INTERNAL_ERROR, ResultMessage.SYSTEM_BUSY);
            }
        } catch (Exception e) {
            log.error("注册用户时发生数据库异常", e);
            return ApiResponse.error(ResultCode.INTERNAL_ERROR, ResultMessage.SYSTEM_BUSY);
        }
        return ApiResponse.success(ResultMessage.REGISTERED_SUCCESSFULLY);
    }



    /**
     * 批量导入用户
     * @param file Excel文件
     * @return 导入结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> batchImportUsers(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ApiResponse.error("文件不能为空");
        }

        try {
            // 解析Excel文件
            List<RegisterUserRequest> userDTOList = ExcelUtils.parseUsersFromExcel(file);

            if (userDTOList.isEmpty()) {
                return ApiResponse.error("Excel文件中没有有效的用户数据");
            }

            // 统计信息
            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger failCount = new AtomicInteger(0);
            List<String> errorMessages = new ArrayList<>();

            // 用于存储需要批量插入的用户
            List<User> usersToInsert = new ArrayList<>();

            // 批量处理用户注册 - 第一步：数据验证和预处理
            for (RegisterUserRequest registerDTO : userDTOList) {
                try {
                    // 检查邮箱是否已存在
                    boolean emailExists = false;
                    if (registerDTO.getEmail() != null && !registerDTO.getEmail().isEmpty()) {
                        emailExists = this.exists(new QueryWrapper().where(User::getEmail).eq(registerDTO.getEmail()));
                    }

                    // 检查手机号是否已存在
                    boolean phoneExists = false;
                    if (registerDTO.getPhone() != null && !registerDTO.getPhone().isEmpty()) {
                        String encryptedPhone = Encryption.aesEncrypt(registerDTO.getPhone());
                        phoneExists = this.exists(new QueryWrapper().where(User::getPhone).eq(encryptedPhone));
                    }

                    if (emailExists) {
                        errorMessages.add("用户 " + registerDTO.getUserName() + " 导入失败：邮箱已被注册");
                        failCount.incrementAndGet();
                        continue;
                    }

                    if (phoneExists) {
                        errorMessages.add("用户 " + registerDTO.getUserName() + " 导入失败：手机号已被注册");
                        failCount.incrementAndGet();
                        continue;
                    }

                    // 预处理用户信息（对手机号进行加密）
                    User user = new User(
                            registerDTO.getUserName(),
                            Encryption.hashPassword(registerDTO.getPassWord()),
                            registerDTO.getEmail(),
                            Encryption.aesEncrypt(registerDTO.getPhone())
                    );

                    usersToInsert.add(user);
                    successCount.incrementAndGet();

                } catch (Exception e) {
                    log.error("导入用户 {} 时发生异常", registerDTO.getUserName(), e);
                    errorMessages.add("用户 " + registerDTO.getUserName() + " 导入失败：" + e.getMessage());
                    failCount.incrementAndGet();
                }
            }

            // 第二步：批量插入所有验证通过的用户
            if (!usersToInsert.isEmpty()) {
                try {
                    // 使用MyBatis-Flex的批量插入功能
                    this.getMapper().insertBatch(usersToInsert);
                    log.info("成功批量插入 {} 个用户", usersToInsert.size());
                } catch (Exception e) {
                    log.error("批量插入用户时发生异常", e);
                    // 如果批量插入失败，回滚并记录错误
                    throw new RuntimeException("批量插入用户失败：" + e.getMessage(), e);
                }
            }

            // 构造返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("errors", errorMessages);

            if (failCount.get() == 0) {
                return ApiResponse.success("批量导入完成，共导入 " + successCount.get() + " 个用户");
            } else {
                return ApiResponse.success("批量导入完成，成功导入 " + successCount.get() + " 个用户，失败 " + failCount.get() + " 个", result);
            }
        } catch (Exception e) {
            log.error("批量导入用户时发生异常", e);
            return ApiResponse.error(ResultCode.INTERNAL_ERROR, "批量导入失败：" + e.getMessage());
        }
    }
    /**
     * 注销登录
     *
     * @return 注销成功
     */
    @Override
    public ApiResponse<?> logout(HttpServletRequest request) {
        try {
            String token = request.getHeader("satoken");
            StpUtil.logoutByTokenValue(token);
        } catch (Exception e) {
            log.error("注销登录失败：{}", e.getMessage());
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
        return ApiResponse.success(ResultMessage.LOGOUT_SUCCESSFULLY);
    }

    /**
     * 分页查询用户列表
     *
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @param userName 用户名
     * @param phone    手机号
     * @param status   状态
     * @return 用户列表
     */
    @Override
    public ApiResponse<?> selectUserList(Integer pageNum, Integer pageSize, String userName, String phone, Integer status) {
        Page<User> page = new Page<>(pageNum, pageSize);

        // 创建查询条件（可以根据需要添加更多条件）
        QueryWrapper queryWrapper = new QueryWrapper();

        // 添加用户名模糊查询条件
        if (StringUtils.hasText(userName)) {
            queryWrapper.like(User::getUserName, userName);
        }


        // 添加状态精确查询条件
        if (status != null) {
            queryWrapper.eq(User::getStatus, status);
        }

        queryWrapper.orderBy(User::getCreateTime, true); // 按创建时间升序排列

        // 执行分页查询
        Page<User> resultPage = this.page(page, queryWrapper);

        // 对查询结果进行过滤，处理手机号匹配
        List<User> filteredUsers = resultPage.getRecords();
        if (StringUtils.hasText(phone)) {
            filteredUsers = filteredUsers.stream()
                    .filter(user -> {
                        try {
                            // 解密手机号进行匹配
                            String decryptedPhone = Encryption.aesDecrypt(user.getPhone());
                            return decryptedPhone.contains(phone);
                        } catch (Exception e) {
                            // 解密失败则不匹配
                            return false;
                        }
                    })
                    .toList();
        }


        // 转换为VO并获取用户角色信息
        List<UserVO> userVOList = filteredUsers.stream()
                .map(user -> {
                    // 创建UserVO对象
                    UserVO userVO = new UserVO(user);

                    // 获取用户的角色列表名
                    List<String> roleNames = roleMapper.selectRolesByUserId(user.getId()).stream()
                            .map(Role::getRoleName)
                            .collect(Collectors.toList());



                    // 设置角色信息
                    userVO.setRoles(roleNames);

                    return userVO;
                })
                .toList();

        // 构造返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("list", userVOList);
        resultMap.put("total", resultPage.getTotalRow());
        resultMap.put("pageNum", resultPage.getPageNumber());
        resultMap.put("pageSize", resultPage.getPageSize());
        resultMap.put("totalPage", resultPage.getTotalPage());

        return ApiResponse.success(ResultMessage.QUERY_SUCCESSFULLY, resultMap);
    }

    /**
     * 删除用户
     *
     * @param userId 用户ID
     * @return 删除结果
     */
     @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> deleteUser(String userId) {
        try {
            boolean b = removeById(userId);
            // 删除用户角色关联
            userRoleMapper.deleteByQuery(new QueryWrapper().where(UserRole::getUserId).eq(userId));

            if (!b) {
                log.error("删除用户失败：用户不存在");
                return ApiResponse.error(ResultMessage.OPERATION_FAILED);
            }
        } catch (Exception e) {
            log.error("删除用户失败：{}", e.getMessage());
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
        return ApiResponse.success(ResultMessage.DELETED_SUCCESSFULLY);
    }

     /**
     * 批量删除
     * @param userIds 用户ID列表
     * @return 删除结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> batchDeleteUsers(List<String> userIds) {
        try {
            removeByIds(userIds);
        } catch (Exception e) {
            log.error("批量删除用户失败：{}", e.getMessage());
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
        return ApiResponse.success(ResultMessage.DELETED_SUCCESSFULLY);
    }

    /**
     * 修改用户
     *
     * @param updateUserRequest 用户更新请求
     * @return 修改结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> updateUser(UpdateUserRequest updateUserRequest) {
        // 1. 先检查要修改的用户是否存在
        User existingUser = this.getById(updateUserRequest.getId());
        if (existingUser == null) {
            return ApiResponse.error(ResultCode.USER_NOT_FOUND, "用户不存在");
        }

        // 2. 检查手机号是否已被其他用户使用
        boolean phoneExists = false;
        if (updateUserRequest.getPhone() != null && !updateUserRequest.getPhone().equals(Encryption.aesDecrypt(existingUser.getPhone()))) {
            // 如果手机号有变更，则检查新手机号是否已被其他用户使用
            String encryptedPhone = Encryption.aesEncrypt(updateUserRequest.getPhone());
            phoneExists = this.exists(new QueryWrapper().where(User::getPhone).eq(encryptedPhone)
                    .and(User::getId).ne(updateUserRequest.getId()));
        }

        // 3. 检查邮箱是否已被其他用户使用
        boolean emailExists = false;
        if (updateUserRequest.getEmail() != null && !updateUserRequest.getEmail().equals(existingUser.getEmail())) {
            // 如果邮箱有变更，则检查新邮箱是否已被其他用户使用
            emailExists = this.exists(new QueryWrapper().where(User::getEmail).eq(updateUserRequest.getEmail())
                    .and(User::getId).ne(updateUserRequest.getId()));
        }

        if (phoneExists) {
            return ApiResponse.error(ResultCode.USER_PHONE_EXISTS, "手机号已被注册");
        }

        if (emailExists) {
            return ApiResponse.error(ResultCode.USER_EMAIL_EXISTS, "邮箱已被注册");
        }

        // 4. 更新用户信息
        User userToUpdate = new User(updateUserRequest);
        // 确保加密手机号
        if (updateUserRequest.getPhone() != null) {
            userToUpdate.setPhone(Encryption.aesEncrypt(updateUserRequest.getPhone()));
        }

        try {
            boolean updated = updateById(userToUpdate);
            if (!updated) {
                log.error("修改用户失败：更新操作未生效");
                return ApiResponse.error(ResultMessage.OPERATION_FAILED);
            }
        } catch (Exception e) {
            log.error("修改用户失败：{}", e.getMessage(), e);
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }

        return ApiResponse.success(ResultMessage.MODIFIED_SUCCESSFULLY);
    }

    /**
     * 启用/禁用用户
     *
     * @param userId 用户ID
     * @param status 状态
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> enableDisableUser(String userId, Integer status) {
        // 1. 检查用户是否存在
        User existingUser = this.getById(userId);
        if (existingUser == null) {
            return ApiResponse.error(ResultCode.USER_NOT_FOUND, "用户不存在");
        }
        //封禁或解封用户
        if (status == 1) {
            StpUtil.untieDisable(userId);
        } else {
            StpUtil.kickout(userId);
            StpUtil.disable(userId, -1);
        }
        // 2. 更新用户状态
        existingUser.setStatus(status);
        existingUser.setUpdateTime(LocalDateTime.now());
        try {
            boolean updated = updateById(existingUser);
            if (!updated) {
                log.error("启用/禁用用户失败：更新操作未生效");
                return ApiResponse.error(ResultMessage.OPERATION_FAILED);
            }
        } catch (Exception e) {
            log.error("启用/禁用用户失败：{}", e.getMessage(), e);
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }

        return ApiResponse.success(ResultMessage.OPERATION_SUCCESSFULLY);
    }

}
