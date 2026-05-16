package org.example;

import org.example.model.RawMissionData;
import org.example.model.enums.EscalationRisk;
import org.example.model.enums.Mobility;
import org.example.model.enums.Outcome;
import org.example.model.enums.PublicExposureRisk;
import org.example.model.enums.Rank;
import org.example.model.enums.TechniqueType;
import org.example.model.enums.ThreatLevel;
import org.example.model.enums.Visibility;
import org.example.parsers.MissionParserChain;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class MissionParserChainTest {

    @TempDir
    Path tempDir;

    @Test
    void parsesTxtMissionIntoRawMissionData() throws Exception {
        Path file = tempDir.resolve("mission.txt");
        Files.writeString(file, TestMissionFactory.txtMission("M-TXT"));

        RawMissionData rawData = MissionParserChain.parse(file.toFile());

        assertThat(rawData.getMissionId()).isEqualTo("M-TXT");
        assertThat(rawData.getDate()).isEqualTo(LocalDate.of(2026, 5, 16));
        assertThat(rawData.getLocation()).isEqualTo("Shibuya station");
        assertThat(rawData.getOutcome()).isEqualTo(Outcome.SUCCESS);
        assertThat(rawData.getDamageCost()).isEqualTo(3000L);
        assertThat(rawData.getNote()).isEqualTo("Controlled operation");
        assertThat(rawData.getCurse().getName()).isEqualTo("Jogo");
        assertThat(rawData.getCurse().getThreatLevel()).isEqualTo(ThreatLevel.SPECIAL_GRADE);
        assertThat(rawData.getSorcerers()).hasSize(1);
        assertThat(rawData.getSorcerers().getFirst().getRank()).isEqualTo(Rank.GRADE_1);
        assertThat(rawData.getTechniques()).hasSize(1);
        assertThat(rawData.getTechniques().getFirst().getType()).isEqualTo(TechniqueType.BODY);
        assertThat(rawData.getEconomicAssessment().getTotalDamageCost()).isEqualTo(3000L);
        assertThat(rawData.getCivilianImpact().getPublicExposureRisk()).isEqualTo(PublicExposureRisk.LOW);
        assertThat(rawData.getEnemyActivity().getMobility()).isEqualTo(Mobility.HIGH);
        assertThat(rawData.getEnemyActivity().getEscalationRisk()).isEqualTo(EscalationRisk.MEDIUM);
        assertThat(rawData.getEnemyActivity().getTargetPriority()).containsExactly("station");
        assertThat(rawData.getEnemyActivity().getAttackPatterns()).containsExactly("fire");
        assertThat(rawData.getEnemyActivity().getCountermeasuresUsed()).containsExactly("barrier");
        assertThat(rawData.getEnvironmentConditions().getVisibility()).isEqualTo(Visibility.HIGH);
        assertThat(rawData.getEnvironmentConditions().getCursedEnergyDensity()).isEqualTo(2.5);
        assertThat(rawData.getOperationTimeline()).hasSize(1);
        assertThat(rawData.getOperationTimeline().getFirst().getTimestamps())
                .isEqualTo(LocalDateTime.of(2026, 5, 16, 20, 30));
        assertThat(rawData.getOperationTags()).containsExactly("urgent");
        assertThat(rawData.getSupportUnits()).containsExactly("medical");
        assertThat(rawData.getRecommendations()).containsExactly("monitor residual energy");
        assertThat(rawData.getArtifactsRecovered()).containsExactly("finger");
        assertThat(rawData.getEvacuationZones()).containsExactly("zone-a");
        assertThat(rawData.getStatusEffects()).containsExactly("fatigue");
    }
}
