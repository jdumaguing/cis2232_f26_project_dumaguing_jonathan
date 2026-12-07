package ca.hccis.scuba.controllers;

import ca.hccis.scuba.bo.DiveConditionsBO;
import ca.hccis.scuba.entity.ExternalApiEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller to administer the call to the external apis for the dive conditions.
 *
 * @author Jonathan Dumaguing
 * @since 20261207
 */
@Controller
@RequestMapping("/diveconditions")
public class ExternalApiController {

    private static final Logger logger = LoggerFactory.getLogger(ExternalApiController.class);

    /**
     * Send the user to the dive conditions view.
     *
     * @param model
     * @return view for the dive conditions
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    @RequestMapping("")
    public String home(Model model) {
        logger.info("Running the dive conditions (external api) controller");
        model.addAttribute("externalApiEntity", new ExternalApiEntity());
        model.addAttribute("diveSites", DiveConditionsBO.DIVE_SITES);
        return "externalapi/diveConditions";
    }

    /**
     * Process the call to the external apis.
     *
     * @param model
     * @param externalApiEntity Object containing the inputs for the call
     * @return view to show the result
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    @RequestMapping("/submit")
    public String submitExternalApiCall(Model model, @ModelAttribute("externalApiEntity") ExternalApiEntity externalApiEntity) {

        logger.info("Getting dive conditions for: " + externalApiEntity.getInput());

        //Call the apis, parse the json and print the attributes to the console.
        DiveConditionsBO.process(externalApiEntity);

        //Put objects in model so they can be used on the view (html)
        model.addAttribute("externalApiEntity", externalApiEntity);
        model.addAttribute("diveSites", DiveConditionsBO.DIVE_SITES);
        return "externalapi/diveConditions";
    }
}
