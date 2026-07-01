package com.company.dgp.report.mapper;

import com.company.dgp.common.mapper.DgpMapper;
import com.company.dgp.report.domain.Report;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReportMapper extends DgpMapper {

    Report selectById(@Param("id") Long id);

    List<Report> selectByCondition(
            @Param("reportType") String reportType,
            @Param("status") String status,
            @Param("createdBy") Long createdBy,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("keyword") String keyword
    );

    int logicalDelete(@Param("id") Long id, @Param("updatedBy") Long updatedBy);
}
