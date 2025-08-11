package com.example.demo.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.cursor.Cursor;

@Mapper
public interface CounterMapper {
        // ID単位に集計
        List<CounterAggRow> aggCounterByBaseIds(
                        @Param("manageId") String manageId,
                        @Param("baseIds") List<String> baseIds);

        // 全ID一括集計 ＋ カーソル取得
        Cursor<CounterAggRow> aggCounterAll(
                        @Param("oldManageId") String oldManageId,
                        @Param("newManageId") String newManageId);
}