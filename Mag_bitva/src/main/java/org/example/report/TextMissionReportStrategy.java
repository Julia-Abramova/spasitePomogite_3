package org.example.report;

import org.example.model.Mission;
import org.example.model.Parts_of_the_mission.CivilianImpact;
import org.example.model.Parts_of_the_mission.Curse;
import org.example.model.Parts_of_the_mission.EconomicAssessment;
import org.example.model.Parts_of_the_mission.EnemyActivity;
import org.example.model.Parts_of_the_mission.EnvironmentConditions;
import org.example.model.Parts_of_the_mission.OperationTimeline;
import org.example.model.Parts_of_the_mission.Sorcerer;
import org.example.model.Parts_of_the_mission.Technique;

import java.util.List;

public class TextMissionReportStrategy implements MissionReportStrategy {

    private static final String NL = System.lineSeparator();

    @Override
    public String createReport(Mission mission) {
        if (mission == null) {
            return "Ошибка: миссия не загружена.";
        }

        StringBuilder report = new StringBuilder();
        report.append("=".repeat(70)).append(NL);
        report.append("МИССИЯ: ").append(valueOrDash(mission.getMissionId())).append(NL);
        report.append("Дата:     ").append(valueOrDash(mission.getDate())).append(NL);
        report.append("Место:    ").append(valueOrDash(mission.getLocation())).append(NL);
        report.append("Статус:   ").append(mission.getOutcome() != null ? mission.getOutcome() : "UNKNOWN").append(NL);
        report.append("Урон:     ").append(mission.getDamageCost() != null ? mission.getDamageCost() + " ¥" : "—").append(NL);

        if (mission.getNote() != null && !mission.getNote().isEmpty()) {
            report.append("Примечание: ").append(mission.getNote()).append(NL);
        }

        report.append("=".repeat(70)).append(NL);

        appendCurse(report, mission.getCurse());
        appendSorcerers(report, mission.getSorcerers());
        appendTechniques(report, mission.getTechniques());
        appendEconomicAssessment(report, mission.getEconomicAssessment());
        appendCivilianImpact(report, mission.getCivilianImpact());
        appendEnemyActivity(report, mission.getEnemyActivity());
        appendEnvironmentConditions(report, mission.getEnvironmentConditions());
        appendOperationTimeline(report, mission.getOperationTimeline());
        appendStringList(report, "Теги операции", mission.getOperationTags());
        appendStringList(report, "Поддержка", mission.getSupportUnits());
        appendStringList(report, "Рекомендации", mission.getRecommendations());
        appendStringList(report, "Артефакты", mission.getArtifactsRecovered());
        appendStringList(report, "Зоны эвакуации", mission.getEvacuationZones());
        appendStringList(report, "Статусные эффекты", mission.getStatusEffects());

        report.append("=".repeat(70)).append(NL);
        report.append("Анализ миссии завершён.").append(NL);
        return report.toString();
    }

    private void appendCurse(StringBuilder report, Curse curse) {
        if (curse == null || curse.getName() == null || curse.getName().isEmpty()) {
            return;
        }
        report.append(NL).append("ПРОКЛЯТИЕ:").append(NL);
        report.append("  Имя:            ").append(curse.getName()).append(NL);
        report.append("  Уровень угрозы: ").append(valueOrDash(curse.getThreatLevel())).append(NL);
    }

    private void appendSorcerers(StringBuilder report, List<Sorcerer> sorcerers) {
        if (sorcerers == null || sorcerers.isEmpty()) {
            return;
        }
        report.append(NL).append("УЧАСТНИКИ:").append(NL);
        for (Sorcerer sorcerer : sorcerers) {
            report.append("  - ")
                    .append(valueOrDash(sorcerer.getName()))
                    .append(" (")
                    .append(valueOrDash(sorcerer.getRank()))
                    .append(")")
                    .append(NL);
        }
    }

    private void appendTechniques(StringBuilder report, List<Technique> techniques) {
        if (techniques == null || techniques.isEmpty()) {
            return;
        }
        report.append(NL).append("ПРИМЕНЁННЫЕ ТЕХНИКИ:").append(NL);
        for (Technique technique : techniques) {
            long damage = technique.getDamage() != null ? technique.getDamage() : 0;
            report.append(String.format("  * %s [%s] (владелец: %s) урон: %d%n",
                    valueOrDash(technique.getName()),
                    valueOrDash(technique.getType()),
                    valueOrDash(technique.getOwner()),
                    damage));
        }
    }

