package org.example.web.dto;

import org.example.model.Mission;
import org.example.model.Parts_of_the_mission.CivilianImpact;
import org.example.model.Parts_of_the_mission.Curse;
import org.example.model.Parts_of_the_mission.EconomicAssessment;
import org.example.model.Parts_of_the_mission.EnemyActivity;
import org.example.model.Parts_of_the_mission.EnvironmentConditions;
import org.example.model.Parts_of_the_mission.OperationTimeline;
import org.example.model.Parts_of_the_mission.Sorcerer;
import org.example.model.Parts_of_the_mission.Technique;
import org.example.model.enums.Outcome;

import java.time.LocalDate;
import java.util.List;

public record MissionDetailsDto(
        Long id,
        String missionId,
        LocalDate date,
        String location,
        Outcome outcome,
        Long damageCost,
        String note,
        Curse curse,
        EconomicAssessment economicAssessment,
        CivilianImpact civilianImpact,
        EnemyActivity enemyActivity,
        EnvironmentConditions environmentConditions,
        List<Sorcerer> sorcerers,
        List<Technique> techniques,
        List<OperationTimeline> operationTimeline,
        List<String> operationTags,
        List<String> supportUnits,
        List<String> recommendations,
        List<String> artifactsRecovered,
        List<String> evacuationZones,
        List<String> statusEffects
) {
    public static MissionDetailsDto from(Mission mission) {
        return new MissionDetailsDto(
                mission.getId(),
                mission.getMissionId(),
                mission.getDate(),
                mission.getLocation(),
                mission.getOutcome(),
                mission.getDamageCost(),
                mission.getNote(),
                mission.getCurse(),
                mission.getEconomicAssessment(),
                mission.getCivilianImpact(),
                mission.getEnemyActivity(),
                mission.getEnvironmentConditions(),
                mission.getSorcerers(),
                mission.getTechniques(),
                mission.getOperationTimeline(),
                mission.getOperationTags(),
                mission.getSupportUnits(),
                mission.getRecommendations(),
                mission.getArtifactsRecovered(),
                mission.getEvacuationZones(),
                mission.getStatusEffects()
        );
    }
}
