package org.example.model.Parts_of_the_mission;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.example.model.enums.TechniqueType;

@Embeddable
public class Technique {
    private String name;

    @Enumerated(EnumType.STRING)
    private TechniqueType type;
    private String owner;
    private Long damage;

    public Technique() {
        this.damage = null;
    }

    public Technique(String name, TechniqueType type, String owner, Long damage) {
        this.name = name;
        this.type = type;
        this.owner = owner;
        this.damage = damage;
    }
    
    public String getName() { 
        return name; 
    }
    
    public void setName(String name) { 
        this.name = name; 
    }
    
    public TechniqueType getType() {
        return type; 
    }
    
    public void setType(TechniqueType type) {
        this.type = type; 
    }
    
    public String getOwner() {
        return owner; 
    }
    
    public void setOwner(String owner) {
        this.owner = owner; 
    }
    
    public Long getDamage() {
        return damage; 
    }
    
    public void setDamage(Long damage) {
        this.damage = damage; 
    }
}
