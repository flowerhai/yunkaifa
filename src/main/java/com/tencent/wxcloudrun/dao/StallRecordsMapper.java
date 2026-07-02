package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.StallRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StallRecordsMapper {

  void insert(StallRecord record);

  List<StallRecord> list(
      @Param("ownerOpenId") String ownerOpenId,
      @Param("type") String type,
      @Param("offset") Integer offset,
      @Param("limit") Integer limit
  );

  List<StallRecord> recent(
      @Param("ownerOpenId") String ownerOpenId,
      @Param("limit") Integer limit
  );

  StallRecord findById(
      @Param("id") Long id,
      @Param("ownerOpenId") String ownerOpenId
  );

  void deleteById(
      @Param("id") Long id,
      @Param("ownerOpenId") String ownerOpenId
  );

  void clearAll(@Param("ownerOpenId") String ownerOpenId);

  List<StallRecord> listDailyByMonth(
      @Param("ownerOpenId") String ownerOpenId,
      @Param("monthPrefix") String monthPrefix
  );
}

