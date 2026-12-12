package de.davelee.trams.server.service;

import de.davelee.trams.server.model.Driver;
import de.davelee.trams.server.model.Person;
import de.davelee.trams.server.repository.DriverRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * This class provides a service for importing driver data from a Person List JSON file.
 * @author Dave Lee
 */
@Service
public class ImportDriverDataService {

    @Autowired
    private DriverRepository driverRepository;

    public boolean importDriversFromPersonList(final Person[] personList, final String company, final int numberDriversToImport) {
        for ( int i = 0; i < numberDriversToImport; i++ ) {
            Driver driver = new Driver();
            driver.setCompany(company);
            driver.setContractedHours(generateRandomHours());
            driver.setName(personList[i].getGivenName() + " " + personList[i].getSurname());
            driver.setStartDate(LocalDateTime.now());
            driverRepository.insert(driver);
        }
        return true;
    }

    private int generateRandomHours() {
        Random random = new Random();
        int myNum = random.nextInt(4);
        switch (myNum) {
            case 0:
                return 30;
            case 1:
                return 35;
            case 2:
                return 37;
            default:
                return 39;
        }
    }

}
