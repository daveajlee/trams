package de.davelee.trams.server.response;

/**
 * This class is part of the TraMS Server REST API. It represents a response from the server containing details
 * of all matched shifts according to specified criteria. As well as containing details about the shifts in form of
 * an array of <code>ShiftResponse</code> objects, the object also contains a simple count of the shifts.
 * @author Dave Lee
 */
public class ShiftsResponse {

    //a count of the number of shifts which were found by the server.
    private Long count;

    //an array of all shifts found by the server.
    private ShiftResponse[] shiftResponses;

    public ShiftsResponse() {
    }

    public ShiftsResponse(Long count, ShiftResponse[] shiftResponses) {
        this.count = count;
        this.shiftResponses = shiftResponses;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }

    public ShiftResponse[] getShiftResponses() {
        return shiftResponses;
    }

    public void setShiftResponses(ShiftResponse[] shiftResponses) {
        this.shiftResponses = shiftResponses;
    }
}
