package org.example;

import org.example.model.ConcreteMissionBuilder;
import org.example.model.Director;
import org.example.model.Mission;
import org.example.model.RawMissionData;
import org.example.model.Parts_of_the_mission.CivilianImpact;
import org.example.model.Parts_of_the_mission.Curse;
import org.example.model.Parts_of_the_mission.EconomicAssessment;
import org.example.model.Parts_of_the_mission.EnemyActivity;
import org.example.model.Parts_of_the_mission.EnvironmentConditions;
import org.example.model.Parts_of_the_mission.OperationTimeline;
import org.example.model.Parts_of_the_mission.Sorcerer;
import org.example.model.Parts_of_the_mission.Technique;
import org.example.model.enums.EscalationRisk;
import org.example.model.enums.Mobility;
import org.example.model.enums.Outcome;
import org.example.model.enums.PublicExposureRisk;
import org.example.model.enums.Rank;
import org.example.model.enums.TechniqueType;
import org.example.model.enums.ThreatLevel;
import org.example.model.enums.Visibility;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DirectorTest {

    @Test
    void constructMissionCopiesRawDataIntoMission() {
        RawMissionData rawData = rawMissionData();

        Mission mission = new Director(new ConcreteMissionBuilder()).constructMission(rawData);

        assertThat(mission.getMissionId()).isEqualTo("M-DIR");
        assertThat(mission.getDate()).isEqualTo(LocalDate.of(2026, 5, 16));
        assertThat(mission.getLocation()).isEqualTo("Shibuya station");
        assertThat(mission.getOutcome()).isEqualTo(Outcome.SUCCESS);
        assertThat(mission.getDamageCost()).isEqualTo(3000L);
        assertThat(mission.getNote()).isEqualTo("Controlled operation");
        assertThat(mission.getCurse().getThreatLevel()).isEqualTo(ThreatLevel.SPECIAL_GRADE);
        assertThat(mission.getSorcerers()).hasSize(1);
        assertThat(mission.getSorcerers().getFirst().getName()).isEqualTo("Itadori");
        assertThat(mission.getTechniques()).hasSize(1);
        assertThat(mission.getTechniques().getFirst().getDamage()).isEqualTo(1200L);
        assertThat(mission.getEconomicAssessment().getRecoveryEstimateDays()).isEqualTo(7);
        assertThat(mission.getCivilianImpact().getEvacuated()).isEqualTo(15);
        assertThat(mission.getEnemyActivity().getTargetPriority()).containsExactly("station");
        assertThat(mission.getEnvironmentConditions().getVisibility()).isEqualTo(Visibility.HIGH);
        assertThat(mission.getOperationTimeline()).hasSize(1);
        assertThat(mission.getOperationTags()).containsExactly("urgent");
        assertThat(mission.getSupportUnits()).containsExactly("medical");
        assertThat(mission.getRecommendations()).containsExactly("monitor residual energy");
        assertThat(mission.getArtifactsRecovered()).containsExactly("finger");
        assertThat(mission.getEvacuationZones()).containsExactly("zone-a");
        assertThat(mission.getStatusEffects()).containsExactly("fatigue");
    }

    @Test
    void rejectsMissingBuilderOrRawData() {
        assertThatThrownBy(() -> new Director(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("MissionBuilder");

        Director director = new Director(new ConcreteMissionBuilder());
        assertThatThrownBy(() -> director.constructMission(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("RawMissionData");
    }

    private RawMissionData rawMissionData() {
        RawMissionData rawData = new RawMissionData();
        rawData.setMissionId("M-DIR");
        rawData.setDate(LocalDate.of(2026, 5, 16));
        rawData.setLocation("Shibuya station");
        rawData.setOutcome(Outcome.SUCCESS);
        rawData.setDamageCost(3000L);
        rawData.setNote("Controlled operation");
        rawData.setCurse(new Curse("Jogo", ThreatLevel.SPECIAL_GRADE));
        rawData.addSorcerer(new Sorcerer("Itadori", Rank.GRADE_1));
        rawData.addTechnique(new Technique("Black Flash", TechniqueType.BODY, "Itadori", 1200L));

        EconomicAssessment economicAssessment = new EconomicAssessment();
        economicAssessment.setTotalDamageCost(3000L);
        economicAssessment.setInfrastructureDamage(1000L);
        economicAssessment.setCommercialDamage(1500L);
        economicAssessment.setTransportDamage(500L);
        economicAssessment.setRecoveryEstimateDays(7);
        economicAssessment.setInsuranceCovered(true);
        rawData.setEconomicAssessment(economicAssessment);

        rawData.setCivilianImpact(new CivilianImpact(15, 1, 0, PublicExposureRisk.LOW));

        EnemyActivity enemyActivity = new EnemyActivity();
        enemyActivity.setBehaviorType("aggressive");
        enemyActivity.setMobility(Mobility.HIGH);
        enemyActivity.setEscalationRisk(EscalationRisk.MEDIUM);
        enemyActivity.setTargetPriority(List.of("station"));
        enemyActivity.setAttackPatterns(List.of("fire"));
        enemyActivity.setCountermeasuresUsed(List.of("barrier"));
        rawData.setEnemyActivity(enemyActivity);

        rawData.setEnvironmentConditions(new EnvironmentConditions("clear", "evening", Visibility.HIGH, 2.5));
        rawData.addOperationTimeline(new OperationTimeline(
                LocalDateTime.of(2026, 5, 16, 20, 30),
                "START",
                "Mission started"
        ));
        rawData.addOperationTag("urgent");
        rawData.addSupportUnit("medical");
        rawData.addRecommendation("monitor residual energy");
        rawData.addArtifactRecovered("finger");
        rawData.addEvacuationZone("zone-a");
        rawData.addStatusEffect("fatigue");
        return rawData;
    }
}
