package com.tencent.wxcloudrun.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tencent.wxcloudrun.dao.StallRecordsMapper;
import com.tencent.wxcloudrun.dto.RecordCreateRequest;
import com.tencent.wxcloudrun.dto.RecordResponse;
import com.tencent.wxcloudrun.model.StallRecord;
import com.tencent.wxcloudrun.service.CalculatorService;
import com.tencent.wxcloudrun.service.StallRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class StallRecordServiceImpl implements StallRecordService {

  private static final int MAX_PAGE_SIZE = 100;

  private final StallRecordsMapper stallRecordsMapper;
  private final CalculatorService calculatorService;
  private final ObjectMapper objectMapper;

  public StallRecordServiceImpl(
      @Autowired StallRecordsMapper stallRecordsMapper,
      @Autowired CalculatorService calculatorService,
      @Autowired ObjectMapper objectMapper
  ) {
    this.stallRecordsMapper = stallRecordsMapper;
    this.calculatorService = calculatorService;
    this.objectMapper = objectMapper;
  }

  @Override
  public RecordResponse create(String ownerOpenId, RecordCreateRequest request) {
    if (request == null || request.getType() == null || request.getType().trim().length() == 0) {
      throw new IllegalArgumentException("记录类型不能为空");
    }
    Map<String, Object> input = request.getInput() == null ? new LinkedHashMap<>() : request.getInput();
    Map<String, Object> result = calculatorService.calculateByType(request.getType(), input);
    StallRecord record = new StallRecord();
    record.setOwnerOpenId(ownerOpenId);
    record.setType(request.getType());
    record.setTitle(resolveTitle(request, input));
    record.setDate(resolveDate(request, input));
    record.setInputJson(toJson(input));
    record.setResultJson(toJson(result));
    stallRecordsMapper.insert(record);
    StallRecord saved = stallRecordsMapper.findById(record.getId(), ownerOpenId);
    return toResponse(saved == null ? record : saved);
  }

  @Override
  public List<RecordResponse> list(String ownerOpenId, String type, Integer page, Integer pageSize) {
    int safePage = page == null || page < 1 ? 1 : page;
    int safePageSize = pageSize == null || pageSize < 1 ? 50 : Math.min(MAX_PAGE_SIZE, pageSize);
    int offset = (safePage - 1) * safePageSize;
    return toResponseList(stallRecordsMapper.list(ownerOpenId, type, offset, safePageSize));
  }

  @Override
  public List<RecordResponse> recent(String ownerOpenId, Integer limit) {
    int safeLimit = limit == null || limit < 1 ? 3 : Math.min(10, limit);
    return toResponseList(stallRecordsMapper.recent(ownerOpenId, safeLimit));
  }

  @Override
  public Optional<RecordResponse> findById(String ownerOpenId, Long id) {
    if (id == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(stallRecordsMapper.findById(id, ownerOpenId)).map(this::toResponse);
  }

  @Override
  public void deleteById(String ownerOpenId, Long id) {
    if (id != null) {
      stallRecordsMapper.deleteById(id, ownerOpenId);
    }
  }

  @Override
  public void clearAll(String ownerOpenId) {
    stallRecordsMapper.clearAll(ownerOpenId);
  }

  @Override
  public Map<String, Object> monthlySummary(String ownerOpenId, String month) {
    String safeMonth = month == null || month.trim().length() == 0 ? LocalDate.now().toString().substring(0, 7) : month.trim();
    List<StallRecord> records = stallRecordsMapper.listDailyByMonth(ownerOpenId, safeMonth);
    double totalRevenue = 0;
    double totalCost = 0;
    double totalProfit = 0;
    for (StallRecord record : records) {
      Map<String, Object> result = parseJson(record.getResultJson());
      totalRevenue += number(result.get("revenue"));
      totalCost += number(result.get("effectiveCost"));
      totalProfit += number(result.get("netProfit"));
    }
    Map<String, Object> summary = new LinkedHashMap<>();
    summary.put("month", safeMonth);
    summary.put("totalRevenue", totalRevenue);
    summary.put("totalCost", totalCost);
    summary.put("totalProfit", totalProfit);
    summary.put("sessionCount", records.size());
    summary.put("averageProfit", records.isEmpty() ? 0 : totalProfit / records.size());
    return summary;
  }

  private List<RecordResponse> toResponseList(List<StallRecord> records) {
    List<RecordResponse> responses = new ArrayList<>();
    if (records == null) {
      return responses;
    }
    for (StallRecord record : records) {
      responses.add(toResponse(record));
    }
    return responses;
  }

  private RecordResponse toResponse(StallRecord record) {
    RecordResponse response = new RecordResponse();
    response.setId(record.getId());
    response.setType(record.getType());
    response.setTitle(record.getTitle());
    response.setDate(record.getDate());
    response.setInput(parseJson(record.getInputJson()));
    response.setResult(parseJson(record.getResultJson()));
    response.setCreatedAt(record.getCreatedAt());
    response.setUpdatedAt(record.getUpdatedAt());
    return response;
  }

  private String resolveTitle(RecordCreateRequest request, Map<String, Object> input) {
    if (request.getTitle() != null && request.getTitle().trim().length() > 0) {
      return request.getTitle().trim();
    }
    String type = request.getType();
    if ("daily".equals(type)) {
      return stringValue(input.get("stallName"), stringValue(input.get("date"), "今天赚了吗"));
    }
    if ("breakeven".equals(type)) {
      return stringValue(input.get("title"), "回本测算");
    }
    if ("product".equals(type)) {
      return stringValue(input.get("productName"), "单品测算");
    }
    if ("clearance".equals(type)) {
      return stringValue(input.get("productName"), "清货测算");
    }
    return "出摊记录";
  }

  private String resolveDate(RecordCreateRequest request, Map<String, Object> input) {
    if (request.getDate() != null && request.getDate().trim().length() > 0) {
      return request.getDate().trim();
    }
    return stringValue(input.get("date"), LocalDate.now().toString());
  }

  private String stringValue(Object value, String fallback) {
    if (value == null) {
      return fallback;
    }
    String text = String.valueOf(value).trim();
    return text.length() == 0 ? fallback : text;
  }

  private String toJson(Object value) {
    try {
      return objectMapper.writeValueAsString(value);
    } catch (Exception e) {
      throw new IllegalStateException("JSON序列化失败", e);
    }
  }

  private Map<String, Object> parseJson(String json) {
    try {
      if (json == null || json.trim().length() == 0) {
        return new LinkedHashMap<>();
      }
      return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
    } catch (Exception e) {
      return new LinkedHashMap<>();
    }
  }

  private double number(Object value) {
    if (value instanceof Number) {
      return ((Number) value).doubleValue();
    }
    if (value == null) {
      return 0;
    }
    try {
      return Double.parseDouble(String.valueOf(value));
    } catch (NumberFormatException e) {
      return 0;
    }
  }
}

