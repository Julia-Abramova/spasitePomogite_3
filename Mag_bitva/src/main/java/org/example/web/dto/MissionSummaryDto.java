package org.example.web.dto;

import org.example.model.Mission;
import org.example.model.enums.Outcome;

import java.time.LocalDate;

public record MissionSummaryDto(
        Long id,
        String missionId,
        LocalDate date,
        String location,
        Outcome outcome,
        Long damageCost
) {
    public static MissionSummaryDto from(Mission mission) {
        return new MissionSummaryDto(
                mission.getId(),
                mission.getMissionId(),
                mission.getDate(),
                mission.getLocation(),
                mission.getOutcome(),
                mission.getDamageCost()
        );
    }
}
