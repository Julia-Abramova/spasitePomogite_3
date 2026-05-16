package org.example.parsers.handlers;

import java.io.File;
import org.example.model.*;
import org.example.model.Parts_of_the_mission.*;
import org.yaml.snakeyaml.Yaml;

import java.io.FileInputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.example.model.enums.*;
import org.example.parsers.*;

public class YamlParserHandler extends BaseMissionParser {

    @Override
    public boolean canHandle(File file) {
        String name = file.getName().toLowerCase();
        return name.endsWith(".yaml") || name.endsWith(".yml");
    }

    @Override
    protected RawMissionData doParse(File file) throws MissionParseException {
        try {
            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(new FileInputStream(file));

            RawMissionData rawData = new RawMissionData();

            parseBasicFields(data, rawData);
            parseCurse(data, rawData);
            parseSorcerers(data, rawData);
            parseTechniques(data, rawData);
            parseEconomicAssessment(data, rawData);
            // заглушки
            parseCivilianImpact(data, rawData);
            parseEnemyActivity(data, rawData);
            parseEnvironmentConditions(data, rawData);
            parseOperationTimeline(data, rawData);
            parseListFields(data, rawData);

            return rawData;
        } catch (Exception e) {
            throw new MissionParseException("Ошибка при разборе YAML-файла: " + file.getName(), e);
        }
    }

    private LocalDate safeLocalDate(Object dateObj) {
        if (dateObj instanceof LocalDate ld) return ld;
        if (dateObj instanceof Date d) {
            return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        if (dateObj instanceof String s) {
            return LocalDate.parse(s);
        }
        return null;
    }
    
    // основные поля
    private void parseBasicFields(Map<String, Object> data, RawMissionData rawData) {
        if (data.containsKey("missionId")) {
            rawData.setMissionId((String) data.get("missionId"));
        }
        if (data.containsKey("date")) {
            LocalDate date = safeLocalDate(data.get("date"));
            if (date != null) rawData.setDate(date);
        }
        if (data.containsKey("location")) {
            rawData.setLocation((String) data.get("location"));
        }
        if (data.containsKey("outcome")) {
            rawData.setOutcome(Outcome.valueOf((String) data.get("outcome")));
        }
        if (data.containsKey("damageCost")) {
            rawData.setDamageCost(((Number) data.get("damageCost")).longValue());
        }
        if (data.containsKey("note") || data.containsKey("comment")) {
            String note = (String) data.getOrDefault("note", data.get("comment"));
            rawData.setNote(note);
        }
    }

    // curse
    private void parseCurse(Map<String, Object> data, RawMissionData rawData) {
        if (data.containsKey("curse")) {
            Map<String, Object> c = (Map<String, Object>) data.get("curse");
            Curse curse = new Curse();
            if (c.containsKey("name")) curse.setName((String) c.get("name"));
            if (c.containsKey("threatLevel")) {
                curse.setThreatLevel(ThreatLevel.valueOf((String) c.get("threatLevel")));
            }
            rawData.setCurse(curse);
        }
    }

    // sorcerers
    private void parseSorcerers(Map<String, Object> data, RawMissionData rawData) {
        if (data.containsKey("sorcerers")) {
            List<Map<String, Object>> list = (List<Map<String, Object>>) data.get("sorcerers");
            for (Map<String, Object> s : list) {
                Sorcerer sorcerer = new Sorcerer();
                if (s.containsKey("name")) sorcerer.setName((String) s.get("name"));
                if (s.containsKey("rank")) {
                    sorcerer.setRank(Rank.valueOf((String) s.get("rank")));
                }
                rawData.addSorcerer(sorcerer);
            }
        }
    }

    // techniques
    private void parseTechniques(Map<String, Object> data, RawMissionData rawData) {
        if (data.containsKey("techniques")) {
            List<Map<String, Object>> list = (List<Map<String, Object>>) data.get("techniques");
            for (Map<String, Object> t : list) {
                Technique tech = new Technique();
                if (t.containsKey("name")) tech.setName((String) t.get("name"));
                if (t.containsKey("type")) tech.setType(TechniqueType.valueOf((String) t.get("type")));
                if (t.containsKey("owner")) tech.setOwner((String) t.get("owner"));
                if (t.containsKey("damage")) {
                    tech.setDamage(((Number) t.get("damage")).longValue());
                }
                rawData.addTechnique(tech);
            }
        }
    }

    // economicAssessment
    private void parseEconomicAssessment(Map<String, Object> data, RawMissionData rawData) {
        if (data.containsKey("economicAssessment")) {
            Map<String, Object> eaMap = (Map<String, Object>) data.get("economicAssessment");
            EconomicAssessment ea = new EconomicAssessment();

            if (eaMap.containsKey("totalDamageCost"))
                ea.setTotalDamageCost(((Number) eaMap.get("totalDamageCost")).longValue());
            if (eaMap.containsKey("infrastructureDamage"))
                ea.setInfrastructureDamage(((Number) eaMap.get("infrastructureDamage")).longValue());
            if (eaMap.containsKey("transportDamage"))
                ea.setTransportDamage(((Number) eaMap.get("transportDamage")).longValue());
            if (eaMap.containsKey("commercialDamage"))
                ea.setCommercialDamage(((Number) eaMap.get("commercialDamage")).longValue());
            if (eaMap.containsKey("recoveryEstimateDays"))
                ea.setRecoveryEstimateDays((Integer) eaMap.get("recoveryEstimateDays"));
            if (eaMap.containsKey("insuranceCovered"))
                ea.setInsuranceCovered((Boolean) eaMap.get("insuranceCovered"));

            rawData.setEconomicAssessment(ea);
        }
    }

    // заглушки
    private void parseCivilianImpact(Map<String, Object> data, RawMissionData rawData) {}
    private void parseEnemyActivity(Map<String, Object> data, RawMissionData rawData) {}
    private void parseEnvironmentConditions(Map<String, Object> data, RawMissionData rawData) {}
    private void parseOperationTimeline(Map<String, Object> data, RawMissionData rawData) {}
    
    private void parseListFields(Map<String, Object> data, RawMissionData rawData) {
        parseStringList(data, "operationTags", rawData::addOperationTag);
        parseStringList(data, "supportUnits", rawData::addSupportUnit);
        parseStringList(data, "recommendations", rawData::addRecommendation);
        parseStringList(data, "artifactsRecovered", rawData::addArtifactRecovered);
        parseStringList(data, "evacuationZones", rawData::addEvacuationZone);
        parseStringList(data, "statusEffects", rawData::addStatusEffect);
    }
    
    private void parseStringList(Map<String, Object> data, String key, java.util.function.Consumer<String> adder) {
        if (data.containsKey(key)) {
            Object value = data.get(key);
            if (value instanceof List) {
                for (Object item : (List<?>) value) {
                    if (item != null) adder.accept(item.toString());
                }
            } else if (value != null) {
                adder.accept(value.toString());
            }
        }
    }
}
