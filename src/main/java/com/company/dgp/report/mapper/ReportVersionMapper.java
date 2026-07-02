package com.company.dgp.report.mapper;

import com.company.dgp.common.mapper.DgpMapper;
import com.company.dgp.report.domain.ReportVersion;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ReportVersionMapper extends DgpMapper {

    int insert(ReportVersion version);

    ReportVersion selectById(@Param("id") Long id);

    List<ReportVersion> selectByReportId(@Param("reportId") Long reportId);

    int updateStatus(
            @Param("id") Long id,
            @Param("status") String status,
            @Param("failureReason") String failureReason,
            @Param("updatedBy") Long updatedBy
    );

    int updateFiles(
            @Param("id") Long id,
            @Param("wordFileId") Long wordFileId,
            @Param("pdfFileId") Long pdfFileId,
            @Param("markdownFileId") Long markdownFileId,
            @Param("previewFileId") Long previewFileId,
            @Param("updatedBy") Long updatedBy
    );

    int logicalDeleteByReportId(@Param("reportId") Long reportId, @Param("updatedBy") Long updatedBy);
}
