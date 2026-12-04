package ca.hccis.scuba.graphql;

import ca.hccis.scuba.jpa.entity.DivePlan;

/**
 * Input object used by the createDivePlan GraphQL mutation.  The dive id, created
 * date and time and the tank size are not part of the input, they are set by the
 * application.
 *
 * @author Jonathan Dumaguing
 * @since 20261204
 */
public class DivePlanInput {

    private String diverName;
    private Double heightCm;
    private Double weightKg;
    private String gender;
    private String ageGroup;
    private Double targetDepthMeters;
    private Double plannedTimeMinutes;
    private String diveScenario;

    /**
     * Create a DivePlan entity from the input.  The DivePlan constructor sets the
     * created date and time.  The tank size is calculated in the BO before saving.
     *
     * @return A new DivePlan with the values from the input
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    public DivePlan toEntity() {
        DivePlan e = new DivePlan();
        e.setDiverName(diverName);
        e.setHeightCm(heightCm);
        e.setWeightKg(weightKg);
        e.setGender(gender);
        e.setAgeGroup(ageGroup);
        e.setTargetDepthMeters(targetDepthMeters);
        e.setPlannedTimeMinutes(plannedTimeMinutes);
        e.setDiveScenario(diveScenario);
        // recommendedTankSizeLiters will be computed in the BO before save
        return e;
    }

    public String getDiverName() {
        return diverName;
    }

    public void setDiverName(String diverName) {
        this.diverName = diverName;
    }

    public Double getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(Double heightCm) {
        this.heightCm = heightCm;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(Double weightKg) {
        this.weightKg = weightKg;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAgeGroup() {
        return ageGroup;
    }

    public void setAgeGroup(String ageGroup) {
        this.ageGroup = ageGroup;
    }

    public Double getTargetDepthMeters() {
        return targetDepthMeters;
    }

    public void setTargetDepthMeters(Double targetDepthMeters) {
        this.targetDepthMeters = targetDepthMeters;
    }

    public Double getPlannedTimeMinutes() {
        return plannedTimeMinutes;
    }

    public void setPlannedTimeMinutes(Double plannedTimeMinutes) {
        this.plannedTimeMinutes = plannedTimeMinutes;
    }

    public String getDiveScenario() {
        return diveScenario;
    }

    public void setDiveScenario(String diveScenario) {
        this.diveScenario = diveScenario;
    }
}
