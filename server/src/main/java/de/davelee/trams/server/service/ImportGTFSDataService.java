package de.davelee.trams.server.service;

import de.davelee.trams.server.constant.VehicleStatus;
import de.davelee.trams.server.constant.VehicleType;
import de.davelee.trams.server.model.*;
import de.davelee.trams.server.model.Route;
import de.davelee.trams.server.model.Stop;
import de.davelee.trams.server.model.StopTime;
import de.davelee.trams.server.model.Vehicle;
import de.davelee.trams.server.repository.RouteRepository;
import de.davelee.trams.server.repository.StopTimeRepository;
import de.davelee.trams.server.repository.StopRepository;
import de.davelee.trams.server.repository.VehicleRepository;
import de.davelee.trams.server.utils.DateUtils;
import de.davelee.trams.server.utils.RouteUtils;
import de.davelee.trams.server.utils.StopUtils;
import org.onebusaway.gtfs.impl.GtfsDaoImpl;
import org.onebusaway.gtfs.model.*;
import org.onebusaway.gtfs.serialization.GtfsReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * This class provides a service for importing GTFS files which match the GTFS specification: https://developers.google.com/transit/gtfs
 * @author Dave Lee
 */
@Service
public class ImportGTFSDataService {

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private StopRepository stopRepository;

    @Autowired
    private StopTimeRepository stopTimeRepository;
    @Autowired
    private VehicleRepository vehicleRepository;

    /**
     * Read a gtfs folder and extract all departures from the supplied file and store them in the mongo db.
     * @param directory a <code>String</code> containing the directory to load the data from.
     * @param routesToImport a <code>List</code> of <code>String</code> containing the list of routes to import. If the list is empty then all routes
     *                       should be imported.
     * @return a <code>boolean</code> which is true iff the file could be read successfully.
     */
    public boolean readGTFSFile(final String directory, final List<String> routesToImport) {
        //Set counter for stopTime objects to ensure a valid identifier.
        int stopTimeCounter = 0;

        //Check that the directory exists - otherwise return false.
        if ( !directory.startsWith("/") && ImportGTFSDataService.class.getClassLoader().getResource(directory) == null ) {
            return false;
        }
        //Create a new reader with directory and a variable to store all data.
        try {
            GtfsReader reader = new GtfsReader();
            reader.setInputLocation(directory.startsWith("/") ?
                    new File(directory) :
                    new File(ImportGTFSDataService.class.getClassLoader().getResource(directory).getFile()));
            GtfsDaoImpl store = new GtfsDaoImpl();
            reader.setEntityStore(store);

            //Run the importer for data from the files.
            reader.run();

            //Import the route information.
            if (!routesToImport.isEmpty()) {
                //Import only the selected routes as long as routesToImport is not empty.
                for (org.onebusaway.gtfs.model.Route route : store.getAllRoutes()) {
                    if (shouldRouteBeImported(route, routesToImport)) {
                        importRoute(route, store.getAgencyForId(route.getAgency().getId()));
                    }
                }
            } else {
                //Otherwise import all routes as routesToImport is empty.
                for (org.onebusaway.gtfs.model.Route route : store.getAllRoutes()) {
                    importRoute(route, store.getAgencyForId(route.getAgency().getId()));
                }
            }

            for (org.onebusaway.gtfs.model.Stop gtfsStop : store.getAllStops()) {
                //Do not add duplicate stops to the database.
                if (!StopUtils.hasStopAlreadyBeenImported(gtfsStop.getName(), store.getAgencyForId(gtfsStop.getId().getAgencyId()).getName(), stopRepository)) {
                    importStop(gtfsStop, store.getAgencyForId(gtfsStop.getId().getAgencyId()).getName());
                }
            }

            //Import the stop time information.
            for (org.onebusaway.gtfs.model.StopTime gtfsStopTime : store.getAllStopTimes()) {
                //if ((!routesToImport.isEmpty() && shouldRouteBeImported(gtfsStopTime.getTrip().getRoute(), routesToImport))) {
                    //Add the StopTime information to the database.
                    List<ServiceCalendar> serviceCalendarList = store.getAllCalendars().stream().filter(sc -> sc.getServiceId().getId().contentEquals(gtfsStopTime.getTrip().getServiceId().getId())).collect(Collectors.toList());
                    StopTime stopTime = new StopTime();
                    stopTime.setCompany(store.getAgencyForId(gtfsStopTime.getTrip().getId().getAgencyId()).getName());
                    stopTime.setDepartureTime(DateUtils.convertTimeToLocalTime(convertTimeToHoursAndMinutes(gtfsStopTime.getDepartureTime())));
                    stopTime.setArrivalTime(DateUtils.convertTimeToLocalTime(convertTimeToHoursAndMinutes(gtfsStopTime.getArrivalTime())));
                    stopTime.setStopName(gtfsStopTime.getStop().getName());
                    stopTime.setDestination(gtfsStopTime.getTrip().getTripHeadsign());
                    stopTime.setRouteNumber(gtfsStopTime.getTrip().getRoute().getShortName());
                    stopTime.setJourneyNumber(gtfsStopTime.getTrip().getId().getId());
                    stopTime.setValidFromDate( serviceCalendarList.size() == 1 ? LocalDateTime.of(serviceCalendarList.get(0).getStartDate().getYear(), serviceCalendarList.get(0).getStartDate().getMonth(), serviceCalendarList.get(0).getStartDate().getDay(), 0,0): null );
                    stopTime.setValidToDate( serviceCalendarList.size() == 1 ? LocalDateTime.of(serviceCalendarList.get(0).getEndDate().getYear(), serviceCalendarList.get(0).getEndDate().getMonth(), serviceCalendarList.get(0).getEndDate().getDay(), 0, 0): null );
                    stopTime.setOperatingDays(serviceCalendarList.size() == 1 ? getOperatingDays(serviceCalendarList.get(0)) : null);
                    stopTimeRepository.insert(stopTime);
                    stopTimeCounter++;
                //}
            }

            // Import the vehicle information.
            for (org.onebusaway.gtfs.model.Vehicle gtfsVehicle : store.getAllVehicles()) {
                Vehicle vehicle = new Vehicle();
                vehicle.setCompany(store.getAgencyForId(gtfsVehicle.getId().getAgencyId()).getName());
                vehicle.setDeliveryDate(LocalDateTime.now());
                vehicle.setInspectionDate(LocalDateTime.now());
                vehicle.setFleetNumber(gtfsVehicle.getId().getId());
                vehicle.setLivery("");
                vehicle.setVehicleType(VehicleType.BUS);
                vehicle.setVehicleStatus(VehicleStatus.DELIVERED);
                vehicle.setSeatingCapacity(gtfsVehicle.getSeatedCapacity());
                vehicle.setStandingCapacity(gtfsVehicle.getStandingCapacity());
                vehicle.setModelName(gtfsVehicle.getDescription());
                vehicleRepository.insert(vehicle);
            }
            return true;
        } catch ( IOException ioException ) {
            return false;
        }
    }

