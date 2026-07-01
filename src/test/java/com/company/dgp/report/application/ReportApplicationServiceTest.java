package com.company.dgp.report.application;

import com.company.dgp.common.exception.BusinessException;
import com.company.dgp.file.application.FileFacade;
import com.company.dgp.report.domain.Report;
import com.company.dgp.report.domain.ReportVersion;
import com.company.dgp.report.dto.ReportAccessUrlResponse;
import com.company.dgp.report.repository.ReportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportApplicationServiceTest {

    private ReportRepository reportRepository;
    private FileFacade fileFacade;
    private ReportApplicationService service;

    @BeforeEach
    void setUp() {
        reportRepository = mock(ReportRepository.class);
        fileFacade = mock(FileFacade.class);
        service = new ReportApplicationService(reportRepository, fileFacade);
    }

    @Test
    void getReportThrowsWhenReportNotFound() {
        when(reportRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getReport(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("report not found");
    }

    @Test
    void getReportThrowsWhenCurrentVersionNotFound() {
        Report report = report();
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report));
        when(reportRepository.findVersionById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getReport(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("report current version not found");
    }

    @Test
    void getReportThrowsWhenCurrentVersionBelongsToOtherReport() {
        ReportVersion version = version();
        version.setReportId(99L);
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report()));
        when(reportRepository.findVersionById(2L)).thenReturn(Optional.of(version));

        assertThatThrownBy(() -> service.getReport(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("report current version not found");
    }

    @Test
    void listVersionsReturnsVersionResponses() {
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report()));
        when(reportRepository.findVersions(1L)).thenReturn(List.of(version()));

        assertThat(service.listVersions(1L)).hasSize(1);
        assertThat(service.listVersions(1L).get(0).versionNo()).isEqualTo("1.0");
    }

    @Test
    void generatePreviewUrlUsesPreviewFileFirst() {
        ReportVersion version = version();
        version.setPreviewFileId(10L);
        version.setPdfFileId(11L);
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report()));
        when(reportRepository.findVersionById(2L)).thenReturn(Optional.of(version));
        when(fileFacade.generateDownloadUrl(10L, Duration.ofSeconds(600))).thenReturn("http://preview");

        ReportAccessUrlResponse response = service.generatePreviewUrl(1L, 600);

        assertThat(response.url()).isEqualTo("http://preview");
        assertThat(response.usage()).isEqualTo("PREVIEW");
    }

    @Test
    void generatePreviewUrlThrowsWhenFileMissing() {
        ReportVersion version = version();
        version.setPreviewFileId(null);
        version.setPdfFileId(null);
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report()));
        when(reportRepository.findVersionById(2L)).thenReturn(Optional.of(version));

        assertThatThrownBy(() -> service.generatePreviewUrl(1L, 600))
                .isInstanceOf(BusinessException.class)
                .hasMessage("report preview file not found");
    }

    @Test
    void generateDownloadUrlUsesDocxFile() {
        ReportVersion version = version();
        version.setWordFileId(20L);
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report()));
        when(reportRepository.findVersionById(2L)).thenReturn(Optional.of(version));
        when(fileFacade.generateDownloadUrl(20L, Duration.ofSeconds(600))).thenReturn("http://docx");

        ReportAccessUrlResponse response = service.generateDownloadUrl(1L, "DOCX", 600);

        assertThat(response.url()).isEqualTo("http://docx");
        assertThat(response.format()).isEqualTo("DOCX");
    }

    @Test
    void generateDownloadUrlThrowsWhenFileMissing() {
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report()));
        when(reportRepository.findVersionById(2L)).thenReturn(Optional.of(version()));

        assertThatThrownBy(() -> service.generateDownloadUrl(1L, "PDF", 600))
                .isInstanceOf(BusinessException.class)
                .hasMessage("report file not found");
    }

    @Test
    void deleteDelegatesToRepository() {
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report()));

        service.delete(1L, 99L);

        verify(reportRepository).delete(1L, 99L);
    }

    private Report report() {
        Report report = new Report();
        report.setId(1L);
        report.setReportCode("R001");
        report.setReportName("demo");
        report.setReportType("CRYPTO");
        report.setCurrentVersionId(2L);
        return report;
    }

    private ReportVersion version() {
        ReportVersion version = new ReportVersion();
        version.setId(2L);
        version.setReportId(1L);
        version.setVersionNo("1.0");
        return version;
    }
}
