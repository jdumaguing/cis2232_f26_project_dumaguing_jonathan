package ca.hccis.scuba.rest;

import ca.hccis.scuba.jpa.entity.DivePlan;
import ca.hccis.scuba.repositories.DivePlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the DivePlanService REST service.  An in memory repository is
 * used so the tests do not need the database.
 *
 * @author Jonathan Dumaguing
 * @since 20261204
 */
public class DivePlanServiceTest {

    private InMemoryDivePlanRepository repo;
    private DivePlanService service;

    @BeforeEach
    public void setUp() {
        repo = new InMemoryDivePlanRepository();
        service = new DivePlanService(repo);

        DivePlan existing = buildValidDivePlan();
        existing.setDiveId(1);
        repo.save(existing);
    }

    /**
     * Get by id returns 200 with the dive plan when it exists and 204 (no content)
     * when it does not exist.
     *
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @Test
    public void testGetByIdFoundAndNotFound() {
        ResponseEntity<DivePlan> found = service.getById(1);
        assertEquals(HttpStatus.OK, found.getStatusCode());
        assertNotNull(found.getBody());
        assertEquals("Test Diver", found.getBody().getDiverName());

        ResponseEntity<DivePlan> notFound = service.getById(999);
        assertEquals(HttpStatus.NO_CONTENT, notFound.getStatusCode());
        assertNull(notFound.getBody());
    }

    /**
     * Post returns 400 Bad Request with the field errors when the validation fails
     * and nothing is saved.  A valid post returns 200, gets a new id and has the
     * tank size calculated.
     *
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @Test
    public void testCreateInvalidReturnsBadRequestAndValidIsSaved() {

        //Invalid - simulate what Spring validation finds for a height of 5.
        DivePlan invalid = buildValidDivePlan();
        invalid.setHeightCm(5.0);
        BeanPropertyBindingResult invalidResult = new BeanPropertyBindingResult(invalid, "divePlan");
        invalidResult.rejectValue("heightCm", "DecimalMin", "Height must be between 100 and 250 cm");

        ResponseEntity<?> badRequest = service.create(invalid, invalidResult);
        assertEquals(HttpStatus.BAD_REQUEST, badRequest.getStatusCode());
        Map<?, ?> errors = (Map<?, ?>) badRequest.getBody();
        assertEquals("Height must be between 100 and 250 cm", errors.get("heightCm"));
        assertEquals(1, repo.count(), "Nothing should be saved when the dive plan is invalid");

        //Valid - dive id 0 means new, so a new id is generated and the tank size is calculated.
        DivePlan valid = buildValidDivePlan();
        valid.setDiveId(0);
        ResponseEntity<?> ok = service.create(valid, new BeanPropertyBindingResult(valid, "divePlan"));
        assertEquals(HttpStatus.OK, ok.getStatusCode());
        DivePlan saved = (DivePlan) ok.getBody();
        assertTrue(saved.getDiveId() > 1, "A new dive id should be generated");
        assertEquals(11.76, saved.getRecommendedTankSizeLiters(), 0.001);
        assertEquals(2, repo.count());
    }

    /**
     * Build a dive plan with values that pass validation.  180cm and 80kg give a
     * BSA of exactly 2.0 so the tank size is 11.76 L for this dive.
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

    /**
     * Simple repository which keeps the dive plans in a map.  New dive plans get
     * the next id, the same way AUTO_INCREMENT works in the database.
     */
    private static class InMemoryDivePlanRepository implements DivePlanRepository {

        private final Map<Integer, DivePlan> rows = new LinkedHashMap<>();
        private int nextId = 1;

        @Override
        public <S extends DivePlan> S save(S entity) {
            if (entity.getDiveId() == null) {
                entity.setDiveId(nextId);
            }
            nextId = Math.max(nextId, entity.getDiveId() + 1);
            rows.put(entity.getDiveId(), entity);
            return entity;
        }

        @Override
        public <S extends DivePlan> Iterable<S> saveAll(Iterable<S> entities) {
            List<S> saved = new ArrayList<>();
            for (S entity : entities) {
                saved.add(save(entity));
            }
            return saved;
        }

        @Override
        public Optional<DivePlan> findById(Integer id) {
            return Optional.ofNullable(rows.get(id));
        }

        @Override
        public boolean existsById(Integer id) {
            return rows.containsKey(id);
        }

        @Override
        public Iterable<DivePlan> findAll() {
            return new ArrayList<>(rows.values());
        }

        @Override
        public Iterable<DivePlan> findAllById(Iterable<Integer> ids) {
            List<DivePlan> found = new ArrayList<>();
            for (Integer id : ids) {
                findById(id).ifPresent(found::add);
            }
            return found;
        }

        @Override
        public long count() {
            return rows.size();
        }

        @Override
        public void deleteById(Integer id) {
            rows.remove(id);
        }

        @Override
        public void delete(DivePlan entity) {
            rows.remove(entity.getDiveId());
        }

        @Override
        public void deleteAllById(Iterable<? extends Integer> ids) {
            for (Integer id : ids) {
                rows.remove(id);
            }
        }

        @Override
        public void deleteAll(Iterable<? extends DivePlan> entities) {
            for (DivePlan entity : entities) {
                delete(entity);
            }
        }

        @Override
        public void deleteAll() {
            rows.clear();
        }
    }
}
