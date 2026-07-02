package com.tencent.wxcloudrun.service;

import java.util.Map;

public interface CalculatorService {

  Map<String, Object> calculateByType(String type, Map<String, Object> input);
}

