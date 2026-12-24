package de.davelee.trams.server.repository;

import de.davelee.trams.server.model.ShiftTask;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

/**
 * This class enables as part of Spring Data access to the shift task objects stored in the Mongo DB.
 * @author Dave Lee
 */

public interface ShiftTaskRepository extends MongoRepository<ShiftTask, String> {

    /**
     * Return a list of shift tasks owned by this company and matching the specified shift name.
     * @param company a <code>String</code> containing the name of the company to retrieve shift tasks for.
     * @param shiftName a <code>String</code> containing the name of the shift.
     * @return a <code>List</code> of <code>Shift</code> objects containing the matching shift tasks.
     */
    List<ShiftTask> findByCompanyAndShiftName (final String company, final String shiftName );
}
