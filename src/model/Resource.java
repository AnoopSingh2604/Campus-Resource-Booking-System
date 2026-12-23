package model;

public abstract class Resource {
    private int resourceId;
    private String resourceName;
    private String status;

    public Resource(int resourceId, String resourceName, String status) {
        this.resourceId = resourceId;
        this.resourceName = resourceName;
        this.status = status;
    }

    public int getResourceId() { return resourceId; }
    public String getResourceName() { return resourceName; }
    public String getStatus() { return status; }

    // Ye method har child class ko khud define karna PADEGA
    public abstract String getResourceType();
}