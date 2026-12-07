public class Location {
    private String name;
    private double distanceFromUstc;
    private int minutesFromUstc;
    private String transport;

    public Location(String name, double distanceFromUstc, int minutesFromUstc, String transport) {
        this.name = name;
        this.distanceFromUstc = distanceFromUstc;
        this.minutesFromUstc = minutesFromUstc;
        this.transport = transport;
    }

    public String getName() { return name; }
    public double getDistanceFromUstc() { return distanceFromUstc; }
    public int getMinutesFromUstc() { return minutesFromUstc; }
    public String getTransport() { return transport; }
}





