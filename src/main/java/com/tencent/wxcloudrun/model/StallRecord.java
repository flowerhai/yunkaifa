package com.tencent.wxcloudrun.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class StallRecord implements Serializable {

  private Long id;

  private String ownerOpenId;

  private String type;

  private String title;

  private String date;

  private String inputJson;

  private String resultJson;

  private LocalDateTime createdAt;

  private LocalDateTime updatedAt;
}

