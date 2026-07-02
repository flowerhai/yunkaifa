package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.dto.RecordCreateRequest;
import com.tencent.wxcloudrun.service.CalculatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/calculate")
public class CalculatorController {

  private final CalculatorService calculatorService;

  public CalculatorController(@Autowired CalculatorService calculatorService) {
    this.calculatorService = calculatorService;
  }

  @PostMapping
  ApiResponse calculate(@RequestBody RecordCreateRequest request) {
    try {
      Map<String, Object> input = request == null || request.getInput() == null ? new LinkedHashMap<>() : request.getInput();
      return ApiResponse.ok(calculatorService.calculateByType(request.getType(), input));
    } catch (IllegalArgumentException e) {
      return ApiResponse.error(e.getMessage());
    }
  }
}

