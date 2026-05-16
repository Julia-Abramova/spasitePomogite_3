package org.example.web.dto;

public record MissionReportDto(
        Long id,
        String missionId,
        String format,
        String report
) {
}
