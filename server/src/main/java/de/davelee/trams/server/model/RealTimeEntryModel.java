package de.davelee.trams.server.model;

/**
 * Represent an entry for the real time output for the trams server api. Normally a real time output consists of
 * several entries.
 * @author Dave Lee
 */
public class RealTimeEntryModel {
	
	private String routeNumber;
	private String journeyNumber;
	private String destination;
	private int mins;

	/**
	 * Return the route number for this real time entry.
	 * @return a <code>String</code> containing the route number.
	 */
	public String getRouteNumber() {
		return routeNumber;
	}

	/**
	 * Set the route number for this real time entry.
	 * @param routeNumber a <code>String</code> containing the route number.
	 */
	public void setRouteNumber(final String routeNumber) {
		this.routeNumber = routeNumber;
	}

	/**
	 * Return the journey number for this real time entry.
	 * @return a <code>String</code> containing the journey number.
	 */
	public String getJourneyNumber() {
		return journeyNumber;
	}

	/**
	 * Set the journey number for this real time entry.
	 * @param journeyNumber a <code>String</code> containing the journey number.
	 */
	public void setJourneyNumber(final String journeyNumber) {
		this.journeyNumber = journeyNumber;
	}

	/**
	 * Return the destination for this real time entry.
	 * @return a <code>String</code> containing the destination for this real time entry.
	 */
	public String getDestination() {
		return destination;
	}

	/**
	 * Set the destination for this real time entry.
	 * @param destination a <code>String</code> containing the destination for this real time entry.
	 */
	public void setDestination(final String destination) {
		this.destination = destination;
	}

	/**
	 * Return the number of minutes until departure for this real time entry.
	 * @return a <code>int</code> containing the number of minutes.
	 */
	public int getMins() {
		return mins;
	}

	/**
	 * Set the number of minutes until departure for this real time entry.
	 * @param mins a <code>int</code> containing the number of minutes.
	 */
	public void setMins(final int mins) {
		this.mins = mins;
	}

}
