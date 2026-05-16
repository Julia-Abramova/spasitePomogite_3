package org.example.model.Parts_of_the_mission;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.example.model.enums.Rank;

@Embeddable
public class Sorcerer {
    private String name;

    @Enumerated(EnumType.STRING)
    private Rank rank;

    public Sorcerer() {}
    
    public Sorcerer(String name, Rank rank) {
        this.name = name;
        this.rank = rank;
    }
    
    public String getName() { 
        return name; 
    }
    
    public void setName(String name) { 
        this.name = name; 
    }
    
    public Rank getRank() {
        return rank; 
    }
    
    public void setRank(Rank rank) {
        this.rank = rank; 
    }
}
