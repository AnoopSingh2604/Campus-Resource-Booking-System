package model;

public class Lab extends Resource {
    private int numberOfComputers;

    public Lab(int resourceId, String resourceName, String status, int numberOfComputers) {
        super(resourceId, resourceName, status);
        this.numberOfComputers = numberOfComputers;
    }

    public int getNumberOfComputers() { return numberOfComputers; }

    @Override
    public String getResourceType() {
        return "LAB";
    }
}