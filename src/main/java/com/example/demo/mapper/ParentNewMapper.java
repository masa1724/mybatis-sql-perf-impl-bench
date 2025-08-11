package com.example.demo.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ParentNewMapper {
        int insertMultiRow(@Param("rows") List<ParentNewRow> parentRows);
}