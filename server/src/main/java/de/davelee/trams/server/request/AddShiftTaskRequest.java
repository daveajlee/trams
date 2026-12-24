package de.davelee.trams.server.request;

/**
 * This class is part of the TraMS Server REST API. It represents a request to add a task to a shift.
 * @author Dave Lee
 */
public class AddShiftTaskRequest {

    /**
     * The name of the shift that the task belongs to.
     */
    private String shiftName;

    /**
     * The name of the task.
     */
    private String task;

    /**
     * The location of the task where the task starts (can be a depot or stop).
     */
    private String startLocation;

    /**
     * The location of the task where the task ends (can be a depot or stop).
     */
    private String endLocation;

    /**
     * The time that the task begins.
     */
    private String startTime;

    /**
     * The time that the task should end.
     */
    private String endTime;

    /**
     * The journey number if the start and end location differ. A journey number of -1 indicates
     * that the journey was not in public service.
     */
    private int journeyNumber;

    /**
     * The company that the shift and task belongs to.
     */
    private String company;

    public String getShiftName() {
        return shiftName;
    }

    public void setShiftName(String shiftName) {
        this.shiftName = shiftName;
    }

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }

    public String getStartLocation() {
        return startLocation;
    }

    public void setStartLocation(String startLocation) {
        this.startLocation = startLocation;
    }

    public String getEndLocation() {
        return endLocation;
    }

    public void setEndLocation(String endLocation) {
        this.endLocation = endLocation;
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

    public int getJourneyNumber() {
        return journeyNumber;
    }

    public void setJourneyNumber(int journeyNumber) {
        this.journeyNumber = journeyNumber;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }
}
