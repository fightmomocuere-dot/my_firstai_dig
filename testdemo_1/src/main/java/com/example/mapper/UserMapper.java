package com.example.mapper;
import com.example.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;

@Mapper
public interface UserMapper {
    // 根据账号查询用户
    @Select("select * from user where username = #{username}")
    User selectByUsername(@Param("username") String username);

    // 新增用户
    @Insert("insert into user(username,password) values(#{username},#{password})")
    int insert(User user);
}