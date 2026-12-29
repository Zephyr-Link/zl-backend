package com.zl.security.mapper;

import com.zl.model.entity.security.User;
import com.zl.model.vo.UserNavVo;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {

    @Select("select * from sys_user where username=#{username}")
    User findUserVoForLogin(String username);

    /**
     * 根据邮箱查询用户
     * 
     * @param email
     * @return
     */
    @Select("select * from sys_user where email=#{email}")
    User findUserByEmail(String email);

    /**
     * 根据用户名或邮箱查询用户（用于登录）
     * 
     * @param account 用户名或邮箱
     * @return
     */
    @Select("select * from sys_user where username=#{account} or email=#{account}")
    User findByUsernameOrEmail(String account);

    /**
     * 获取用户中心信息
     * 说明：role_id 使用子查询取首个角色，避免用户-角色多对多 join 产生多行导致 TooManyResultsException
     * 
     * @return
     */
    @Select("select u.username,u.avatar,u.phone_number,u.email," +
            "(select ur.role_id from sys_user_role ur where ur.user_id = u.id limit 1) as role_id " +
            "from sys_user u where u.id=#{id}")
    UserNavVo getUserNavInfo(Long id);

    /**
     * 重置密码
     * 
     * @param userId
     * @param encodedPassword
     * @return
     */
    @Update("UPDATE sys_user SET password = #{encodedPassword} WHERE id=#{userId}")
    Boolean updatePasswordByUsername(Long userId, String encodedPassword);

    /**
     * 更新用户信息（动态 SQL，仅更新非空字段）
     * 
     * @param user
     * @return
     */
    @Update("<script>" +
            "UPDATE sys_user" +
            "<set>" +
            "<if test='username != null and username != \"\"'>username = #{username},</if>" +
            "<if test='avatar != null'>avatar = #{avatar},</if>" +
            "<if test='phoneNumber != null'>phone_number = #{phoneNumber},</if>" +
            "<if test='email != null'>email = #{email},</if>" +
            "</set>" +
            "WHERE id = #{id}" +
            "</script>")
    Boolean updateUserInfo(User user);

    @Insert("insert into sys_user(username,password,email) values(#{username},#{password},#{email})")
    int insert(User user);

    /**
     * 根据用户名查询id
     * 
     * @param username
     * @return
     */
    @Select("select id from sys_user where username=#{username}")
    Long selectIdByUsername(String username);

    /**
     * 删除用户
     * 
     * @param userId
     * @return
     */
    @Delete("delete from sys_user where id=#{userId}")
    Boolean deleteById(Long userId);

    @Select("select * from sys_user where id=#{id}")
    User findById(Long id);

    @Select("select count(1) from sys_user")
    long countUsers();

    @Select("select id from sys_user where email=#{email}")
    Long getUserIdByEmail(String email);

}