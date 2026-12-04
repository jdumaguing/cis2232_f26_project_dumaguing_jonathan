package ca.hccis.scuba.bo;

import ca.hccis.scuba.jpa.entity.DivePlan;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the DivePlanBO which is used by the REST, GraphQL and web
 * add/edit to calculate the tank size.
 *
 * @author Jonathan Dumaguing
 * @since 20261204
 */
public class DivePlanBOTest {

    /**
     * A new dive plan (no dive id yet) gets the tank size calculated and rounded
     * to 2 decimal places.  A deeper dive needs a bigger tank.
     *
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @Test
    public void testCalculateTankSizeForNewDivePlan() {
        DivePlan divePlan = buildDivePlan();

        assertEquals(11.76, DivePlanBO.calculateTankSize(divePlan), 0.001);

        divePlan.setTargetDepthMeters(30.0);
        assertEquals(15.68, DivePlanBO.calculateTankSize(divePlan), 0.001);
    }

    /**
     * A dive plan missing a value can not be calculated.  The single calculation
     * throws an exception, and the list calculation used by the report sets the
     * tank size to 0 instead of stopping.
     *
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @Test
    public void testMissingValueIsHandled() {
        DivePlan missingHeight = buildDivePlan();
        missingHeight.setHeightCm(null);

        assertThrows(IllegalArgumentException.class, () -> DivePlanBO.calculateTankSize(missingHeight));

        List<DivePlan> divePlans = new ArrayList<>();
        divePlans.add(missingHeight);
        divePlans.add(buildDivePlan());
        DivePlanBO.calculateTankSizes(divePlans);

        assertEquals(0.0, divePlans.get(0).getRecommendedTankSizeLiters(), 0.001);
        assertEquals(11.76, divePlans.get(1).getRecommendedTankSizeLiters(), 0.001);
    }

    private DivePlan buildDivePlan() {
        DivePlan divePlan = new DivePlan();
        divePlan.setDiverName("Test Diver");
        divePlan.setHeightCm(180.0);
        divePlan.setWeightKg(80.0);
        divePlan.setGender("MALE");
        divePlan.setAgeGroup("AGE_20S");
        divePlan.setTargetDepthMeters(20.0);
        divePlan.setPlannedTimeMinutes(30.0);
        divePlan.setDiveScenario("DRIFT");
        return divePlan;
    }
}
