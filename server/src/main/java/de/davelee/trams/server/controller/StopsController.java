package de.davelee.trams.server.controller;

import de.davelee.trams.server.model.Stop;
import de.davelee.trams.server.model.StopTime;
import de.davelee.trams.server.response.StopResponse;
import de.davelee.trams.server.response.StopsResponse;
import de.davelee.trams.server.service.StopService;
import de.davelee.trams.server.service.StopTimeService;
import de.davelee.trams.server.service.SuggestStopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * This class provides REST endpoints which provide operations associated with stops in the TraMS Server API.
 * @author Dave Lee
 */
@RestController
@Tag(name="/api/stops")
@RequestMapping(value="/api/stops")
public class StopsController {

    @Autowired
    private StopService stopService;

    @Autowired
    private StopTimeService stopTimeService;

    @Autowired
    private SuggestStopService suggestStopService;

    /**
     * Return all stops currently stored in the database for a particular company or if a route number
     * is supplied all stops for that company and route number.
     * @param company a <code>String</code> containing the name of the company to search for.
     * @param routeNumber a <code>String</code> containing the route number to search for which is optional.
     * @return a <code>List</code> of <code>Stop</code> objects which may be null if there are no stops in the database.
     */
    @GetMapping("/")
    @CrossOrigin
    @ResponseBody
    @Operation(summary = "Get stops", description="Return all stops for the company with the specified route number (optional)")
    @ApiResponses(value = {@ApiResponse(responseCode="200",description="Successfully returned stops")})
    public ResponseEntity<StopsResponse> getStops (final String company, final Optional<String> routeNumber ) {
        //First of all, check if the company field is empty or null, then return bad request.
        if (company.isBlank()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        //Retrieve the stops for this company.
        List<Stop> stops = routeNumber.isPresent() ? getStopsForRouteNumber(company, routeNumber.get()) : stopService.getStopsByCompany(company);
        //If stops is null or empty then return 204.
        if ( stops == null || stops.size() == 0 ) {
            return ResponseEntity.noContent().build();
        }
        //Otherwise convert to stops response and return.
        StopResponse[] stopResponses = new StopResponse[stops.size()];
        for ( int i = 0; i < stopResponses.length; i++ ) {
            stopResponses[i] = new StopResponse();
            stopResponses[i].setCompany(stops.get(i).getCompany());
            stopResponses[i].setLatitude(stops.get(i).getLatitude());
            stopResponses[i].setLongitude(stops.get(i).getLongitude());
            stopResponses[i].setWaitingTime(stops.get(i).getWaitingTime());
            stopResponses[i].setDistances(stops.get(i).getDistances());
            stopResponses[i].setName(stops.get(i).getName());
        }
        return ResponseEntity.ok(new StopsResponse((long) stopResponses.length, stopResponses));
    }

    /**
     * Return all address and/or landmarks for a particular operator.
     * @param operator a <code>String</code> containing the operator to return the addresses/landmarks for.
     * @return a <code>List</code> of <code>String</code> containing the addresses/landmarks.
     */
    @GetMapping("/addressesForOperator")
    @CrossOrigin
    @ResponseBody
    @Operation(summary = "Get addresses/landmarks", description="Get all addresses/landmarks for a particular operator")
    @ApiResponses(value = {@ApiResponse(responseCode="200",description="Successfully returned stops")})
    public List<String> getAddressesForOperator ( final String operator) {
        return suggestStopService.getAddressesForOperator(operator);
    }

    /**
     * Delete all stops currently stored in the database for a particular company.
     * @param company a <code>String</code> containing the name of the company to search for.
     * @return a <code>ResponseEntity</code> object containing the results of the action.
     */
    @DeleteMapping("/")
    @CrossOrigin
    @Operation(summary = "Delete stops", description="Delete all stops")
    @ApiResponses(value = {@ApiResponse(responseCode="200",description="Successfully deleted stops")})
    public ResponseEntity<Void> deleteStops (final String company ) {
        //First of all, check if the company field is empty or null, then return bad request.
        if (company.isBlank()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        //Delete all stops for this company.
        stopService.deleteStops(company);
        //Return ok.
        return ResponseEntity.ok().build();
    }

    /**
     * Private helper method to retrieve the stops served by a particular route number.
     * @param company a <code>String</code> with the name of the company to search for.
     * @param routeNumber a <code>String</code> with the route number to search for.
     * @return a <code>List</code> of <code>Stop</code> objects which may be null if there are no stops in the database.
     */
    private List<Stop> getStopsForRouteNumber ( final String company, final String routeNumber ) {
        List<String> stopNames = new ArrayList<String>();
        List<StopTime> stopTimes = stopTimeService.getStopTimesForRouteNumber(company, routeNumber);
        for (StopTime stopTime : stopTimes) {
            if (!stopNames.contains(stopTime.getStopName())) {
                stopNames.add(stopTime.getStopName());
            }
        }
        List<Stop> servedStops = new ArrayList<>();
        for ( String stopName : stopNames ) {
            servedStops.add(stopService.getStop(company, stopName));
        }
        return servedStops;
    }

}
