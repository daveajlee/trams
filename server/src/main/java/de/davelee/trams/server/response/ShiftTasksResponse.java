package de.davelee.trams.server.response;

/**
 * This class is part of the TraMS Server REST API. It represents a response from the server containing details
 * of all tasks of the matching shift. As well as containing details about the tasks in form of
 * an array of <code>ShiftTaskResponse</code> objects, the object also contains a simple count of the tasks.
 * @author Dave Lee
 */
public class ShiftTasksResponse {

    //a count of the number of tasks belonging to this shift which were found by the server.
    private Long count;

    //an array of all tasks found by the server.
    private ShiftTaskResponse[] shiftTaskResponses;

    public ShiftTasksResponse() {
    }

    public ShiftTasksResponse(Long count, ShiftTaskResponse[] shiftTaskResponses) {
        this.count = count;
        this.shiftTaskResponses = shiftTaskResponses;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }

    public ShiftTaskResponse[] getShiftTaskResponses() {
        return shiftTaskResponses;
    }

    public void setShiftTaskResponses(ShiftTaskResponse[] shiftTaskResponses) {
        this.shiftTaskResponses = shiftTaskResponses;
    }
}
