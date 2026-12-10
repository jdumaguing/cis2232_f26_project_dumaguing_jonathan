package ca.hccis.scuba.bo;

import ca.hccis.scuba.jpa.entity.DivePlan;

import java.util.ArrayList;

/**
 * Business validation for a dive plan.  These are business rules which can not be
 * checked by Spring validation because they use more than one field.
 *
 * Rule 1 - Planned bottom time must be within the no-decompression limit (NDL) for
 * the target depth.  The limits are from the PADI Recreational Dive Planner (first
 * dive, air).  The depth is rounded up to the next depth in the table.
 *
 * Rule 2 - Divers in the AGE_10S age group can not dive deeper than 12 m.  This is
 * the PADI Junior Open Water Diver limit for divers aged 10 and 11, the youngest
 * divers in the group.
 *
 * @author Jonathan Dumaguing
 * @since 20261210
 */
public class DivePlanValidationBO {

    //PADI Recreational Dive Planner no-decompression limits (depth in m, time in minutes)
    public static final int[] NDL_DEPTHS_METERS = {10, 12, 14, 16, 18, 20, 22, 25, 30, 35, 40};
    public static final int[] NDL_MINUTES = {219, 147, 98, 72, 56, 45, 37, 29, 20, 14, 9};

    public static final String AGE_GROUP_JUNIOR = "AGE_10S";
    public static final double JUNIOR_MAX_DEPTH_METERS = 12.0;

    /**
     * Check the business rules for a dive plan.
     *
     * @param divePlan The dive plan to check
     * @return List of error messages, empty when the dive plan passes all the rules
     * @author Jonathan Dumaguing
     * @since 20261210
     */
    public static ArrayList<String> validate(DivePlan divePlan) {

        ArrayList<String> errors = new ArrayList<>();

        //Missing values are reported by Spring validation, so only check complete values here.
        if (divePlan == null || divePlan.getTargetDepthMeters() == null) {
            return errors;
        }

        double depth = divePlan.getTargetDepthMeters();

        //Rule 1 - planned time within the no-decompression limit for the depth
        Integer limit = getNoDecompressionLimit(depth);
        if (limit != null && divePlan.getPlannedTimeMinutes() != null
                && divePlan.getPlannedTimeMinutes() > limit) {
            errors.add("At " + depth + " m the planned bottom time can not be more than " + limit
                    + " minutes (no-decompression limit). Planned: " + divePlan.getPlannedTimeMinutes() + " minutes.");
        }

        //Rule 2 - junior divers have a shallower maximum depth
        if (AGE_GROUP_JUNIOR.equals(divePlan.getAgeGroup()) && depth > JUNIOR_MAX_DEPTH_METERS) {
            errors.add("Divers in age group " + AGE_GROUP_JUNIOR + " can not dive deeper than "
                    + JUNIOR_MAX_DEPTH_METERS + " m. Target depth: " + depth + " m.");
        }

        return errors;
    }

    /**
     * Get the no-decompression limit for a depth.  The depth is rounded up to the
     * next depth in the table (safer).  Depths shallower than 10 m use the 10 m limit.
     *
     * @param depthMeters The target depth
     * @return The limit in minutes, or null when the depth is deeper than the table
     * @author Jonathan Dumaguing
     * @since 20261210
     */
    public static Integer getNoDecompressionLimit(double depthMeters) {
        for (int i = 0; i < NDL_DEPTHS_METERS.length; i++) {
            if (depthMeters <= NDL_DEPTHS_METERS[i]) {
                return NDL_MINUTES[i];
            }
        }
        return null;
    }
}
