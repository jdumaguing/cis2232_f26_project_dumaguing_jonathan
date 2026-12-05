package ca.hccis.scuba.graphql;

import ca.hccis.scuba.bo.DivePlanBO;
import ca.hccis.scuba.jpa.entity.DivePlan;
import ca.hccis.scuba.repositories.DivePlanRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * GraphQL controller for the dive plans.  Provides the view (all and by id) and
 * the add.  Test it using GraphiQL at /graphiql.
 *
 * @author Jonathan Dumaguing
 * @since 20261204
 */
@Controller
public class DivePlanGraphQLController {

    private final DivePlanRepository repo;
    private final Validator validator;

    public DivePlanGraphQLController(DivePlanRepository repo, Validator validator) {
        this.repo = repo;
        this.validator = validator;
    }

    /**
     * View all of the dive plans.
     *
     * @return List of the dive plans
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @QueryMapping
    public List<DivePlan> divePlans() {
        List<DivePlan> divePlans = new ArrayList<>();
        repo.findAll().forEach(divePlans::add);
        return divePlans;
    }

    /**
     * View one dive plan.
     *
     * @param id The dive id
     * @return The dive plan or null when not found
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @QueryMapping
    public DivePlan divePlanById(@Argument("id") Integer id) {
        return repo.findById(id).orElse(null);
    }

    /**
     * Add a dive plan.  The same validation as the web form is used.  The tank
     * size is calculated using the business object before saving.
     *
     * @param input The values for the new dive plan
     * @return The saved dive plan
     * @throws IllegalArgumentException when the input is not valid (shown as a GraphQL error)
     * @author Jonathan Dumaguing
     * @since 20261204
     */
    @MutationMapping
    public DivePlan createDivePlan(@Argument("input") DivePlanInput input) {

        DivePlan entity = input.toEntity();

        Set<ConstraintViolation<DivePlan>> violations = validator.validate(entity);
        if (!violations.isEmpty()) {
            StringBuilder message = new StringBuilder("Invalid dive plan:");
            for (ConstraintViolation<DivePlan> violation : violations) {
                message.append(" ").append(violation.getMessage()).append(".");
            }
            throw new IllegalArgumentException(message.toString());
        }

        entity.setRecommendedTankSizeLiters(DivePlanBO.calculateTankSize(entity));
        return repo.save(entity);
    }
}
