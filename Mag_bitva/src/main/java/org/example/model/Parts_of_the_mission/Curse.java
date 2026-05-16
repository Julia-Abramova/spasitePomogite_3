package org.example.model.Parts_of_the_mission;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.example.model.enums.ThreatLevel;

@Embeddable
public class Curse {
    public String name;

    @Enumerated(EnumType.STRING)
    public ThreatLevel threatLevel;

    public Curse() {}
    
    public Curse(String name, ThreatLevel threatLevel) {
        this.name = name;
        this.threatLevel = threatLevel;
    }

    public String getName() {
        return name; 
    }
    public void setName(String name) {
        this.name = name;
    }
    public ThreatLevel getThreatLevel() { 
        return threatLevel; 
    }
    public void setThreatLevel(ThreatLevel threatLevel) {
        this.threatLevel = threatLevel; 
    }
}
