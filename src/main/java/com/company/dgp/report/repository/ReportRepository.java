package com.company.dgp.report.repository;

import com.company.dgp.report.domain.Report;
import com.company.dgp.report.domain.ReportVersion;
import com.company.dgp.report.dto.ReportQueryRequest;

import java.util.List;
import java.util.Optional;

public interface ReportRepository {

    Optional<Report> findById(Long id);

    List<Report> findByCondition(ReportQueryRequest request);

    Optional<ReportVersion> findVersionById(Long id);

    List<ReportVersion> findVersions(Long reportId);

    void delete(Long reportId, Long deletedBy);
}
