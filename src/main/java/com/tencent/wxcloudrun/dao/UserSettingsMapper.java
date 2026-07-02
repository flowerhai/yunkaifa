package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.UserSettings;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserSettingsMapper {

  UserSettings findByOwnerOpenId(@Param("ownerOpenId") String ownerOpenId);

  void upsert(UserSettings settings);
}

