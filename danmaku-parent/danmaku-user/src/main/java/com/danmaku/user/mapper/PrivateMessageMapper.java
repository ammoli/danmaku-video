package com.danmaku.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.danmaku.user.entity.PrivateMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PrivateMessageMapper extends BaseMapper<PrivateMessage> {
}
