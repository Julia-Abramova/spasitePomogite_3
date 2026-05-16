package org.example.service;

import org.example.model.Mission;
import org.example.report.JsonMissionReportStrategy;
import org.example.report.MissionReportNavigator;
import org.example.report.MissionReportStrategy;
import org.example.report.TextMissionReportStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class MissionReportService {

    private final MissionArchiveService missionArchiveService;

    public MissionReportService(MissionArchiveService missionArchiveService) {
        this.missionArchiveService = missionArchiveService;
    }

    @Transactional(readOnly = true)
    public String createReport(Long missionId, String format) {
        Mission mission = missionArchiveService.findById(missionId);
        MissionReportNavigator navigator = new MissionReportNavigator(strategyFor(format));
        return navigator.createReport(mission);
    }

    public String normalizeFormat(String format) {
        if (format == null || format.isBlank()) {
            return "text";
        }
        String normalized = format.toLowerCase(Locale.ROOT);
        if (!normalized.equals("text") && !normalized.equals("json")) {
            throw new IllegalArgumentException("Неизвестный формат отчета: " + format);
        }
        return normalized;
    }

    private MissionReportStrategy strategyFor(String format) {
        return switch (normalizeFormat(format)) {
            case "json" -> new JsonMissionReportStrategy();
            case "text" -> new TextMissionReportStrategy();
            default -> throw new IllegalArgumentException("Неизвестный формат отчета: " + format);
        };
    }
}
