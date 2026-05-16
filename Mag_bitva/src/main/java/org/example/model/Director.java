package org.example.model;


public class Director {
    private MissionBuilder missionBuilder;

    public Director(MissionBuilder missionBuilder) {
        setMissionBuilder(missionBuilder);
    }

    public void setMissionBuilder(MissionBuilder missionBuilder) {
        if (missionBuilder == null) {
            throw new IllegalArgumentException("MissionBuilder must not be null");
        }
        this.missionBuilder = missionBuilder;
    }

    public Mission constructMission(RawMissionData data) {
        if (data == null) {
            throw new IllegalArgumentException("RawMissionData must not be null");
        }

        missionBuilder.createNewMission();

        missionBuilder.buildMissionId(data.getMissionId());
        missionBuilder.buildDate(data.getDate());
        missionBuilder.buildLocation(data.getLocation());
        missionBuilder.buildOutcome(data.getOutcome());
        if (data.getDamageCost() != null) {
            missionBuilder.buildDamageCost(data.getDamageCost());
        }
        missionBuilder.buildNote(data.getNote());

        missionBuilder.buildCurse(data.getCurse());
        missionBuilder.buildEconomicAssessment(data.getEconomicAssessment());
        missionBuilder.buildCivilianImpact(data.getCivilianImpact());
        missionBuilder.buildEnemyActivity(data.getEnemyActivity());
        missionBuilder.buildEnvironmentConditions(data.getEnvironmentConditions());

        data.getSorcerers().forEach(missionBuilder::addSorcerer);
        data.getTechniques().forEach(missionBuilder::addTechnique);
        data.getOperationTimeline().forEach(missionBuilder::addOperationTimeline);
        data.getOperationTags().forEach(missionBuilder::addOperationTag);
        data.getSupportUnits().forEach(missionBuilder::addSupportUnit);
        data.getRecommendations().forEach(missionBuilder::addRecommendation);
        data.getArtifactsRecovered().forEach(missionBuilder::addArtifactRecovered);
        data.getEvacuationZones().forEach(missionBuilder::addEvacuationZone);
        data.getStatusEffects().forEach(missionBuilder::addStatusEffect);

        return missionBuilder.getMission();
    }
}
