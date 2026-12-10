package ca.hccis.scuba.rest;

import ca.hccis.scuba.jpa.entity.DivePlan;
import ca.hccis.scuba.repositories.DivePlanRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * Secured REST service.  A valid Google JWT (id token) must be sent in the
 * Authorization header as "Bearer token".  Without a valid token Spring Security
 * sends back 401 Unauthorized.  The other services and web pages are not secured.
 *
 * @author Jonathan Dumaguing
 * @since 20261204
 */
@RestController
@RequestMapping("/api/secure/DivePlanService/v1/divePlans")
public class SecureDivePlanService {

    private final DivePlanRepository repo;

    /**
     * Constructor for the SecureDivePlanService.
     *
     * @param repo Dive plan repository used to access the database
     * @author Jonathan Dumaguing
     * @since 20261210
     */
    @Autowired
    public SecureDivePlanService(DivePlanRepository repo) {
        this.repo = repo;
    }

    /**
     * Get all of the dive plans.  Only reachable with a valid token.
     *
     * @param jwt The validated token
     * @return 200 with the list of dive plans
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @Operation(summary = "Secured service to get all the dive plans (requires a Bearer token)")
    @GetMapping
    public ResponseEntity<List<DivePlan>> getAll(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {

        System.out.println("Secure service called by: " + jwt.getClaimAsString("email")
                + " (subject " + jwt.getSubject() + ")");

        List<DivePlan> divePlans = new ArrayList<>();
        repo.findAll().forEach(divePlans::add);
        return ResponseEntity.ok(divePlans);
    }
}
