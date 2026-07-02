package com.tencent.wxcloudrun.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class UserSettings implements Serializable {

  private Long id;

  private String ownerOpenId;

  private String settingsJson;

  private LocalDateTime createdAt;

  private LocalDateTime updatedAt;
}

