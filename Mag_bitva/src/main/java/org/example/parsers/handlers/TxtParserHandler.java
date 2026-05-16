package org.example.parsers.handlers;

import org.example.model.Parts_of_the_mission.CivilianImpact;
import org.example.model.Parts_of_the_mission.Curse;
import org.example.model.Parts_of_the_mission.EconomicAssessment;
import org.example.model.Parts_of_the_mission.EnemyActivity;
import org.example.model.Parts_of_the_mission.EnvironmentConditions;
import org.example.model.Parts_of_the_mission.OperationTimeline;
import org.example.model.Parts_of_the_mission.Sorcerer;
import org.example.model.Parts_of_the_mission.Technique;
import org.example.model.RawMissionData;
import org.example.model.enums.EscalationRisk;
import org.example.model.enums.Mobility;
import org.example.model.enums.Outcome;
import org.example.model.enums.PublicExposureRisk;
import org.example.model.enums.Rank;
import org.example.model.enums.TechniqueType;
import org.example.model.enums.ThreatLevel;
import org.example.model.enums.Visibility;
import org.example.parsers.BaseMissionParser;
import org.example.parsers.MissionParseException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class TxtParserHandler extends BaseMissionParser {

    @Override
    public boolean canHandle(File file) {
        return file.getName().toLowerCase().endsWith(".txt");
    }

    @Override
    protected RawMissionData doParse(File file) throws MissionParseException {
        RawMissionData rawData = new RawMissionData();
        String currentSection = "";
        Map<String, Object> currentObjects = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                if (line.startsWith("[") && line.endsWith("]")) {
                    currentSection = line.substring(1, line.length() - 1).trim().toUpperCase(Locale.ROOT);
                    startNewSection(currentSection, rawData, currentObjects);
                    continue;
                }

                handleLine(currentSection, line, rawData, currentObjects);
            }

            return rawData;
        } catch (IOException e) {
            throw new MissionParseException("Ошибка при разборе TXT-файла: " + file.getName(), e);
        }
    }

    private void startNewSection(String section, RawMissionData rawData, Map<String, Object> currentObjects) {
        switch (section) {
            case "SORCERER" -> {
                Sorcerer sorcerer = new Sorcerer();
                rawData.addSorcerer(sorcerer);
                currentObjects.put("SORCERER", sorcerer);
            }
            case "TECHNIQUE" -> {
                Technique technique = new Technique();
                rawData.addTechnique(technique);
                currentObjects.put("TECHNIQUE", technique);
            }
            case "CURSE" -> {
                Curse curse = new Curse();
                rawData.setCurse(curse);
                currentObjects.put("CURSE", curse);
            }
            case "ENVIRONMENT" -> {
                EnvironmentConditions environment = new EnvironmentConditions();
                rawData.setEnvironmentConditions(environment);
                currentObjects.put("ENVIRONMENT", environment);
            }
            case "ECONOMICASSESSMENT", "ECONOMIC" -> {
                EconomicAssessment assessment = new EconomicAssessment();
                rawData.setEconomicAssessment(assessment);
                currentObjects.put("ECONOMIC", assessment);
            }
            case "CIVILIANIMPACT", "CIVILIAN" -> {
                CivilianImpact impact = new CivilianImpact();
                rawData.setCivilianImpact(impact);
                currentObjects.put("CIVILIAN", impact);
            }
            case "ENEMYACTIVITY", "ENEMY" -> {
                EnemyActivity activity = new EnemyActivity();
                rawData.setEnemyActivity(activity);
                currentObjects.put("ENEMY", activity);
            }
            case "TIMELINE" -> {
                OperationTimeline timeline = new OperationTimeline();
                rawData.addOperationTimeline(timeline);
                currentObjects.put("TIMELINE", timeline);
            }
            default -> {
            }
        }
    }

    private void handleLine(String section, String line, RawMissionData rawData, Map<String, Object> currentObjects) {
        KeyValue keyValue = splitLine(line);
        if (keyValue == null) {
            return;
        }

        if (section.isEmpty()) {
            parseFlatLine(keyValue.key(), keyValue.value(), rawData);
            return;
        }

        switch (section) {
            case "MISSION" -> parseMissionField(keyValue.key(), keyValue.value(), rawData);
            case "CURSE" -> parseCurseField(keyValue.key(), keyValue.value(), currentObjects);
            case "SORCERER" -> parseSorcererField(keyValue.key(), keyValue.value(), currentObjects);
            case "TECHNIQUE" -> parseTechniqueField(keyValue.key(), keyValue.value(), currentObjects);
            case "ENVIRONMENT" -> parseEnvironmentField(keyValue.key(), keyValue.value(), currentObjects);
            case "ECONOMICASSESSMENT", "ECONOMIC" -> parseEconomicField(keyValue.key(), keyValue.value(), currentObjects);
            case "CIVILIANIMPACT", "CIVILIAN" -> parseCivilianField(keyValue.key(), keyValue.value(), currentObjects);
            case "ENEMYACTIVITY", "ENEMY" -> parseEnemyField(keyValue.key(), keyValue.value(), currentObjects);
            case "TIMELINE" -> parseTimelineField(keyValue.key(), keyValue.value(), currentObjects);
            case "OPERATIONTAGS" -> rawData.addOperationTag(keyValue.value());
            case "SUPPORTUNITS" -> rawData.addSupportUnit(keyValue.value());
            case "RECOMMENDATIONS" -> rawData.addRecommendation(keyValue.value());
            case "ARTIFACTSRECOVERED" -> rawData.addArtifactRecovered(keyValue.value());
            case "EVACUATIONZONES" -> rawData.addEvacuationZone(keyValue.value());
            case "STATUSEFFECTS" -> rawData.addStatusEffect(keyValue.value());
            default -> {
            }
        }
    }

    private void parseFlatLine(String key, String value, RawMissionData rawData) {
        if (key.startsWith("curse.")) {
            Curse curse = rawData.getCurse();
            if (curse == null) {
                curse = new Curse();
                rawData.setCurse(curse);
            }
            parseCurseValue(key.substring("curse.".length()), value, curse);
            return;
        }

        if (key.startsWith("sorcerer[")) {
            int index = parseIndex(key);
            Sorcerer sorcerer = getOrCreateSorcerer(rawData, index);
            parseSorcererValue(fieldAfterIndex(key), value, sorcerer);
            return;
        }

        if (key.startsWith("technique[")) {
            int index = parseIndex(key);
            Technique technique = getOrCreateTechnique(rawData, index);
            parseTechniqueValue(fieldAfterIndex(key), value, technique);
            return;
        }

        parseMissionField(key, value, rawData);
    }

    private void parseMissionField(String key, String value, RawMissionData rawData) {
        try {
            switch (key) {
                case "missionId" -> rawData.setMissionId(value);
                case "date" -> rawData.setDate(LocalDate.parse(value));
                case "location" -> rawData.setLocation(value);
                case "outcome" -> rawData.setOutcome(Outcome.valueOf(value.toUpperCase(Locale.ROOT)));
                case "damageCost" -> rawData.setDamageCost(Long.parseLong(value));
                case "note", "comment" -> rawData.setNote(value);
                default -> {
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void parseCurseField(String key, String value, Map<String, Object> currentObjects) {
        Curse curse = (Curse) currentObjects.get("CURSE");
        if (curse != null) {
            parseCurseValue(key, value, curse);
        }
    }

    private void parseCurseValue(String key, String value, Curse curse) {
        try {
            switch (key) {
                case "name" -> curse.setName(value);
                case "threatLevel" -> curse.setThreatLevel(ThreatLevel.valueOf(value.toUpperCase(Locale.ROOT)));
                default -> {
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void parseSorcererField(String key, String value, Map<String, Object> currentObjects) {
        Sorcerer sorcerer = (Sorcerer) currentObjects.get("SORCERER");
        if (sorcerer != null) {
            parseSorcererValue(key, value, sorcerer);
        }
    }

    private void parseSorcererValue(String key, String value, Sorcerer sorcerer) {
        try {
            switch (key) {
                case "name" -> sorcerer.setName(value);
                case "rank" -> sorcerer.setRank(Rank.valueOf(value.toUpperCase(Locale.ROOT)));
                default -> {
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void parseTechniqueField(String key, String value, Map<String, Object> currentObjects) {
        Technique technique = (Technique) currentObjects.get("TECHNIQUE");
        if (technique != null) {
            parseTechniqueValue(key, value, technique);
        }
    }

    private void parseTechniqueValue(String key, String value, Technique technique) {
        try {
            switch (key) {
                case "name" -> technique.setName(value);
                case "type" -> technique.setType(TechniqueType.valueOf(value.toUpperCase(Locale.ROOT)));
                case "owner" -> technique.setOwner(value);
                case "damage" -> technique.setDamage(Long.valueOf(value));
                default -> {
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void parseEnvironmentField(String key, String value, Map<String, Object> currentObjects) {
        EnvironmentConditions environment = (EnvironmentConditions) currentObjects.get("ENVIRONMENT");
        if (environment == null) {
            return;
        }
        try {
            switch (key) {
                case "weather" -> environment.setWeather(value);
                case "timeOfDay" -> environment.setTimeOfDay(value);
                case "visibility" -> environment.setVisibility(Visibility.valueOf(value.toUpperCase(Locale.ROOT)));
                case "cursedEnergyDensity" -> environment.setCursedEnergyDensity(Double.valueOf(value));
                default -> {
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void parseEconomicField(String key, String value, Map<String, Object> currentObjects) {
        EconomicAssessment assessment = (EconomicAssessment) currentObjects.get("ECONOMIC");
        if (assessment == null) {
            return;
        }
        try {
            switch (key) {
                case "totalDamageCost" -> assessment.setTotalDamageCost(Long.parseLong(value));
                case "infrastructureDamage" -> assessment.setInfrastructureDamage(Long.parseLong(value));
                case "commercialDamage" -> assessment.setCommercialDamage(Long.parseLong(value));
                case "transportDamage" -> assessment.setTransportDamage(Long.parseLong(value));
                case "recoveryEstimateDays" -> assessment.setRecoveryEstimateDays(Integer.parseInt(value));
                case "insuranceCovered" -> assessment.setInsuranceCovered(Boolean.parseBoolean(value));
                default -> {
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void parseCivilianField(String key, String value, Map<String, Object> currentObjects) {
        CivilianImpact impact = (CivilianImpact) currentObjects.get("CIVILIAN");
        if (impact == null) {
            return;
        }
        try {
            switch (key) {
                case "evacuated" -> impact.setEvacuated(Integer.valueOf(value));
                case "injured" -> impact.setInjured(Integer.valueOf(value));
                case "missing" -> impact.setMissing(Integer.valueOf(value));
                case "publicExposureRisk" -> impact.setPublicExposureRisk(PublicExposureRisk.valueOf(value.toUpperCase(Locale.ROOT)));
                default -> {
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void parseEnemyField(String key, String value, Map<String, Object> currentObjects) {
        EnemyActivity activity = (EnemyActivity) currentObjects.get("ENEMY");
        if (activity == null) {
            return;
        }
        try {
            switch (key) {
                case "behaviorType" -> activity.setBehaviorType(value);
                case "mobility" -> activity.setMobility(Mobility.valueOf(value.toUpperCase(Locale.ROOT)));
                case "escalationRisk" -> activity.setEscalationRisk(EscalationRisk.valueOf(value.toUpperCase(Locale.ROOT)));
                case "targetPriority" -> activity.getTargetPriority().add(value);
                case "attackPatterns" -> activity.getAttackPatterns().add(value);
                case "countermeasuresUsed" -> activity.getCountermeasuresUsed().add(value);
                default -> {
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void parseTimelineField(String key, String value, Map<String, Object> currentObjects) {
        OperationTimeline timeline = (OperationTimeline) currentObjects.get("TIMELINE");
        if (timeline == null) {
            return;
        }
        try {
            switch (key) {
                case "timestamps", "timestamp" -> timeline.setTimestamps(LocalDateTime.parse(value));
                case "type" -> timeline.setType(value);
                case "description" -> timeline.setDescription(value);
                default -> {
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private Sorcerer getOrCreateSorcerer(RawMissionData rawData, int index) {
        while (rawData.getSorcerers().size() <= index) {
            rawData.addSorcerer(new Sorcerer());
        }
        return rawData.getSorcerers().get(index);
    }

    private Technique getOrCreateTechnique(RawMissionData rawData, int index) {
        while (rawData.getTechniques().size() <= index) {
            rawData.addTechnique(new Technique());
        }
        return rawData.getTechniques().get(index);
    }

    private int parseIndex(String key) {
        int start = key.indexOf('[');
        int end = key.indexOf(']');
        if (start < 0 || end < 0 || end <= start + 1) {
            return 0;
        }
        try {
            return Integer.parseInt(key.substring(start + 1, end));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String fieldAfterIndex(String key) {
        int dot = key.indexOf('.');
        return dot >= 0 && dot + 1 < key.length() ? key.substring(dot + 1) : "";
    }

    private KeyValue splitLine(String line) {
        int equalsIndex = line.indexOf('=');
        int colonIndex = line.indexOf(':');
        int separatorIndex;

        if (equalsIndex < 0) {
            separatorIndex = colonIndex;
        } else if (colonIndex < 0) {
            separatorIndex = equalsIndex;
        } else {
            separatorIndex = Math.min(equalsIndex, colonIndex);
        }

        if (separatorIndex < 0) {
            return null;
        }

        String key = line.substring(0, separatorIndex).trim();
        String value = line.substring(separatorIndex + 1).trim();
        return new KeyValue(key, value);
    }

    private record KeyValue(String key, String value) {
    }
}
