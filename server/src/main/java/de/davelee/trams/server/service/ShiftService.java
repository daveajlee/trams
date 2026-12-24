package de.davelee.trams.server.service;

import de.davelee.trams.server.model.Shift;
import de.davelee.trams.server.model.ShiftTask;
import de.davelee.trams.server.repository.ShiftRepository;
import de.davelee.trams.server.repository.ShiftTaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * This class provides a service for managing timetables in Trams Server.
 * @author Dave Lee
 */
@Service
public class ShiftService {

    @Autowired
    private ShiftRepository shiftRepository;

    @Autowired
    private ShiftTaskRepository shiftTaskRepository;

    /**
     * Add the supplied shift to the database.
     * @param shift <code>Shift</code> object containing the information about the shift to be added.
     * @return a <code>boolean</code> which is true iff the shift was added successfully.
     */
    public boolean addShift(final Shift shift) {
        //If the shift is valid, then attempt to add shift to db.
        return shiftRepository.insert(shift) != null;
    }

    /**
     * Retrieve all shifts starting with the supplied company name, category and name from the database.
     * @param company a <code>String</code> with the name of the company to search for.
     * @param category a <code>String</code> with the category to search for.
     * @param name a <code>Stringt</code> with the name of the shift to search for.
     * @return a <code>List</code> of <code>Shift</code> objects matching the supplied criteria.
     */
    public List<Shift> retrieveShiftsByCompanyAndCategoryAndName (final String company, final String category, final String name) {
        //Return all matching shifts
        return shiftRepository.findByCompanyAndCategoryAndName(company, category, name);
    }

    /**
     * Retrieve all shifts for a particular company from the database for a particular category.
     * @param company a <code>String</code> with the company to search for.
     * @param category a <code>String</code> with the category to search for.
     * @return a <code>List</code> of <code>Shift</code> objects.
     */
    public List<Shift> retrieveShiftsByCompanyAndCategory ( final String company, final String category) {
        //Return the shifts found.
        return shiftRepository.findByCompanyAndCategory(company, category);
    }

    /**
     * Retrieve all shifts for a particular company from the database for all types.
     * @param company a <code>String</code> with the company to search for.
     * @return a <code>List</code> of <code>Shift</code> objects.
     */
    public List<Shift> retrieveShiftsByCompany (final String company) {
        //Return the shifts found.
        return shiftRepository.findByCompany(company);
    }

    /**
     * Delete all shifts currently stored in the database for the specified company.
     * @param company a <code>String</code> object containing the name of the company to delete shifts for.
     */
    public void deleteShifts(final String company) {
        List<Shift> shifts = retrieveShiftsByCompany(company);
        shifts.forEach(shiftRepository::delete);
    }

    /**
     * Delete all shifts matching the supplied name and category currently stored in the database for the specified company.
     * @param company a <code>String</code> object containing the name of the company to delete shift for.
     * @param name a <code>String</code> containing the name of the shift to delete (which is optional).
     * @param category a <code>String</code> containing the category of the shift to delete.
     */
    public void deleteShift(final String company, final Optional<String> name, final String category) {
        if ( name.isPresent() ) {
            List<Shift> shifts = shiftRepository.findByCompanyAndCategoryAndName(company, category, name.get());
            shifts.forEach(shiftRepository::delete);
        } else {
            List<Shift> shifts = shiftRepository.findByCompanyAndCategory(company, category);
            shifts.forEach(shiftRepository::delete);
        }
    }

    /**
     * Add the supplied task to the supplied shift in the database.
     * @param shiftTask <code>ShiftTask</code> object containing the information about the task to be added.
     * @return a <code>boolean</code> which is true iff the task was added successfully.
     */
    public boolean addShiftTask(final ShiftTask shiftTask) {
        //If the task is valid, then attempt to add task to db.
        return shiftTaskRepository.insert(shiftTask) != null;
    }

    /**
     * Retrieve the tasks for the specified shift for the specified company.
     * @param company a <code>String</code> object with the name of the company.
     * @param shiftName a <code>String</code> object with the name of the shift.
     * @return a <code>List</code> of <code>ShiftTasks</code> object with the tasks found.
     */
    public List<ShiftTask> retrieveShiftTasksByCompanyAndShiftName(final String company, final String shiftName) {
        // Return the tasks found.
        return shiftTaskRepository.findByCompanyAndShiftName(company, shiftName);
    }

}
