package com.company.dgp.report.mapper;

import com.company.dgp.common.mapper.DgpMapper;
import com.company.dgp.report.domain.ReportVersion;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ReportVersionMapper extends DgpMapper {

    ReportVersion selectById(@Param("id") Long id);

    List<ReportVersion> selectByReportId(@Param("reportId") Long reportId);

    int logicalDeleteByReportId(@Param("reportId") Long reportId, @Param("updatedBy") Long updatedBy);
}
