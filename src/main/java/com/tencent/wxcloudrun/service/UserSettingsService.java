package com.tencent.wxcloudrun.service;

import java.util.Map;

public interface UserSettingsService {

  Map<String, Object> getSettings(String ownerOpenId);

  Map<String, Object> saveSettings(String ownerOpenId, Map<String, Object> settings);
}