    private void appendEconomicAssessment(StringBuilder report, EconomicAssessment assessment) {
        if (assessment == null) {
            return;
        }
        report.append(NL).append("ЭКОНОМИЧЕСКАЯ ОЦЕНКА:").append(NL);
        report.append("  Общий ущерб:          ").append(assessment.getTotalDamageCost()).append(" ¥").append(NL);
        report.append("  Инфраструктура:       ").append(assessment.getInfrastructureDamage()).append(" ¥").append(NL);
        report.append("  Коммерческий ущерб:   ").append(assessment.getCommercialDamage()).append(" ¥").append(NL);
        report.append("  Транспорт:            ").append(assessment.getTransportDamage()).append(" ¥").append(NL);
        if (assessment.getRecoveryEstimateDays() > 0) {
            report.append("  Срок восстановления:  ").append(assessment.getRecoveryEstimateDays()).append(" дней").append(NL);
        }
        report.append("  Страховка:            ").append(assessment.isInsuranceCovered() ? "Да" : "Нет").append(NL);
    }

    private void appendCivilianImpact(StringBuilder report, CivilianImpact impact) {
        if (impact == null) {
            return;
        }
        report.append(NL).append("ВЛИЯНИЕ НА ГРАЖДАНСКИХ:").append(NL);
        report.append("  Эвакуировано: ").append(impact.getEvacuated()).append(NL);
        report.append("  Ранено:       ").append(impact.getInjured()).append(NL);
        report.append("  Пропало:      ").append(impact.getMissing()).append(NL);
        report.append("  Риск огласки: ").append(valueOrDash(impact.getPublicExposureRisk())).append(NL);
    }

    private void appendEnemyActivity(StringBuilder report, EnemyActivity activity) {
        if (activity == null || activity.getBehaviorType() == null || activity.getBehaviorType().isEmpty()) {
            return;
        }
        report.append(NL).append("АКТИВНОСТЬ ПРОТИВНИКА:").append(NL);
        report.append("  Тип поведения:     ").append(activity.getBehaviorType()).append(NL);
        report.append("  Риск эскалации:    ").append(valueOrDash(activity.getEscalationRisk())).append(NL);
        report.append("  Мобильность:       ").append(valueOrDash(activity.getMobility())).append(NL);

        if (!activity.getTargetPriority().isEmpty()) {
            report.append("  Приоритет целей:   ").append(String.join(", ", activity.getTargetPriority())).append(NL);
        }
        appendNestedStringList(report, "  Паттерны атаки:", activity.getAttackPatterns());
        appendNestedStringList(report, "  Принятые меры:", activity.getCountermeasuresUsed());
    }

    private void appendEnvironmentConditions(StringBuilder report, EnvironmentConditions environment) {
        if (environment == null) {
            return;
        }
        report.append(NL).append("УСЛОВИЯ ОКРУЖЕНИЯ:").append(NL);
        if (environment.getWeather() != null && !environment.getWeather().isEmpty()) {
            report.append("  Погода:            ").append(environment.getWeather()).append(NL);
        }
        if (environment.getTimeOfDay() != null && !environment.getTimeOfDay().isEmpty()) {
            report.append("  Время суток:       ").append(environment.getTimeOfDay()).append(NL);
        }
        report.append("  Видимость:         ").append(valueOrDash(environment.getVisibility())).append(NL);
        if (environment.getCursedEnergyDensity() != null && environment.getCursedEnergyDensity() > 0) {
            report.append("  Плотность проклятой энергии: ")
                    .append(environment.getCursedEnergyDensity())
                    .append(NL);
        }
    }

    private void appendOperationTimeline(StringBuilder report, List<OperationTimeline> timeline) {
        if (timeline == null || timeline.isEmpty()) {
            return;
        }
        report.append(NL).append("ХРОНОЛОГИЯ ОПЕРАЦИИ:").append(NL);
        for (OperationTimeline event : timeline) {
            report.append("  ")
                    .append(valueOrDash(event.getTimestamps()))
                    .append(" | ")
                    .append(valueOrDash(event.getType()))
                    .append(" | ")
                    .append(valueOrDash(event.getDescription()))
                    .append(NL);
        }
    }

    private void appendStringList(StringBuilder report, String title, List<String> values) {
        if (values == null || values.isEmpty()) {
            return;
        }
        report.append(NL).append(title.toUpperCase()).append(":").append(NL);
        for (String value : values) {
            report.append("  - ").append(value).append(NL);
        }
    }

    private void appendNestedStringList(StringBuilder report, String title, List<String> values) {
        if (values == null || values.isEmpty()) {
            return;
        }
        report.append(title).append(NL);
        for (String value : values) {
            report.append("    - ").append(value).append(NL);
        }
    }

    private String valueOrDash(Object value) {
        return value != null ? value.toString() : "—";
    }
}
