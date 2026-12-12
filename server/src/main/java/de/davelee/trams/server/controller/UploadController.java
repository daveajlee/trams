package de.davelee.trams.server.controller;

import com.google.gson.Gson;
import de.davelee.trams.server.request.ImportZipRequest;
import de.davelee.trams.server.request.ImportJsonRequest;
import de.davelee.trams.server.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import de.davelee.trams.server.model.Person;

import java.util.*;

/**
 * This class provides REST endpoints which provide operations associated with uploading of data.
 * @author Dave Lee
 */
@RestController
@Tag(name="/api/upload")
@RequestMapping(value="/api/upload")
public class UploadController {

    @Autowired
    private ImportGTFSDataService gtfsDataService;

    @Autowired
    private ImportCSVDataService csvDataService;

    @Autowired
    private ImportDriverDataService driverDataService;

    @Autowired
    private FileSystemStorageService fileSystemStorageService;

    /**
     * Upload a zip file containing files either fulfilling the GTFS specification or the CSV specification.
     * Optionally a list of routes can be provided which should be imported and may be null if all routes should be imported.
     * Optionally a valid from and valid to date can also be provided (which are only read in the csv import).
     * The GTFS specification is specified here: https://developers.google.com/transit/gtfs
     * @param importZipRequest a <code>ImportZipRequest</code> containing the zip file, list of routes to import
     *                            and valid from and valid to dates.
     * @return a <code>ResponseEntity</code> object which returns the http status of this method if it was successful or not.
     */
    @PostMapping("/")
    @CrossOrigin
    @Operation(summary = "Upload Data file", description="Upload a GTFS or CSV Zip file to TraMS")
    @ApiResponses(value = {@ApiResponse(responseCode="200",description="Successfully imported GTFS/CSV Data"), @ApiResponse(responseCode="422",description="Entity could not be processed because zip file was not valid")})
    public ResponseEntity<Void> handleFileUpload(@ModelAttribute final ImportZipRequest importZipRequest) {
        String folderName = fileSystemStorageService.store(importZipRequest.getZipFile());
        List<String> routesToImport =  importZipRequest.getRoutesToImport() != null ?
                                        Arrays.asList(importZipRequest.getRoutesToImport().split(",")) : new ArrayList<>();
        if ( importZipRequest.getFileFormat().contentEquals("General Transit Feed Specification (GTFS)")) {
            if (gtfsDataService.readGTFSFile(folderName, routesToImport)) {
                return ResponseEntity.ok().build();
            }
        } else if ( importZipRequest.getFileFormat().contentEquals("Comma Separated Value (CSV)")) {
            if (csvDataService.readCSVFile(folderName, importZipRequest.getValidFromDate(), importZipRequest.getValidToDate())) {
                return ResponseEntity.ok().build();
            }
        }
        return ResponseEntity.unprocessableEntity().build();
    }

    /**
     * Upload a json file containing fake people who can be used as drivers.
     * @param importJsonRequest a <code>ImportJsonRequest</code> containing the json file.
     * @return a <code>ResponseEntity</code> object which returns the http status of this method if it was successful or not.
     */
    @PostMapping("/people")
    @CrossOrigin
    @Operation(summary = "Upload People Data file", description="Upload a JSON file with people data to TraMS")
    @ApiResponses(value = {@ApiResponse(responseCode="200",description="Successfully imported JSON Data"), @ApiResponse(responseCode="422",description="Entity could not be processed because file was not valid")})
    public ResponseEntity<Void> handleFileUpload(@ModelAttribute final ImportJsonRequest importJsonRequest) {
        try {
            String personList = new String(importJsonRequest.getFile().getBytes());
            Gson gson = new Gson();
            Person[] content = gson.fromJson(personList, Person[].class);
            int numberDriversToImport = Integer.parseInt(importJsonRequest.getNumDriversToImport());
            if ( numberDriversToImport > content.length ) {
                return ResponseEntity.unprocessableEntity().build();
            }
            driverDataService.importDriversFromPersonList(content, importJsonRequest.getCompany(), numberDriversToImport);
            return ResponseEntity.ok().build();
        } catch ( Exception exception ) {
            return ResponseEntity.unprocessableEntity().build();
        }
    }

}
