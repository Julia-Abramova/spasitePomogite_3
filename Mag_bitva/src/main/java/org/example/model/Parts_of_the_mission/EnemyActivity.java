package org.example.model.Parts_of_the_mission;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.example.model.enums.EscalationRisk;
import org.example.model.enums.Mobility;
import org.example.persistence.StringListConverter;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Embeddable
public class EnemyActivity {

    private String behaviorType;
    
    @JacksonXmlElementWrapper(localName = "targetPriority")
    @JacksonXmlProperty(localName = "priority")
    @Convert(converter = StringListConverter.class)
    @Column(length = 2000)
    private List<String> targetPriority = new ArrayList<>();

    @JacksonXmlElementWrapper(localName = "attackPatterns")
    @JacksonXmlProperty(localName = "pattern")
    @Convert(converter = StringListConverter.class)
    @Column(length = 2000)
    private List<String> attackPatterns = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private Mobility mobility;

    @Enumerated(EnumType.STRING)
    private EscalationRisk escalationRisk;

    @JacksonXmlElementWrapper(localName = "countermeasuresUsed")
    @JacksonXmlProperty(localName = "measure")
    @Convert(converter = StringListConverter.class)
    @Column(length = 2000)
    private List<String> countermeasuresUsed = new ArrayList<>();

    public EnemyActivity() {
        this.behaviorType = "";
        this.targetPriority = new ArrayList<>();
        this.attackPatterns = new ArrayList<>();
        this.countermeasuresUsed = new ArrayList<>();
        this.mobility = Mobility.UNKNOWN;
        this.escalationRisk = EscalationRisk.UNKNOWN;
    }

    // Геттеры и сеттеры
    public String getBehaviorType() { return behaviorType; }
    public void setBehaviorType(String behaviorType) { this.behaviorType = behaviorType; }

    public List<String> getTargetPriority() { return targetPriority; }
    public void setTargetPriority(List<String> targetPriority) { this.targetPriority = targetPriority; }

    public List<String> getAttackPatterns() { return attackPatterns; }
    public void setAttackPatterns(List<String> attackPatterns) { this.attackPatterns = attackPatterns; }

    public Mobility getMobility() { return mobility; }
    public void setMobility(Mobility mobility) { this.mobility = mobility; }

    public EscalationRisk getEscalationRisk() { return escalationRisk; }
    public void setEscalationRisk(EscalationRisk escalationRisk) { this.escalationRisk = escalationRisk; }

    public List<String> getCountermeasuresUsed() { return countermeasuresUsed; }
    public void setCountermeasuresUsed(List<String> countermeasuresUsed) { this.countermeasuresUsed = countermeasuresUsed; }
}
