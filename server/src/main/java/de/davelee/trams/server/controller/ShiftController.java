package de.davelee.trams.server.controller;

import de.davelee.trams.server.model.Shift;
import de.davelee.trams.server.model.ShiftTask;
import de.davelee.trams.server.request.AddShiftTaskRequest;
import de.davelee.trams.server.request.CreateShiftRequest;
import de.davelee.trams.server.response.ShiftResponse;
import de.davelee.trams.server.response.ShiftTaskResponse;
import de.davelee.trams.server.response.ShiftTasksResponse;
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
    @CrossOrigin
    @PostMapping(value = "/")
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
        if (shiftService.addShift(shift)) {
            //Return ok if it was added successfully.
            return ResponseEntity.ok().build();
        }
        //Otherwise return an empty 500 response.
        return ResponseEntity.status(500).build();
    }

    /**
     * Insert a task for a particular shift.
     * @param addShiftTaskRequest a <code>AddShiftTaskRequest</code> object containing the task and shift information.
     * @return a <code>ResponseEntity</code> object containing the results of the action.
     */
    @PostMapping("/tasks")
    @CrossOrigin
    @Operation(summary = "Retrieve tasks for a shift", description="Retrieve tasks for a shift")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Successfully created shift"), @ApiResponse(responseCode = "409", description = "Shift does not already exist")})
    public ResponseEntity<Void> addShiftTask(@RequestBody AddShiftTaskRequest addShiftTaskRequest) {
        //First of all, check if the company and/or shift fields are empty or null, then return bad request.
        if (addShiftTaskRequest.getCompany().isBlank() || addShiftTaskRequest.getShiftName().isBlank()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        // Convert the request to the database object.
        ShiftTask shiftTask = new ShiftTask();
        shiftTask.setCompany(addShiftTaskRequest.getCompany());
        shiftTask.setTask(addShiftTaskRequest.getTask());
        shiftTask.setShiftName(addShiftTaskRequest.getShiftName());
        shiftTask.setStartTime(DateUtils.convertTimeToLocalTime(addShiftTaskRequest.getStartTime()));
        shiftTask.setEndTime(DateUtils.convertTimeToLocalTime(addShiftTaskRequest.getEndTime()));
        shiftTask.setStartLocation(addShiftTaskRequest.getStartLocation());
        shiftTask.setStopLocation(addShiftTaskRequest.getEndLocation());
        shiftTask.setJourneyNumber(addShiftTaskRequest.getJourneyNumber());
        // Create the shift task.
        if (shiftService.addShiftTask(shiftTask)) {
            //Return ok if it was added successfully.
            return ResponseEntity.ok().build();
        }
        //Otherwise return an empty 500 response.
        return ResponseEntity.status(500).build();
    }

    /**
     * Get all tasks for a particular shift.
     * @param company a <code>String</code> containing the name of the company to search for.
     * @param shiftName a <code>String</code> containing the name of the shift to retrieve tasks for.
     * @return a <code>ResponseEntity</code> object containing the results of the action.
     */
    @GetMapping("/tasks")
    @CrossOrigin
    @Operation(summary = "Retrieve tasks for a shift", description="Retrieve tasks for a shift")
    @ApiResponses(value = {@ApiResponse(responseCode="200",description="Successfully retrieved tasks for shift")})
    public ResponseEntity<ShiftTasksResponse> retrieveTasks (final String company, final String shiftName ) {
        //First of all, check if the company field and/or name and/or category fields are empty or null, then return bad request.
        if (company.isBlank() || shiftName.isBlank()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        // Get the tasks for this shift.
        List<ShiftTask> shiftTasks = shiftService.retrieveShiftTasksByCompanyAndShiftName(company, shiftName);
        // Create the response object.
        ShiftTasksResponse shiftTasksResponse = new ShiftTasksResponse();
        ShiftTaskResponse[] shiftTaskResponseArray = new ShiftTaskResponse[shiftTasks.size()];
        // Convert the tasks to a response object.
        for ( int i = 0; i < shiftTasks.size(); i++ ) {
            ShiftTaskResponse shiftTaskResponse = new ShiftTaskResponse();
            shiftTaskResponse.setTask(shiftTasks.get(i).getTask());
            shiftTaskResponse.setStartTime(DateUtils.convertLocalTimeToTime(shiftTasks.get(i).getStartTime()));
            shiftTaskResponse.setEndTime(DateUtils.convertLocalTimeToTime(shiftTasks.get(i).getEndTime()));
            shiftTaskResponse.setStartLocation(shiftTasks.get(i).getStartLocation());
            shiftTaskResponse.setEndLocation(shiftTasks.get(i).getStopLocation());
            shiftTaskResponse.setJourneyNumber(shiftTasks.get(i).getJourneyNumber());
            shiftTaskResponse.setShiftName(shiftTasks.get(i).getShiftName());
            shiftTaskResponse.setCompany(shiftTasks.get(i).getCompany());
            shiftTaskResponseArray[i] = shiftTaskResponse;
        }
        shiftTasksResponse.setShiftTaskResponses(shiftTaskResponseArray);
        shiftTasksResponse.setCount((long) shiftTaskResponseArray.length);
        // Return the response object.
        return ResponseEntity.ok(shiftTasksResponse);
    }

    /**
     * Retrieve a shift matching the name stored in the database for a particular company.
     * @param company a <code>String</code> containing the name of the company to search for.
     * @param category a <code>String</code> containing the category to search for.
     * @param name a <code>String</code> containing the name of the shift to search for.
     * @return a <code>ResponseEntity</code> object containing the results of the action.
     */
    @GetMapping("/")
    @CrossOrigin
    @Operation(summary = "Retrieve a shift", description="Retrieve a shift")
    @ApiResponses(value = {@ApiResponse(responseCode="200",description="Successfully retrieved shift")})
    public ResponseEntity<ShiftResponse> retrieveShift (final String company, final String category, final String name ) {
        //First of all, check if the company field and/or name fields are empty or null, then return bad request.
        if (company.isBlank() || name.isBlank() || category.isBlank() ) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        //Delete shift matching the specified criteria.
        List<Shift> shifts = shiftService.retrieveShiftsByCompanyAndCategoryAndName(company, category, name);
        if ( !shifts.isEmpty() ) {
            ShiftResponse shiftResponse = new ShiftResponse();
            shiftResponse.setCompany(shifts.getFirst().getCompany());
            shiftResponse.setName(shifts.getFirst().getName());
            shiftResponse.setStartTime(DateUtils.convertLocalTimeToTime(shifts.getFirst().getStartTime()));
            shiftResponse.setEndTime(DateUtils.convertLocalTimeToTime(shifts.getFirst().getEndTime()));
            shiftResponse.setCategory(shifts.getFirst().getCategory());
            shiftResponse.setDays(shifts.getFirst().getDays());
            return ResponseEntity.ok(shiftResponse);
        }
        //Return ok.
        return ResponseEntity.ok().build();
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