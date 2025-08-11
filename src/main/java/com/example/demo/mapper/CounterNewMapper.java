package com.example.demo.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Flush;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.executor.BatchResult;

@Mapper
public interface CounterNewMapper {
        // 単一レコードインサート
        int insert(@Param("row") CounterAggRow row);

        // 複数レコード一括インサート
        int insertMultiRow(@Param("rows") List<CounterAggRow> rows);

        // CSVの内容をバルクインサート
        int bulkInsert(@Param("csvPath") String csvPath);

        // SELECTの集計結果をそのままDBにインサート
        int aggAllAndInsert(
                        @Param("oldManageId") String oldManageId,
                        @Param("newManageId") String newManageId,
                        @Param("sysdate") LocalDateTime sysdate);

        @Flush
        List<BatchResult> flush();
}
