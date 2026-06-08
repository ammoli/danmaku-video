package com.danmaku.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.danmaku.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM user WHERE username = #{username}")
    User selectByUsername(String username);

    @Select("SELECT COUNT(*) FROM user WHERE DATE(create_time) = CURDATE()")
    Long selectTodayCount();

    @Select("SELECT HOUR(create_time) as hour, COUNT(*) as count FROM user GROUP BY HOUR(create_time) ORDER BY hour")
    List<Map<String, Object>> selectHourlyActivity();
}
