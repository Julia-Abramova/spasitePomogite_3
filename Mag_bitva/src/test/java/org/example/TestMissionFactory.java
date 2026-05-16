package org.example;

import org.example.model.Mission;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class TestMissionFactory {

    private TestMissionFactory() {
    }

    public static Mission mission() {
        Mission mission = new Mission();
        mission.setId(1L);
        mission.setMissionId("M-001");
        mission.setDate(LocalDate.of(2026, 5, 16));
        mission.setLocation("Shibuya station");
        mission.setOutcome(Outcome.SUCCESS);
        mission.setDamageCost(3000L);
        mission.setNote("Controlled operation");
        mission.setCurse(new Curse("Jogo", ThreatLevel.SPECIAL_GRADE));
        mission.addSorcerer(new Sorcerer("Itadori", Rank.GRADE_1));
        mission.addTechnique(new Technique("Black Flash", TechniqueType.BODY, "Itadori", 1200L));

        EconomicAssessment economicAssessment = new EconomicAssessment();
        economicAssessment.setTotalDamageCost(3000L);
        economicAssessment.setInfrastructureDamage(1000L);
        economicAssessment.setCommercialDamage(1500L);
        economicAssessment.setTransportDamage(500L);
        economicAssessment.setRecoveryEstimateDays(7);
        economicAssessment.setInsuranceCovered(true);
        mission.setEconomicAssessment(economicAssessment);

        mission.setCivilianImpact(new CivilianImpact(15, 1, 0, PublicExposureRisk.LOW));

        EnemyActivity enemyActivity = new EnemyActivity();
        enemyActivity.setBehaviorType("aggressive");
        enemyActivity.setMobility(Mobility.HIGH);
        enemyActivity.setEscalationRisk(EscalationRisk.MEDIUM);
        enemyActivity.setTargetPriority(List.of("station"));
        enemyActivity.setAttackPatterns(List.of("fire"));
        enemyActivity.setCountermeasuresUsed(List.of("barrier"));
        mission.setEnemyActivity(enemyActivity);

        mission.setEnvironmentConditions(new EnvironmentConditions("clear", "evening", Visibility.HIGH, 2.5));
        mission.addOperationTimeline(new OperationTimeline(
                LocalDateTime.of(2026, 5, 16, 20, 30),
                "START",
                "Mission started"
        ));
        mission.addOperationTag("urgent");
        mission.addSupportUnit("medical");
        mission.addRecommendation("monitor residual energy");
        mission.addArtifactRecovered("finger");
        mission.addEvacuationZone("zone-a");
        mission.addStatusEffect("fatigue");
        return mission;
    }

    public static String txtMission(String missionId) {
        return """
                [MISSION]
                missionId=%s
                date=2026-05-16
                location=Shibuya station
                outcome=SUCCESS
                damageCost=3000
                note=Controlled operation

                [CURSE]
                name=Jogo
                threatLevel=SPECIAL_GRADE

                [SORCERER]
                name=Itadori
                rank=GRADE_1

                [TECHNIQUE]
                name=Black Flash
                type=BODY
                owner=Itadori
                damage=1200

                [ECONOMIC]
                totalDamageCost=3000
                infrastructureDamage=1000
                commercialDamage=1500
                transportDamage=500
                recoveryEstimateDays=7
                insuranceCovered=true

                [CIVILIAN]
                evacuated=15
                injured=1
                missing=0
                publicExposureRisk=LOW

                [ENEMY]
                behaviorType=aggressive
                mobility=HIGH
                escalationRisk=MEDIUM
                targetPriority=station
                attackPatterns=fire
                countermeasuresUsed=barrier

                [ENVIRONMENT]
                weather=clear
                timeOfDay=evening
                visibility=HIGH
                cursedEnergyDensity=2.5

                [TIMELINE]
                timestamps=2026-05-16T20:30:00
                type=START
                description=Mission started

                [OPERATIONTAGS]
                tag=urgent

                [SUPPORTUNITS]
                unit=medical

                [RECOMMENDATIONS]
                recommendation=monitor residual energy

                [ARTIFACTSRECOVERED]
                artifact=finger

                [EVACUATIONZONES]
                zone=zone-a

                [STATUSEFFECTS]
                effect=fatigue
                """.formatted(missionId);
    }
}
