package info.hccis.model.jpa;

/**
 * Dive plan used by the client.  Same fields as the DivePlan entity in the web
 * application but without the JPA and validation annotations.
 *
 * @author Jonathan Dumaguing
 * @since 20261204
 */
public class DivePlan {

    private Integer diveId;
    private String createdDateTime;
    private String diverName;
    private Double heightCm;
    private Double weightKg;
    private String gender;
    private String ageGroup;
    private Double targetDepthMeters;
    private Double plannedTimeMinutes;
    private String diveScenario;
    private Double recommendedTankSizeLiters;

    public Integer getDiveId() {
        return diveId;
    }

    public void setDiveId(Integer diveId) {
        this.diveId = diveId;
    }

    public String getCreatedDateTime() {
        return createdDateTime;
    }

    public void setCreatedDateTime(String createdDateTime) {
        this.createdDateTime = createdDateTime;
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

    public Double getRecommendedTankSizeLiters() {
        return recommendedTankSizeLiters;
    }

    public void setRecommendedTankSizeLiters(Double recommendedTankSizeLiters) {
        this.recommendedTankSizeLiters = recommendedTankSizeLiters;
    }

    /**
     * Show the dive plan in the console.
     */
    public void display() {
        System.out.println(toString());
    }

    @Override
    public String toString() {
        return "----------------------------------\n" +
                "Dive Plan " + diveId + "  (created " + createdDateTime + ")\n" +
                "  Diver:      " + diverName + "\n" +
                "  Height:     " + heightCm + " cm\n" +
                "  Weight:     " + weightKg + " kg\n" +
                "  Gender:     " + gender + "\n" +
                "  Age Group:  " + ageGroup + "\n" +
                "  Depth:      " + targetDepthMeters + " m\n" +
                "  Time:       " + plannedTimeMinutes + " min\n" +
                "  Scenario:   " + diveScenario + "\n" +
                "  Tank Size:  " + recommendedTankSizeLiters + " L\n" +
                "----------------------------------";
    }
}
