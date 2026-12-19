package de.davelee.trams.server.controller;

import de.davelee.trams.server.model.Shift;
import de.davelee.trams.server.request.CreateShiftRequest;
import de.davelee.trams.server.service.ShiftService;
import de.davelee.trams.server.utils.DateUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * This class provides REST endpoints which provide operations associated with a single shift in the TraMS Server API.
 * @author Dave Lee
 */
@RestController
@Tag(name="/api/shift")
@RequestMapping(value="/api/shift")
public class ShiftController {

    @Autowired
    private ShiftService shiftService;

    /**
     * Create a shift based on the supplied shift request.
     * @param createShiftRequest a <code>CreateShiftRequest</code> object containing the information about the shift which should be created.
     * @return a <code>ResponseEntity</code> containing the results of the action.
     */
    @Operation(summary = "Create a shift", description = "Create a shift")
    @PostMapping(value = "/")
    @CrossOrigin
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Successfully created shift"), @ApiResponse(responseCode = "409", description = "Shift conflicted with a shift that already exists")})
    public ResponseEntity<Void> createShift(@RequestBody CreateShiftRequest createShiftRequest) {
        //Check that the request is valid.
        if (createShiftRequest.getCompany().isBlank() ) {
            return ResponseEntity.badRequest().build();
        }
        //Check that this shift does not already exist.
        List<Shift> shifts = shiftService.retrieveShiftsByCompanyAndCategoryAndName(createShiftRequest.getCompany(), createShiftRequest.getCategory(), createShiftRequest.getName());
        if (shifts != null && !shifts.isEmpty()) {
            return ResponseEntity.status(409).build();
        }
        //Construct the shift and add it to the database.
        Shift shift = new Shift();
        shift.setCompany(createShiftRequest.getCompany());
        shift.setName(createShiftRequest.getName());
        shift.setStartTime(DateUtils.convertTimeToLocalTime(createShiftRequest.getStartTime()));
        shift.setEndTime(DateUtils.convertTimeToLocalTime(createShiftRequest.getEndTime()));
        shift.setDays(createShiftRequest.getDays());
        shift.setCategory(createShiftRequest.getCategory());
        System.out.println(shift);
        if (shiftService.addShift(shift)) {
            //Return ok if it was added successfully.
            return ResponseEntity.ok().build();
        }
        //Otherwise return an empty 500 response.
        return ResponseEntity.status(500).build();
    }

    /**
     * Delete a shift matching the name and category stored in the database for a particular company.
     * @param company a <code>String</code> containing the name of the company to search for.
     * @param category a <code>String</code> containing the category to search for.
     * @param name a <code>String</code> containing the name of the shift to search for.
     * @return a <code>ResponseEntity</code> object containing the results of the action.
     */
    @DeleteMapping("/")
    @CrossOrigin
    @Operation(summary = "Delete a shift", description="Delete a shift")
    @ApiResponses(value = {@ApiResponse(responseCode="200",description="Successfully deleted shift")})
    public ResponseEntity<Void> deleteShift (final String company, final String category, final Optional<String> name ) {
        //First of all, check if the company field and/or name and/or category fields are empty or null, then return bad request.
        if (company.isBlank() || category.isBlank()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        //Delete shift matching the specified criteria.
        shiftService.deleteShift(company, name, category);
        //Return ok.
        return ResponseEntity.ok().build();
    }

}