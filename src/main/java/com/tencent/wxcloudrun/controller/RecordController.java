package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.dto.RecordCreateRequest;
import com.tencent.wxcloudrun.dto.RecordResponse;
import com.tencent.wxcloudrun.service.StallRecordService;
import com.tencent.wxcloudrun.util.OpenIdResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/records")
public class RecordController {

  private final StallRecordService stallRecordService;

  public RecordController(@Autowired StallRecordService stallRecordService) {
    this.stallRecordService = stallRecordService;
  }

  @PostMapping
  ApiResponse create(@RequestBody RecordCreateRequest recordRequest, HttpServletRequest request) {
    try {
      RecordResponse record = stallRecordService.create(OpenIdResolver.resolve(request), recordRequest);
      return ApiResponse.ok(record);
    } catch (IllegalArgumentException e) {
      return ApiResponse.error(e.getMessage());
    }
  }

  @GetMapping
  ApiResponse list(
      @RequestParam(value = "type", required = false, defaultValue = "all") String type,
      @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
      @RequestParam(value = "pageSize", required = false, defaultValue = "50") Integer pageSize,
      HttpServletRequest request
  ) {
    return ApiResponse.ok(stallRecordService.list(OpenIdResolver.resolve(request), type, page, pageSize));
  }

  @GetMapping("/recent")
  ApiResponse recent(
      @RequestParam(value = "limit", required = false, defaultValue = "3") Integer limit,
      HttpServletRequest request
  ) {
    return ApiResponse.ok(stallRecordService.recent(OpenIdResolver.resolve(request), limit));
  }

  @GetMapping("/monthly-summary")
  ApiResponse monthlySummary(
      @RequestParam(value = "month", required = false) String month,
      HttpServletRequest request
  ) {
    return ApiResponse.ok(stallRecordService.monthlySummary(OpenIdResolver.resolve(request), month));
  }

  @GetMapping("/{id}")
  ApiResponse detail(@PathVariable("id") Long id, HttpServletRequest request) {
    Optional<RecordResponse> record = stallRecordService.findById(OpenIdResolver.resolve(request), id);
    return record.map(ApiResponse::ok).orElseGet(() -> ApiResponse.error("记录不存在或已删除"));
  }

  @DeleteMapping("/{id}")
  ApiResponse delete(@PathVariable("id") Long id, HttpServletRequest request) {
    stallRecordService.deleteById(OpenIdResolver.resolve(request), id);
    Map<String, Object> data = new LinkedHashMap<>();
    data.put("id", id);
    return ApiResponse.ok(data);
  }

  @DeleteMapping
  ApiResponse clearAll(HttpServletRequest request) {
    stallRecordService.clearAll(OpenIdResolver.resolve(request));
    return ApiResponse.ok();
  }
}

