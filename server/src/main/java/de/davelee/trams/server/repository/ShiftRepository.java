package de.davelee.trams.server.repository;

import de.davelee.trams.server.model.Shift;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

/**
 * This class enables as part of Spring Data access to the shift objects stored in the Mongo DB.
 * @author Dave Lee
 */
public interface ShiftRepository extends MongoRepository<Shift, String> {

    /**
     * Return a list of shifts owned by this company and have a category starting with the supplied category.
     * @param company a <code>String</code> containing the name of the company to retrieve shifts for.
     * @param category a <code>String</code> containing the category that the shift should contain as a minimum.
     * @return a <code>List</code> of <code>Shift</code> objects containing the matching shifts (usually one).
     */
    List<Shift> findByCompanyAndCategory (final String company, final String category);

    /**
     * Return a list of shifts owned by this company and have a category matching the supplied category
     * and the supplied shift name.
     * @param company a <code>String</code> containing the name of the company to retrieve shifts for.
     * @param category a <code>String</code> containing the category that the shift must have.
     * @param name a <code>String</code> containing the name that the shift must have.
     * @return a <code>List</code> of <code>Shift</code> objects containing the matching shifts (usually one).
     */
    List<Shift> findByCompanyAndCategoryAndName (final String company, final String category, final String name);

    /**
     * Return a list of shifts owned by this company.
     * @param company a <code>String</code> containing the name of the company to retrieve shifts for.
     * @return a <code>List</code> of <code>Shift</code> objects containing the matching shifts.
     */
    List<Shift> findByCompany (final String company);

}