    /**
     * This is a private helper method which determines that a route should be imported if it is contained in the list
     * of routes to import.
     * @param route a <code>Route</code> object which contains the route that would be imported.
     * @param routesToImport a <code>List</code> of <code>String</code> objects containing the lists which should be imported.
     * @return a <code>boolean</code> which is true iff the route should be imported.
     */
    private boolean shouldRouteBeImported (final org.onebusaway.gtfs.model.Route route, final List<String> routesToImport ) {
        for ( String routeNumber : routesToImport ) {
            if (route.getShortName().contentEquals(routeNumber)) {
                return true;
            }
        }
        return false;
    }

    /**
     * This is a private helper method to import the supplied route to the database.
     * @param route a <code>Route</code> object which should be imported.
     * @param agency a <code>Agency</code> object which contains the name of the operator of this route.
     */
    private void importRoute (final org.onebusaway.gtfs.model.Route route, final Agency agency ) {
        if ( !RouteUtils.hasRouteAlreadyBeenImported(route.getShortName(), agency.getName(), routeRepository) ) {
            Route routeObj = new Route();
            routeObj.setRouteNumber(route.getShortName());
            routeObj.setId(route.getId().getId());
            routeObj.setCompany(agency.getName());
            routeRepository.insert(routeObj);
        }
    }

    /**
     * This is a private helper method to import the supplied stop to the database.
     * @param stop a <code>Stop</code> object which should be imported.
     * @param company a <code>String</code> with the name of the company serving the stop.
     */
    private void importStop ( final org.onebusaway.gtfs.model.Stop stop, final String company ) {
        Stop stopObj = new Stop();
        stopObj.setId(stop.getId().getId());
        stopObj.setLatitude(stop.getLat());
        stopObj.setLongitude(stop.getLon());
        stopObj.setName(stop.getName());
        stopObj.setCompany(company);
        stopRepository.insert(stopObj);
    }

