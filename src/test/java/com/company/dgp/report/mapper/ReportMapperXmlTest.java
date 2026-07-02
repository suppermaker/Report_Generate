package com.company.dgp.report.mapper;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;

class ReportMapperXmlTest {

    @Test
    void reportMapperXmlCanBeParsedByMyBatis() throws Exception {
        Configuration configuration = new Configuration();

        parseMapper(configuration, "mapper/report/ReportMapper.xml");
        parseMapper(configuration, "mapper/report/ReportVersionMapper.xml");

        assertThat(configuration.hasStatement("com.company.dgp.report.mapper.ReportMapper.insert")).isTrue();
        assertThat(configuration.hasStatement("com.company.dgp.report.mapper.ReportMapper.selectById")).isTrue();
        assertThat(configuration.hasStatement("com.company.dgp.report.mapper.ReportMapper.selectByCondition")).isTrue();
        assertThat(configuration.hasStatement("com.company.dgp.report.mapper.ReportMapper.updateCurrentVersion")).isTrue();
        assertThat(configuration.hasStatement("com.company.dgp.report.mapper.ReportMapper.updateStatus")).isTrue();
        assertThat(configuration.hasStatement("com.company.dgp.report.mapper.ReportMapper.logicalDelete")).isTrue();
        assertThat(configuration.hasStatement("com.company.dgp.report.mapper.ReportVersionMapper.insert")).isTrue();
        assertThat(configuration.hasStatement("com.company.dgp.report.mapper.ReportVersionMapper.selectById")).isTrue();
        assertThat(configuration.hasStatement("com.company.dgp.report.mapper.ReportVersionMapper.selectByReportId")).isTrue();
        assertThat(configuration.hasStatement("com.company.dgp.report.mapper.ReportVersionMapper.updateStatus")).isTrue();
        assertThat(configuration.hasStatement("com.company.dgp.report.mapper.ReportVersionMapper.updateFiles")).isTrue();
        assertThat(configuration.hasStatement("com.company.dgp.report.mapper.ReportVersionMapper.logicalDeleteByReportId")).isTrue();
    }

    private void parseMapper(Configuration configuration, String resource) throws Exception {
        try (InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(resource)) {
            assertThat(inputStream).as(resource).isNotNull();
            XMLMapperBuilder builder = new XMLMapperBuilder(inputStream, configuration, resource, configuration.getSqlFragments());
            builder.parse();
        }
    }
}
