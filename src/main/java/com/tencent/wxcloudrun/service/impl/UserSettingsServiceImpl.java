package com.tencent.wxcloudrun.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tencent.wxcloudrun.dao.UserSettingsMapper;
import com.tencent.wxcloudrun.model.UserSettings;
import com.tencent.wxcloudrun.service.UserSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class UserSettingsServiceImpl implements UserSettingsService {

  private final UserSettingsMapper userSettingsMapper;
  private final ObjectMapper objectMapper;

  public UserSettingsServiceImpl(
      @Autowired UserSettingsMapper userSettingsMapper,
      @Autowired ObjectMapper objectMapper
  ) {
    this.userSettingsMapper = userSettingsMapper;
    this.objectMapper = objectMapper;
  }

  @Override
  public Map<String, Object> getSettings(String ownerOpenId) {
    UserSettings userSettings = userSettingsMapper.findByOwnerOpenId(ownerOpenId);
    if (userSettings == null) {
      return defaultSettings();
    }
    return mergeSettings(parseJson(userSettings.getSettingsJson()));
  }

  @Override
  public Map<String, Object> saveSettings(String ownerOpenId, Map<String, Object> settings) {
    Map<String, Object> sanitized = mergeSettings(settings);
    UserSettings userSettings = new UserSettings();
    userSettings.setOwnerOpenId(ownerOpenId);
    userSettings.setSettingsJson(toJson(sanitized));
    userSettingsMapper.upsert(userSettings);
    return sanitized;
  }

  private Map<String, Object> mergeSettings(Map<String, Object> settings) {
    Map<String, Object> defaults = defaultSettings();
    if (settings == null) {
      return defaults;
    }
    defaults.put("profile", mergeSection(section(defaults, "profile"), section(settings, "profile")));
    defaults.put("fixedCosts", mergeSection(section(defaults, "fixedCosts"), section(settings, "fixedCosts")));
    return defaults;
  }

  private Map<String, Object> defaultSettings() {
    Map<String, Object> profile = new LinkedHashMap<>();
    profile.put("ownerName", "");
    profile.put("stallName", "");
    profile.put("businessType", "");
    profile.put("mainLocation", "");
    profile.put("phone", "");

    Map<String, Object> fixedCosts = new LinkedHashMap<>();
    fixedCosts.put("boothFee", "");
    fixedCosts.put("transportCost", "");
    fixedCosts.put("laborCost", "");
    fixedCosts.put("utilityCost", "");
    fixedCosts.put("equipmentCost", "");
    fixedCosts.put("otherFixedCost", "");
    fixedCosts.put("packageCost", "");
    fixedCosts.put("lossRate", "");

    Map<String, Object> settings = new LinkedHashMap<>();
    settings.put("profile", profile);
    settings.put("fixedCosts", fixedCosts);
    return settings;
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> section(Map<String, Object> source, String key) {
    Object value = source.get(key);
    if (value instanceof Map) {
      return (Map<String, Object>) value;
    }
    return new LinkedHashMap<>();
  }

  private Map<String, Object> mergeSection(Map<String, Object> defaults, Map<String, Object> input) {
    Map<String, Object> merged = new LinkedHashMap<>(defaults);
    for (String key : defaults.keySet()) {
      if (input.containsKey(key)) {
        merged.put(key, sanitize(input.get(key)));
      }
    }
    return merged;
  }

  private String sanitize(Object value) {
    if (value == null) {
      return "";
    }
    String text = String.valueOf(value).trim();
    return text.length() > 80 ? text.substring(0, 80) : text;
  }

  private String toJson(Object value) {
    try {
      return objectMapper.writeValueAsString(value);
    } catch (Exception e) {
      throw new IllegalStateException("JSON序列化失败", e);
    }
  }

  private Map<String, Object> parseJson(String json) {
    try {
      if (json == null || json.trim().length() == 0) {
        return new LinkedHashMap<>();
      }
      return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
    } catch (Exception e) {
      return new LinkedHashMap<>();
    }
  }
}

