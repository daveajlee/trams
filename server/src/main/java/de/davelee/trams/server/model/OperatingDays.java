package de.davelee.trams.server.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * This class represents the operating days of a Stop Time.
 * An operating day can consist of either a day of the week or calendar dates or both.
 * @author Dave Lee
 */
public class OperatingDays {

    /**
     * The days on which this stop takes place.
     */
    private List<DayOfWeek> operatingDays;

    /**
     * Special operating days on which this stop takes place in addition to operating days.
     */
    private List<LocalDateTime> specialOperatingDays;

    /**
     * Operating days where this service does not run because of disruptions.
     */
    private List<LocalDateTime> disruptedOperatingDays;

    /**
     * Ranges where this service operates such as schooldays or school holidays.
     */
    private List<OperatingDayRanges> operatingDayRanges;

    /**
     * Check if the supplied date is an operating day for this stop time. This means either that the stop times
     * run on this day of the week or on the supplied date and that this is not disrupted because of construction etc.
     * @param currentDateTime a <code>LocalDateTime</code> containing the date to check.
     * @return a <code>boolean</code> which is true iff this stop time operates on the supplied date.
     */
    public boolean checkIfOperatingDay ( final LocalDateTime currentDateTime ) {
        /*if ( disruptedOperatingDays != null && disruptedOperatingDays.contains(currentDateTime) ) {
            return false;
        }
        if ( specialOperatingDays != null ) {
            return operatingDays.contains(currentDateTime.getDayOfWeek()) || specialOperatingDays.contains(currentDateTime);
        } else {
            return operatingDays.contains(currentDateTime.getDayOfWeek());
        }*/
        return true;
    }

    public OperatingDays() {
    }

    public OperatingDays(List<DayOfWeek> operatingDays, List<LocalDateTime> specialOperatingDays, List<LocalDateTime> disruptedOperatingDays) {
        this.operatingDays = operatingDays;
        this.specialOperatingDays = specialOperatingDays;
        this.disruptedOperatingDays = disruptedOperatingDays;
    }

    public List<DayOfWeek> getOperatingDays() {
        return operatingDays;
    }

    public void setOperatingDays(List<DayOfWeek> operatingDays) {
        this.operatingDays = operatingDays;
    }

    public List<LocalDateTime> getSpecialOperatingDays() {
        return specialOperatingDays;
    }

    public void setSpecialOperatingDays(List<LocalDateTime> specialOperatingDays) {
        this.specialOperatingDays = specialOperatingDays;
    }

    public List<LocalDateTime> getDisruptedOperatingDays() {
        return disruptedOperatingDays;
    }

    public void setDisruptedOperatingDays(List<LocalDateTime> disruptedOperatingDays) {
        this.disruptedOperatingDays = disruptedOperatingDays;
    }

    public List<OperatingDayRanges> getOperatingDayRanges() {
        return operatingDayRanges;
    }

    public void setOperatingDayRanges(List<OperatingDayRanges> operatingDayRanges) {
        this.operatingDayRanges = operatingDayRanges;
    }

    @Override
    public String toString() {
        return "OperatingDays{" +
                "operatingDays=" + operatingDays +
                ", specialOperatingDays=" + specialOperatingDays +
                ", disruptedOperatingDays=" + disruptedOperatingDays +
                ", operatingDayRanges=" + operatingDayRanges +
                '}';
    }
}
