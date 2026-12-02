package com.dfg.migrating_image.framework.security.service.login;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dfg.migrating_image.business.entity.User;
import com.dfg.migrating_image.business.mapper.UserMapper;
import com.dfg.migrating_image.business.param.convertor.UserConvertor;
import com.dfg.migrating_image.business.param.vo.UserVO;
import com.dfg.migrating_image.common.exception.user.UserExceptionEnum;
import com.dfg.migrating_image.framework.redis.RedisCache;
import com.dfg.migrating_image.framework.security.constant.LoginRoleEnum;
import com.dfg.migrating_image.framework.security.param.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class FrontendUserDetailsService implements UserDetailsService {
    @Resource
    private UserMapper userMapper;
    @Resource
    private PasswordService passwordService;
    @Resource
    private RedisCache redisCache;


    /**
     * 根据用户名加载用户信息
     *
     * @param username 用户名
     * @return UserDetails 用户信息
     */
    @Override
    public UserDetails loadUserByUsername(String username) {
        //根据用户名查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUserName, username).last("limit 1"));
        if (ObjectUtil.isEmpty(user)) {
            throw UserExceptionEnum.USER_PASSWORD_NOT_MATCH.toException();
        }
        UserVO userVO = UserConvertor.QUERY.entityToVo(user);
        //验证密码
        passwordService.validatePassword(userVO, LoginRoleEnum.FRONT_ROLE.getCode());
        //返回用户信息
        return createLoginUser(userVO);
    }

    /**
     * 创建登录用户
     *
     * @param userVO 用户信息
     * @return UserDetails 登录用户信息
     */
    public UserDetails createLoginUser(UserVO userVO) {
        Set<String> roles = new HashSet<>();
        List<String> permissions = new ArrayList<>();
        return new LoginUser(userVO.getUserId(), userVO.getUserName(), userVO.getPassword(), userVO.getStatus(), roles, permissions,userVO.getLastIpAddress());
    }
}
