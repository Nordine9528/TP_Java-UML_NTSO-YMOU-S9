package Classes;

import java.time.LocalDateTime;

public class flight {

    private String airLineCode;
    private String airLineName;
    private int number;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;

    private Aeroport departure;
    private Aeroport arrival;

    public flight(String airLineCode, String airLineName, int number,
                  Aeroport departure, Aeroport arrival,
                  LocalDateTime departureTime, LocalDateTime arrivalTime) {
        this.airLineCode = airLineCode;
        this.airLineName = airLineName;
        this.number = number;
        this.departure = departure;
        this.arrival = arrival;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
    }

    public Aeroport getDeparture() {
        return departure;
    }

    public Aeroport getArrival() {
        return arrival;
    }

    public String getAirLineCode() {
        return airLineCode;
    }

    public String getAirLineName() {
        return airLineName;
    }

    public int getNumber() {
        return number;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    @Override
    public String toString() {
        return airLineCode + number + " (" + airLineName + ") : "
                + departure.getIATA() + " " + departureTime + " -> "
                + arrival.getIATA() + " " + arrivalTime;
    }
}