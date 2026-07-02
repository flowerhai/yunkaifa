package com.tencent.wxcloudrun.dto;

import lombok.Data;

import java.util.Map;

@Data
public class RecordCreateRequest {

  private String type;

  private String title;

  private String date;

  private Map<String, Object> input;
}

