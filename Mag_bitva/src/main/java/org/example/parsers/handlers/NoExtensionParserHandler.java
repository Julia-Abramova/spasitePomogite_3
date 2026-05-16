package org.example.parsers.handlers;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.example.model.*;
import org.example.model.Parts_of_the_mission.*;
import org.example.model.enums.*;
import org.example.parsers.*;

public class NoExtensionParserHandler extends BaseMissionParser {

    @Override
    public boolean canHandle(File file) {
        String name = file.getName().toLowerCase();
        return !name.contains(".");
    }

    @Override
    protected RawMissionData doParse(File file) throws MissionParseException {
        try {
            RawMissionData rawData = new RawMissionData();

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    String[] parts = line.split("\\|");
                    if (parts.length < 2) continue;

                    String type = parts[0].trim();
                    parseCurrentLine(type, parts, rawData);
                }
            }

            return rawData;

        } catch (IOException e) {
            throw new MissionParseException("Ошибка при разборе файла без формата: " + file.getName(), e);
        }
    }

    private void parseCurrentLine(String type, String[] parts, RawMissionData rawData) {
        try {
            switch (type) {
                case "MISSION_CREATED"   -> parseMissionCreated(parts, rawData);
                case "CURSE_DETECTED"    -> parseCurseDetected(parts, rawData);
                case "SORCERER_ASSIGNED" -> parseSorcererAssigned(parts, rawData);
                case "TECHNIQUE_USED"    -> parseTechniqueUsed(parts, rawData);
                case "MISSION_RESULT"    -> parseMissionResult(parts, rawData);

                case "TIMELINE_EVENT"    -> parseTimelineEvent(parts, rawData);
                case "ENEMY_ACTION"      -> parseEnemyAction(parts, rawData);
                case "CIVILIAN_IMPACT"   -> parseCivilianImpact(parts, rawData);

                case "OPERATION_TAG"      -> parseOperationTag(parts, rawData);
                case "SUPPORT_UNIT"       -> parseSupportUnit(parts, rawData);
                case "RECOMMENDATION"     -> parseRecommendation(parts, rawData);
                case "ARTIFACT_RECOVERED" -> parseArtifactRecovered(parts, rawData);
                case "EVACUATION_ZONE"    -> parseEvacuationZone(parts, rawData);
                case "STATUS_EFFECT"      -> parseStatusEffect(parts, rawData);
            }
        } catch (Exception e) {
            System.err.println("Ошибка парсинга строки: " + String.join("|", parts));
        }
    }

    private void parseMissionCreated(String[] parts, RawMissionData rawData) {
        if (parts.length > 1) rawData.setMissionId(parts[1]);
        if (parts.length > 2) {
            try { rawData.setDate(LocalDate.parse(parts[2])); }
            catch (Exception ignored) {}
        }
        if (parts.length > 3) rawData.setLocation(parts[3]);
    }

    private void parseCurseDetected(String[] parts, RawMissionData rawData) {
        Curse curse = new Curse();
        if (parts.length > 1) curse.setName(parts[1]);
        if (parts.length > 2) {
            try { curse.setThreatLevel(ThreatLevel.valueOf(parts[2])); }
            catch (Exception ignored) {}
        }
        rawData.setCurse(curse);
    }

    private void parseSorcererAssigned(String[] parts, RawMissionData rawData) {
        Sorcerer s = new Sorcerer();
        if (parts.length > 1) s.setName(parts[1]);
        if (parts.length > 2) {
            try { s.setRank(Rank.valueOf(parts[2])); }
            catch (Exception ignored) {}
        }
        rawData.addSorcerer(s);
    }

    private void parseTechniqueUsed(String[] parts, RawMissionData rawData) {
        Technique t = new Technique();
        if (parts.length > 1) t.setName(parts[1]);
        if (parts.length > 2) {
            try { t.setType(TechniqueType.valueOf(parts[2])); }
            catch (Exception ignored) {}
        }
        if (parts.length > 3) t.setOwner(parts[3]);
        if (parts.length > 4) {
            try { t.setDamage(Long.valueOf(parts[4])); }
            catch (NumberFormatException ignored) {}
        }
        rawData.addTechnique(t);
    }

    private void parseMissionResult(String[] parts, RawMissionData rawData) {
        if (parts.length > 1) {
            try {
                rawData.setOutcome(Outcome.valueOf(parts[1]));
            } catch (Exception ignored) {}
        }
        for (String part : parts) {
            if (part.contains("damageCost=")) {
                try {
                    String val = part.split("=")[1].trim();
                    rawData.setDamageCost(Long.parseLong(val));
                } catch (NumberFormatException ignored) {}
            }
        }
    }


    private void parseTimelineEvent(String[] parts, RawMissionData rawData) {
        if (parts.length < 4) return;
        try {
            OperationTimeline timeline = new OperationTimeline();
            timeline.setTimestamps(LocalDateTime.parse(parts[1]));
            timeline.setType(parts[2]);
            timeline.setDescription(parts[3]);
            rawData.addOperationTimeline(timeline);
        } catch (Exception ignored) {}
    }

    private void parseEnemyAction(String[] parts, RawMissionData rawData) {
        if (parts.length < 3) return;
        rawData.addOperationTag("ENEMY: " + parts[1] + " - " + parts[2]);
    }

    private void parseCivilianImpact(String[] parts, RawMissionData rawData) {
        CivilianImpact ci = new CivilianImpact();
        for (String p : parts) {
            if (p.contains("=")) {
                String[] kv = p.split("=", 2);
                String key = kv[0].trim().toLowerCase();
                String value = kv[1].trim();
                try {
                    switch (key) {
                        case "evacuated" -> ci.setEvacuated(Integer.valueOf(value));
                        case "injured"   -> ci.setInjured(Integer.valueOf(value));
                        case "missing"   -> ci.setMissing(Integer.valueOf(value));
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        rawData.setCivilianImpact(ci);
    }


    private void parseOperationTag(String[] parts, RawMissionData rawData) {
        if (parts.length > 1) rawData.addOperationTag(parts[1]);
    }

    private void parseSupportUnit(String[] parts, RawMissionData rawData) {
        if (parts.length > 1) rawData.addSupportUnit(parts[1]);
    }

    private void parseRecommendation(String[] parts, RawMissionData rawData) {
        if (parts.length > 1) rawData.addRecommendation(parts[1]);
    }

    private void parseArtifactRecovered(String[] parts, RawMissionData rawData) {
        if (parts.length > 1) rawData.addArtifactRecovered(parts[1]);
    }

    private void parseEvacuationZone(String[] parts, RawMissionData rawData) {
        if (parts.length > 1) rawData.addEvacuationZone(parts[1]);
    }

    private void parseStatusEffect(String[] parts, RawMissionData rawData) {
        if (parts.length > 1) rawData.addStatusEffect(parts[1]);
    }
}
