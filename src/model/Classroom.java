package model;

public class Classroom extends Resource {
    private int capacity;

    public Classroom(int resourceId, String resourceName, String status, int capacity) {
        super(resourceId, resourceName, status);  // Parent (Resource) ka constructor call kiya
        this.capacity = capacity;
    }

    public int getCapacity() { return capacity; }

    @Override
    public String getResourceType() {
        return "CLASSROOM";
    }
}