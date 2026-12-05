package ca.hccis.scuba.rest;

import ca.hccis.scuba.bo.DivePlanBO;
import ca.hccis.scuba.jpa.entity.DivePlan;
import ca.hccis.scuba.repositories.DivePlanRepository;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Info;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class for accessing the dive plans using REST.
 *
 * @author Jonathan Dumaguing
 * @since 20261204
 */
@RestController
@OpenAPIDefinition(info =
@Info(title = "Dive Plan Service", version = "1", description = "Services to work with scuba dive plan data"))
@RequestMapping("/api/DivePlanService/v1/divePlans")
public class DivePlanService {

    private final DivePlanRepository repo;

    public DivePlanService(DivePlanRepository repo) {
        this.repo = repo;
    }

    /**
     * Get all of the dive plans.
     *
     * @return 200 with the list of dive plans
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @Operation(summary = "Service to get all the dive plans")
    @GetMapping
    public ResponseEntity<List<DivePlan>> getAll() {
        List<DivePlan> divePlans = new ArrayList<>();
        repo.findAll().forEach(divePlans::add);
        return ResponseEntity.ok(divePlans);
    }

    /**
     * Get one dive plan using the dive id.
     *
     * @param id The dive id
     * @return 200 with the dive plan, or 204 when it does not exist
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @Operation(summary = "Service to get one dive plan using the dive id")
    @GetMapping("/{id}")
    public ResponseEntity<DivePlan> getById(@PathVariable("id") Integer id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    /**
     * Add a new dive plan.  The dive plan is validated using the same Spring
     * validation as the web form.  When it is invalid a 400 Bad Request is sent
     * back with the error message for each field.  When it is valid the tank size
     * is calculated before saving.
     *
     * @param obj The dive plan sent in the request body
     * @param bindingResult The result of the validation
     * @return 200 with the saved dive plan, or 400 with the validation errors
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @Operation(summary = "Service to add a dive plan (400 Bad Request when the dive plan is not valid)")
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody DivePlan obj, BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(getErrors(bindingResult));
        }

        //A dive id of 0 or null means a new dive plan so the database generates the id.
        if (obj.getDiveId() != null && obj.getDiveId().equals(0)) {
            obj.setDiveId(null);
        }

        return saveWithCalculation(obj);
    }

    /**
     * Update an existing dive plan.
     *
     * @param id The dive id of the dive plan to update
     * @param obj The new values sent in the request body
     * @param bindingResult The result of the validation
     * @return 200 with the saved dive plan, 400 with the validation errors, or 404 when not found
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @Operation(summary = "Service to update a dive plan (400 Bad Request when the dive plan is not valid)")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable("id") Integer id, @Valid @RequestBody DivePlan obj,
                                    BindingResult bindingResult) {

        if (!repo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        if (bindingResult.hasErrors()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(getErrors(bindingResult));
        }

        obj.setDiveId(id);
        return saveWithCalculation(obj);
    }

    /**
     * Delete a dive plan.
     *
     * @param id The dive id of the dive plan to delete
     * @return 204 when deleted, or 404 when not found
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @Operation(summary = "Service to delete a dive plan")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Integer id) {

        if (!repo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Calculate the tank size using the business object and save the dive plan.
     *
     * @param obj The valid dive plan
     * @return 200 with the saved dive plan, or 400 when the calculation can not be done
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    private ResponseEntity<?> saveWithCalculation(DivePlan obj) {
        try {
            obj.setRecommendedTankSizeLiters(DivePlanBO.calculateTankSize(obj));
        } catch (IllegalArgumentException e) {
            Map<String, String> errors = new LinkedHashMap<>();
            errors.put("recommendedTankSizeLiters", "Could not calculate the tank size: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
        }
        return ResponseEntity.ok(repo.save(obj));
    }

    /**
     * Build a map of field name to error message from the validation result.
     *
     * @param bindingResult The result of the validation
     * @return Map of the field errors
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    private Map<String, String> getErrors(BindingResult bindingResult) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : bindingResult.getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return errors;
    }
}
