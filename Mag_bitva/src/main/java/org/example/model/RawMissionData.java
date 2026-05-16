package org.example.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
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
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JacksonXmlRootElement(localName = "mission")
public class RawMissionData {

    private String missionId;
    private LocalDate date;
    private String location;
    private Outcome outcome;
    private Long damageCost;

    @JsonAlias("comment")
    private String note;

    @JacksonXmlElementWrapper(localName = "sorcerers")
    @JacksonXmlProperty(localName = "sorcerer")
    private List<Sorcerer> sorcerers = new ArrayList<>();

    @JacksonXmlElementWrapper(localName = "techniques")
    @JacksonXmlProperty(localName = "technique")
    private List<Technique> techniques = new ArrayList<>();

    private Curse curse;

    private EconomicAssessment economicAssessment;
    private CivilianImpact civilianImpact;
    private EnemyActivity enemyActivity;
    private EnvironmentConditions environmentConditions;

    @JacksonXmlElementWrapper(localName = "operationTimeline")
    @JacksonXmlProperty(localName = "timeline")
    private List<OperationTimeline> operationTimeline = new ArrayList<>();

    @JacksonXmlElementWrapper(localName = "operationTags")
    @JacksonXmlProperty(localName = "tag")
    private List<String> operationTags = new ArrayList<>();

    @JacksonXmlElementWrapper(localName = "supportUnits")
    @JacksonXmlProperty(localName = "unit")
    private List<String> supportUnits = new ArrayList<>();

    @JacksonXmlElementWrapper(localName = "recommendations")
    @JacksonXmlProperty(localName = "recommendation")
    private List<String> recommendations = new ArrayList<>();

    @JacksonXmlElementWrapper(localName = "artifactsRecovered")
    @JacksonXmlProperty(localName = "artifact")
    private List<String> artifactsRecovered = new ArrayList<>();

    @JacksonXmlElementWrapper(localName = "evacuationZones")
    @JacksonXmlProperty(localName = "zone")
    private List<String> evacuationZones = new ArrayList<>();

    @JacksonXmlElementWrapper(localName = "statusEffects")
    @JacksonXmlProperty(localName = "effect")
    private List<String> statusEffects = new ArrayList<>();

    public String getMissionId() { return missionId; }
    public LocalDate getDate() { return date; }
    public String getLocation() { return location; }
    public Outcome getOutcome() { return outcome; }
    public Long getDamageCost() { return damageCost; }
    public String getNote() { return note; }
    public Curse getCurse() { return curse; }
    public EconomicAssessment getEconomicAssessment() { return economicAssessment; }
    public CivilianImpact getCivilianImpact() { return civilianImpact; }
    public EnemyActivity getEnemyActivity() { return enemyActivity; }
    public EnvironmentConditions getEnvironmentConditions() { return environmentConditions; }
    public List<OperationTimeline> getOperationTimeline() { return operationTimeline; }
    public List<Sorcerer> getSorcerers() { return sorcerers; }
    public List<Technique> getTechniques() { return techniques; }
    public List<String> getOperationTags() { return operationTags; }
    public List<String> getSupportUnits() { return supportUnits; }
    public List<String> getRecommendations() { return recommendations; }
    public List<String> getArtifactsRecovered() { return artifactsRecovered; }
    public List<String> getEvacuationZones() { return evacuationZones; }
    public List<String> getStatusEffects() { return statusEffects; }

    public void setMissionId(String missionId) { this.missionId = missionId; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setLocation(String location) { this.location = location; }
    public void setOutcome(Outcome outcome) { this.outcome = outcome; }
    public void setDamageCost(Long damageCost) { this.damageCost = damageCost; }
    public void setNote(String note) { this.note = note; }
    public void setComment(String comment) { this.note = comment; }
    public void setCurse(Curse curse) { this.curse = curse; }
    public void setEconomicAssessment(EconomicAssessment economicAssessment) { this.economicAssessment = economicAssessment; }
    public void setCivilianImpact(CivilianImpact civilianImpact) { this.civilianImpact = civilianImpact; }
    public void setEnemyActivity(EnemyActivity enemyActivity) { this.enemyActivity = enemyActivity; }
    public void setEnvironmentConditions(EnvironmentConditions environmentConditions) { this.environmentConditions = environmentConditions; }
    public void setOperationTimeline(List<OperationTimeline> operationTimeline) { this.operationTimeline = safeList(operationTimeline); }
    public void setSorcerers(List<Sorcerer> sorcerers) { this.sorcerers = safeList(sorcerers); }
    public void setTechniques(List<Technique> techniques) { this.techniques = safeList(techniques); }
    public void setOperationTags(List<String> operationTags) { this.operationTags = safeList(operationTags); }
    public void setSupportUnits(List<String> supportUnits) { this.supportUnits = safeList(supportUnits); }
    public void setRecommendations(List<String> recommendations) { this.recommendations = safeList(recommendations); }
    public void setArtifactsRecovered(List<String> artifactsRecovered) { this.artifactsRecovered = safeList(artifactsRecovered); }
    public void setEvacuationZones(List<String> evacuationZones) { this.evacuationZones = safeList(evacuationZones); }
    public void setStatusEffects(List<String> statusEffects) { this.statusEffects = safeList(statusEffects); }

    public void addSorcerer(Sorcerer sorcerer) { if (sorcerer != null) sorcerers.add(sorcerer); }
    public void addTechnique(Technique technique) { if (technique != null) techniques.add(technique); }
    public void addOperationTimeline(OperationTimeline timeline) { if (timeline != null) operationTimeline.add(timeline); }
    public void addOperationTag(String tag) { if (tag != null) operationTags.add(tag); }
    public void addSupportUnit(String unit) { if (unit != null) supportUnits.add(unit); }
    public void addRecommendation(String recommendation) { if (recommendation != null) recommendations.add(recommendation); }
    public void addArtifactRecovered(String artifact) { if (artifact != null) artifactsRecovered.add(artifact); }
    public void addEvacuationZone(String zone) { if (zone != null) evacuationZones.add(zone); }
    public void addStatusEffect(String effect) { if (effect != null) statusEffects.add(effect); }

    private static <T> List<T> safeList(List<T> list) {
        return list != null ? list : new ArrayList<>();
    }
}
