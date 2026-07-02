package com.company.dgp.report.application;

import com.company.dgp.common.exception.BusinessException;
import com.company.dgp.file.application.FileFacade;
import com.company.dgp.report.domain.Report;
import com.company.dgp.report.domain.ReportStatus;
import com.company.dgp.report.domain.ReportVersion;
import com.company.dgp.report.dto.ReportAccessUrlResponse;
import com.company.dgp.report.dto.ReportCreateCommand;
import com.company.dgp.report.dto.ReportDetailResponse;
import com.company.dgp.report.dto.ReportVersionCreateCommand;
import com.company.dgp.report.dto.ReportVersionFilesCommand;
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
import static org.mockito.Mockito.any;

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
    void createDraftReportCreatesReportAndInitialVersion() {
        when(reportRepository.save(any(Report.class))).thenAnswer(invocation -> {
            Report report = invocation.getArgument(0);
            report.setId(1L);
            return report;
        });
        when(reportRepository.saveVersion(any(ReportVersion.class))).thenAnswer(invocation -> {
            ReportVersion version = invocation.getArgument(0);
            version.setId(2L);
            return version;
        });

        ReportDetailResponse response = service.createDraftReport(new ReportCreateCommand(
                "R001",
                "demo",
                "CRYPTO",
                3L,
                4L,
                "1.0",
                "1.0",
                "{\"foo\":\"bar\"}",
                "description",
                99L
        ));

        assertThat(response.report().id()).isEqualTo(1L);
        assertThat(response.report().currentVersionId()).isEqualTo(2L);
        assertThat(response.currentVersion().status()).isEqualTo(ReportStatus.DRAFT);
        verify(reportRepository).updateCurrentVersion(1L, 2L, 99L);
    }

    @Test
    void createVersionCreatesNewVersionAndSetsCurrentVersion() {
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report()));
        when(reportRepository.saveVersion(any(ReportVersion.class))).thenAnswer(invocation -> {
            ReportVersion version = invocation.getArgument(0);
            version.setId(3L);
            return version;
        });

        assertThat(service.createVersion(new ReportVersionCreateCommand(
                1L,
                "2.0",
                3L,
                4L,
                "1.0",
                "{}",
                99L
        )).id()).isEqualTo(3L);
        verify(reportRepository).updateCurrentVersion(1L, 3L, 99L);
    }

    @Test
    void createDraftReportRejectsMissingReportName() {
        assertThatThrownBy(() -> service.createDraftReport(new ReportCreateCommand(
                null,
                "",
                "CRYPTO",
                null,
                null,
                null,
                null,
                null,
                null,
                1L
        ))).hasMessage("report name is required");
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

    @Test
    void updateVersionFilesDelegatesToRepository() {
        when(reportRepository.findVersionById(2L)).thenReturn(Optional.of(version()));

        service.updateVersionFiles(new ReportVersionFilesCommand(2L, 10L, null, null, 13L, 99L));

        verify(reportRepository).updateVersionFiles(2L, 10L, null, null, 13L, 99L);
    }

    @Test
    void updateVersionStatusRejectsMissingStatus() {
        when(reportRepository.findVersionById(2L)).thenReturn(Optional.of(version()));

        assertThatThrownBy(() -> service.updateVersionStatus(2L, "", null, 99L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("report status is required");
    }

    @Test
    void updateReportStatusRejectsInvalidStatus() {
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report()));

        assertThatThrownBy(() -> service.updateReportStatus(1L, "UNKNOWN", 99L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("report status is invalid");
    }

    @Test
    void updateReportStatusAcceptsKnownStatus() {
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report()));

        service.updateReportStatus(1L, ReportStatus.COMPLETED, 99L);

        verify(reportRepository).updateStatus(1L, ReportStatus.COMPLETED, 99L);
    }

    @Test
    void setCurrentVersionRejectsVersionFromOtherReport() {
        ReportVersion version = version();
        version.setReportId(99L);
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report()));
        when(reportRepository.findVersionById(2L)).thenReturn(Optional.of(version));

        assertThatThrownBy(() -> service.setCurrentVersion(1L, 2L, 99L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("report version does not belong to report");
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
