package com.tencent.wxcloudrun.dto;

import lombok.Data;

import java.util.Map;

@Data
public class SettingsRequest {

  private Map<String, Object> settings;
}

