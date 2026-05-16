package org.example.report;

import org.example.model.Mission;

public class MissionReportNavigator {
    private MissionReportStrategy strategy;

    public MissionReportNavigator(MissionReportStrategy strategy) {
        setStrategy(strategy);
    }

    public void setStrategy(MissionReportStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("MissionReportStrategy must not be null");
        }
        this.strategy = strategy;
    }

    public String createReport(Mission mission) {
        return strategy.createReport(mission);
    }
}
