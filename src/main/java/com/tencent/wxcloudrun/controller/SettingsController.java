package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.dto.SettingsRequest;
import com.tencent.wxcloudrun.service.UserSettingsService;
import com.tencent.wxcloudrun.util.OpenIdResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

  private final UserSettingsService userSettingsService;

  public SettingsController(@Autowired UserSettingsService userSettingsService) {
    this.userSettingsService = userSettingsService;
  }

  @GetMapping
  ApiResponse get(HttpServletRequest request) {
    return ApiResponse.ok(userSettingsService.getSettings(OpenIdResolver.resolve(request)));
  }

  @PutMapping
  ApiResponse save(@RequestBody SettingsRequest settingsRequest, HttpServletRequest request) {
    Map<String, Object> settings = settingsRequest == null ? null : settingsRequest.getSettings();
    return ApiResponse.ok(userSettingsService.saveSettings(OpenIdResolver.resolve(request), settings));
  }
}

