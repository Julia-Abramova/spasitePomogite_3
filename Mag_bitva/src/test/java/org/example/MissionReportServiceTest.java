package org.example;

import org.example.model.Mission;
import org.example.service.MissionArchiveService;
import org.example.service.MissionReportService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MissionReportServiceTest {

    private final MissionReportService reportService = new MissionReportService(new StubMissionArchiveService());

    @Test
    void normalizeFormatUsesTextAsDefaultAndAcceptsJson() {
        assertThat(reportService.normalizeFormat(null)).isEqualTo("text");
        assertThat(reportService.normalizeFormat("")).isEqualTo("text");
        assertThat(reportService.normalizeFormat("JSON")).isEqualTo("json");
    }

    @Test
    void normalizeFormatRejectsUnknownFormat() {
        assertThatThrownBy(() -> reportService.normalizeFormat("xml"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("xml");
    }

    @Test
    void createsTextReportThroughNavigatorStrategy() {
        String report = reportService.createReport(1L, "text");

        assertThat(report).contains("M-001");
        assertThat(report).contains("Shibuya station");
        assertThat(report).contains("Black Flash");
        assertThat(report).contains("Jogo");
    }

    @Test
    void createsJsonReportThroughNavigatorStrategy() {
        String report = reportService.createReport(1L, "json");

        assertThat(report).contains("\"missionId\" : \"M-001\"");
        assertThat(report).contains("\"location\" : \"Shibuya station\"");
        assertThat(report).contains("\"operationTags\" : [ \"urgent\" ]");
    }

    private static final class StubMissionArchiveService extends MissionArchiveService {

        private StubMissionArchiveService() {
            super(null);
        }

        @Override
        public Mission findById(Long id) {
            return TestMissionFactory.mission();
        }
    }
}
