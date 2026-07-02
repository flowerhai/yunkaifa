package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.util.OpenIdResolver;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HealthController {

  @GetMapping("/api/health")
  ApiResponse health(HttpServletRequest request) {
    Map<String, Object> data = new LinkedHashMap<>();
    data.put("status", "ok");
    data.put("openid", OpenIdResolver.resolve(request));
    data.put("time", LocalDateTime.now().toString());
    return ApiResponse.ok(data);
  }
}

