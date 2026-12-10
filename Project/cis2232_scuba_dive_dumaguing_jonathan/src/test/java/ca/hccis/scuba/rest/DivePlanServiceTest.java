package ca.hccis.scuba.rest;

import ca.hccis.scuba.jpa.entity.DivePlan;
import ca.hccis.scuba.repositories.DivePlanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the DivePlanService REST service.  The repository is mocked
 * using Mockito so the tests do not need the database.
 *
 * @author Jonathan Dumaguing
 * @since 20261204
 */
@ExtendWith(MockitoExtension.class)
class DivePlanServiceTest {

    @Mock
    private DivePlanRepository repo;

    @InjectMocks
    private DivePlanService service;

    /**
     * Tests that get by id returns 200 with the dive plan when it exists and 204
     * (no content) when it does not exist.
     *
     * @author Jonathan Dumaguing
     * @since 20261210
     */
    @Test
    void getById_returnsDivePlanOrNoContent() {

        DivePlan existing = buildValidDivePlan();
        existing.setDiveId(1);
        when(repo.findById(1)).thenReturn(Optional.of(existing));
        when(repo.findById(999)).thenReturn(Optional.empty());

        ResponseEntity<DivePlan> found = service.getById(1);
        assertEquals(HttpStatus.OK, found.getStatusCode());
        assertNotNull(found.getBody());
        assertEquals("Test Diver", found.getBody().getDiverName());

        ResponseEntity<DivePlan> notFound = service.getById(999);
        assertEquals(HttpStatus.NO_CONTENT, notFound.getStatusCode());
        assertNull(notFound.getBody());
    }

    /**
     * Tests that a post which breaks a business rule (30 minutes at 30 m is more
     * than the 20 minute no-decompression limit) returns 400 Bad Request and is
     * not saved, and that a valid post is saved with the tank size calculated.
     *
     * @author Jonathan Dumaguing
     * @since 20261210
     */
    @Test
    void create_businessRuleBrokenReturnsBadRequest_validIsSavedWithTankSize() {

        //Invalid - breaks the no-decompression limit
        DivePlan invalid = buildValidDivePlan();
        invalid.setTargetDepthMeters(30.0);
        invalid.setPlannedTimeMinutes(30.0);

        ResponseEntity<?> badRequest = service.create(invalid, new BeanPropertyBindingResult(invalid, "divePlan"));
        assertEquals(HttpStatus.BAD_REQUEST, badRequest.getStatusCode());
        List<?> businessErrors = (List<?>) ((Map<?, ?>) badRequest.getBody()).get("businessValidationErrors");
        assertEquals(1, businessErrors.size());
        verify(repo, never()).save(any(DivePlan.class));

        //Valid - dive id 0 means new, the repository gives it an id
        DivePlan valid = buildValidDivePlan();
        valid.setDiveId(0);
        when(repo.save(any(DivePlan.class))).thenAnswer(invocation -> {
            DivePlan saved = invocation.getArgument(0);
            saved.setDiveId(10);
            return saved;
        });

        ResponseEntity<?> ok = service.create(valid, new BeanPropertyBindingResult(valid, "divePlan"));
        assertEquals(HttpStatus.OK, ok.getStatusCode());
        DivePlan saved = (DivePlan) ok.getBody();
        assertEquals(10, saved.getDiveId());
        assertEquals(11.76, saved.getRecommendedTankSizeLiters(), 0.001);
    }

    /**
     * Build a dive plan with values that pass all of the validation.  180 cm and
     * 80 kg give a BSA of exactly 2.0 so the tank size is 11.76 L for this dive.
     *
     * @return A valid dive plan
     */
    private DivePlan buildValidDivePlan() {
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
