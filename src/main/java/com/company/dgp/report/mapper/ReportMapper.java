package com.company.dgp.report.mapper;

import com.company.dgp.common.mapper.DgpMapper;
import com.company.dgp.report.domain.Report;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReportMapper extends DgpMapper {

    int insert(Report report);

    Report selectById(@Param("id") Long id);

    List<Report> selectByCondition(
            @Param("reportType") String reportType,
            @Param("status") String status,
            @Param("createdBy") Long createdBy,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("keyword") String keyword
    );

    int updateCurrentVersion(@Param("id") Long id, @Param("currentVersionId") Long currentVersionId, @Param("updatedBy") Long updatedBy);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("updatedBy") Long updatedBy);

    int logicalDelete(@Param("id") Long id, @Param("updatedBy") Long updatedBy);
}
