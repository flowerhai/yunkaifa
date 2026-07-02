package com.tencent.wxcloudrun.service;

import com.tencent.wxcloudrun.dto.RecordCreateRequest;
import com.tencent.wxcloudrun.dto.RecordResponse;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface StallRecordService {

  RecordResponse create(String ownerOpenId, RecordCreateRequest request);

  List<RecordResponse> list(String ownerOpenId, String type, Integer page, Integer pageSize);

  List<RecordResponse> recent(String ownerOpenId, Integer limit);

  Optional<RecordResponse> findById(String ownerOpenId, Long id);

  void deleteById(String ownerOpenId, Long id);

  void clearAll(String ownerOpenId);

  Map<String, Object> monthlySummary(String ownerOpenId, String month);
}

