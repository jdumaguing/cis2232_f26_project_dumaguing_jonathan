package ca.hccis.scuba.repositories;

import ca.hccis.scuba.jpa.entity.DivePlan;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for the DivePlan entity.  The CrudRepository gives
 * us save, findById, findAll, existsById and deleteById without writing any sql.
 *
 * @author Jonathan Dumaguing
 * @since 20261119
 */
@Repository
public interface DivePlanRepository extends CrudRepository<DivePlan, Integer> {

    /**
     * Find the dive plans where the diver name contains the text (not case sensitive).
     * Spring Data JPA creates the query from the method name.
     *
     * @param diverName Text to search for in the diver name
     * @return The matching dive plans
     * @author Jonathan Dumaguing
     * @since 20261210
     */
    List<DivePlan> findByDiverNameContainingIgnoreCase(String diverName);
}
