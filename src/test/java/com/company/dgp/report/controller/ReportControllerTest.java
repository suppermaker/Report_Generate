package com.company.dgp.report.controller;

import com.company.dgp.common.result.PageResult;
import com.company.dgp.report.application.ReportFacade;
import com.company.dgp.report.dto.ReportAccessUrlResponse;
import com.company.dgp.report.dto.ReportDetailResponse;
import com.company.dgp.report.dto.ReportResponse;
import com.company.dgp.report.dto.ReportVersionResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportFacade reportFacade;

    @Test
    void listReportsReturnsPageResult() throws Exception {
        when(reportFacade.pageReports(any(), any(Integer.class), any(Integer.class)))
                .thenReturn(PageResult.of(List.of(reportResponse()), 1, 1, 10));

        mockMvc.perform(get("/api/reports")
                        .param("reportType", "CRYPTO")
                        .param("status", "COMPLETED")
                        .param("createdBy", "1")
                        .param("startTime", "2026-07-01T00:00:00")
                        .param("endTime", "2026-07-31T23:59:59")
                        .param("keyword", "demo")
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].reportCode").value("R001"));
    }

    @Test
    void getReportReturnsDetail() throws Exception {
        when(reportFacade.getReport(1L)).thenReturn(new ReportDetailResponse(reportResponse(), versionResponse()));

        mockMvc.perform(get("/api/reports/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.report.reportName").value("demo"))
                .andExpect(jsonPath("$.data.currentVersion.versionNo").value("1.0"));
    }

    @Test
    void listVersionsReturnsVersions() throws Exception {
        when(reportFacade.listVersions(1L)).thenReturn(List.of(versionResponse()));

        mockMvc.perform(get("/api/reports/1/versions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].versionNo").value("1.0"));
    }

    @Test
    void previewUrlReturnsUrl() throws Exception {
        when(reportFacade.generatePreviewUrl(1L, 600))
                .thenReturn(accessUrl("PREVIEW", "PREVIEW"));

        mockMvc.perform(get("/api/reports/1/preview-url"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url").value("http://signed-url"))
                .andExpect(jsonPath("$.data.usage").value("PREVIEW"));
    }

    @Test
    void downloadUrlReturnsUrl() throws Exception {
        when(reportFacade.generateDownloadUrl(1L, "DOCX", 600))
                .thenReturn(accessUrl("DOWNLOAD", "DOCX"));

        mockMvc.perform(get("/api/reports/1/download-url")
                        .param("format", "DOCX"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url").value("http://signed-url"))
                .andExpect(jsonPath("$.data.format").value("DOCX"));
    }

    @Test
    void deleteDelegatesToApplicationService() throws Exception {
        mockMvc.perform(delete("/api/reports/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        verify(reportFacade).delete(1L, null);
    }

    private ReportResponse reportResponse() {
        return new ReportResponse(
                1L,
                "R001",
                "demo",
                "CRYPTO",
                100L,
                200L,
                2L,
                "COMPLETED",
                "description",
                1L,
                1L,
                null,
                null
        );
    }

    private ReportVersionResponse versionResponse() {
        return new ReportVersionResponse(
                2L,
                1L,
                "1.0",
                "COMPLETED",
                3L,
                100L,
                200L,
                "1.0",
                "{}",
                10L,
                11L,
                12L,
                13L,
                null,
                1L,
                1L,
                null,
                null
        );
    }

    private ReportAccessUrlResponse accessUrl(String usage, String format) {
        return new ReportAccessUrlResponse(
                "http://signed-url",
                600,
                usage,
                format,
                OffsetDateTime.now().plusSeconds(600)
        );
    }
}
