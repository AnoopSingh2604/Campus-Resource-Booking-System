package model;

public class Booking {
    private int bookingId;
    private int teacherId;
    private int resourceId;
    private String bookingDate;
    private String startTime;
    private String endTime;
    private String status;

    public Booking(int bookingId, int teacherId, int resourceId, String bookingDate,
                   String startTime, String endTime, String status) {
        this.bookingId = bookingId;
        this.teacherId = teacherId;
        this.resourceId = resourceId;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public int getBookingId() { return bookingId; }
    public int getTeacherId() { return teacherId; }
    public int getResourceId() { return resourceId; }
    public String getBookingDate() { return bookingDate; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getStatus() { return status; }
}