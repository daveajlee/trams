package de.davelee.trams.server.response;

/**
 * This class is part of the TraMS Server REST API. It represents a response with
 * a shift for a particular category and company.
 * @author Dave Lee
 */
public class ShiftResponse {

    /**
     * The name of this shift.
     */
    private String name;

    /**
     * The company that this shift belongs to.
     */
    private String company;

    /**
     * The category of the shift.
     */
    private String category;

    /**
     * The start time of this shift.
     */
    private String startTime;

    /**
     * The end time of this shift.
     */
    private String endTime;

    /**
     * The days that the shift runs.
     */
    private String[] days;

    public ShiftResponse() {
    }

    public ShiftResponse(String name, String company, String startTime, String endTime, String[] days) {
        this.name = name;
        this.company = company;
        this.startTime = startTime;
        this.endTime = endTime;
        this.days = days;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String[] getDays() {
        return days;
    }

    public void setDays(String[] days) {
        this.days = days;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