    /**
     * Private helper method to convert the time from seconds after midnight into the form HH:mm.
     * @param seconds a <code>int</code> with the number of seconds after midnight.
     * @return a <code>String</code> with the converted time in the format HH:mm.
     */
    private String convertTimeToHoursAndMinutes ( final int seconds ) {
        //Convert seconds to hours (divide by 60 twice).
        int correctHours = seconds / 60 / 60;
        //Adjust hours to take account of hours if greater than 23 then subtract 24.
        int adjustedHours = ( correctHours > 23 ) ? correctHours - 24 : correctHours;
        //Display hours by adding a 0 if below 10.
        String hoursStr = (adjustedHours < 10) ? "0" + adjustedHours : "" + adjustedHours;
        //Calcuate remaining minutes to calculate the minutes.
        int minutes = seconds-(correctHours*60*60);
        //Display minutes by adding a 0 if below 10.
        String minutesStr = ((minutes/60) < 10) ? "0" + minutes/60 : "" + minutes/60;
        //Return in HH:mm format.
        return hoursStr + ":" + minutesStr;
    }

    /**
     * This helper method converts the operating days of a service into a list of operating days.
     * @param serviceCalendar a <code>ServiceCalendar</code> object containing the operating days.
     * @return a <code>OperatingDays</code> object containing the operating days of this service.
     */
    private OperatingDays getOperatingDays (final ServiceCalendar serviceCalendar ) {
        //Create empty list
        List<DayOfWeek> operatingDays = new ArrayList<>();
        List<OperatingDayRanges> operatingDayRanges = new ArrayList<>();
        //Monday
        if ( serviceCalendar.getMonday() >= 1 ) {
            operatingDays.add(DayOfWeek.MONDAY);
            if ( serviceCalendar.getMonday() == 2 ) {
                operatingDayRanges.add(OperatingDayRanges.SCHOOL_HOLIDAYS);
            } else if ( serviceCalendar.getMonday() == 3 ) {
                operatingDayRanges.add(OperatingDayRanges.SCHOOLDAYS);
            }
        }
        //Tuesday
        if ( serviceCalendar.getTuesday() >= 1 ) {
            operatingDays.add(DayOfWeek.TUESDAY);
            if ( serviceCalendar.getTuesday() == 2 ) {
                operatingDayRanges.add(OperatingDayRanges.SCHOOL_HOLIDAYS);
            } else if ( serviceCalendar.getTuesday() == 3 ) {
                operatingDayRanges.add(OperatingDayRanges.SCHOOLDAYS);
            }
        }
        //Wednesday
        if ( serviceCalendar.getWednesday() >= 1 ) {
            operatingDays.add(DayOfWeek.WEDNESDAY);
            if ( serviceCalendar.getWednesday() == 2 ) {
                operatingDayRanges.add(OperatingDayRanges.SCHOOL_HOLIDAYS);
            } else if ( serviceCalendar.getWednesday() == 3 ) {
                operatingDayRanges.add(OperatingDayRanges.SCHOOLDAYS);
            }
        }
        //Thursday
        if ( serviceCalendar.getThursday() >= 1 ) {
            operatingDays.add(DayOfWeek.THURSDAY);
            if ( serviceCalendar.getThursday() == 2 ) {
                operatingDayRanges.add(OperatingDayRanges.SCHOOL_HOLIDAYS);
            } else if ( serviceCalendar.getThursday() == 3 ) {
                operatingDayRanges.add(OperatingDayRanges.SCHOOLDAYS);
            }
        }
        //Friday
        if ( serviceCalendar.getFriday() >= 1 ) {
            operatingDays.add(DayOfWeek.FRIDAY);
            if ( serviceCalendar.getFriday() == 2 ) {
                operatingDayRanges.add(OperatingDayRanges.SCHOOL_HOLIDAYS);
            } else if ( serviceCalendar.getFriday() == 3 ) {
                operatingDayRanges.add(OperatingDayRanges.SCHOOLDAYS);
            }
        }
        //Saturday
        if ( serviceCalendar.getSaturday() == 1 ) {
            operatingDays.add(DayOfWeek.SATURDAY);
        }
        //Sunday
        if ( serviceCalendar.getSunday() == 1 ) {
            operatingDays.add(DayOfWeek.SUNDAY);
        }
        //Return complete list of operating days.
        OperatingDays operatingDaysObj = new OperatingDays(operatingDays, null, null);
        if (!operatingDayRanges.isEmpty()) {
            operatingDaysObj.setOperatingDayRanges(operatingDayRanges);
        }
        return operatingDaysObj;
    }

}
