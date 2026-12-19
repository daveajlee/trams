package de.davelee.trams.server.controller;

import de.davelee.trams.server.model.Shift;
import de.davelee.trams.server.response.ShiftResponse;
import de.davelee.trams.server.response.ShiftsResponse;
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

/**
 * This class provides REST endpoints which provide operations associated with shifts in the TraMS Server API.
 * @author Dave Lee
 */
@RestController
@Tag(name="/api/shifts")
@RequestMapping(value="/api/shifts")
public class ShiftsController {

    @Autowired
    private ShiftService shiftService;

    /**
     * Delete all shifts currently stored in the database for a particular company.
     * @param company a <code>String</code> containing the name of the company to search for.
     * @return a <code>ResponseEntity</code> object containing the results of the action.
     */
    @DeleteMapping("/")
    @CrossOrigin
    @Operation(summary = "Delete shifts", description="Delete all shifts")
    @ApiResponses(value = {@ApiResponse(responseCode="200",description="Successfully deleted shifts")})
    public ResponseEntity<Void> deleteShifts (final String company ) {
        //First of all, check if the company field is empty or null, then return bad request.
        if (company.isBlank()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        //Delete all shifts for this company.
        shiftService.deleteShifts(company);
        //Return ok.
        return ResponseEntity.ok().build();
    }

    /**
     * Return all shifts currently stored in the database for a particular company and category.
     * @param company a <code>String</code> containing the name of the company to search for.
     * @param category a <code>String</code> containing the category to search for.
     * @return a <code>List</code> of <code>ShiftsResponse</code> objects which may be null if there are no shifts in the database.
     */
    @GetMapping("/")
    @CrossOrigin
    @ResponseBody
    @Operation(summary = "Get shifts", description="Return all shifts for the company with the specified category")
    @ApiResponses(value = {@ApiResponse(responseCode="200",description="Successfully returned shifts")})
    public ResponseEntity<ShiftsResponse> getShifts (final String company, final String category ) {
        //First of all, check if the company and/or category field is empty or null, then return bad request.
        if (company.isBlank() || category.isBlank()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        //Retrieve the shifts for this company.
        List<Shift> shifts = shiftService.retrieveShiftsByCompanyAndCategory(company, category);
        //If shifts is null or empty then return 204.
        if ( shifts == null || shifts.isEmpty() ) {
            return ResponseEntity.noContent().build();
        }
        //Otherwise convert to shifts response and return.
        ShiftResponse[] shiftResponses = new ShiftResponse[shifts.size()];
        for ( int i = 0; i < shiftResponses.length; i++ ) {
            shiftResponses[i] = new ShiftResponse();
            shiftResponses[i].setCompany(shifts.get(i).getCompany());
            shiftResponses[i].setName(shifts.get(i).getName());
            shiftResponses[i].setStartTime(DateUtils.convertLocalTimeToTime(shifts.get(i).getStartTime()));
            shiftResponses[i].setEndTime(DateUtils.convertLocalTimeToTime(shifts.get(i).getEndTime()));
            shiftResponses[i].setCategory(shifts.get(i).getCategory());
            shiftResponses[i].setDays(shifts.get(i).getDays());
        }
        ShiftsResponse shiftsResponse = new ShiftsResponse();
        shiftsResponse.setCount((long) shiftResponses.length);
        shiftsResponse.setShiftResponses(shiftResponses);
        return ResponseEntity.ok(shiftsResponse);
    }

}

