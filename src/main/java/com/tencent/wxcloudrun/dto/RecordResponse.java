package com.tencent.wxcloudrun.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class RecordResponse {

  private Long id;

  private String type;

  private String title;

  private String date;

  private Map<String, Object> input;

  private Map<String, Object> result;

  private LocalDateTime createdAt;

  private LocalDateTime updatedAt;
}

