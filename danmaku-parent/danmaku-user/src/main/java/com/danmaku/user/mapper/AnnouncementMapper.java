package com.danmaku.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.danmaku.user.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AnnouncementMapper extends BaseMapper<Announcement> {
}
