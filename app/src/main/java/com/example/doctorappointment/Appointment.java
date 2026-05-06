package com.example.doctorappointment;

public class Appointment {
    private long id;
    private String doctor;
    private String patientName;
    private String phone;
    private String date;
    private String time;

    public Appointment(long id, String doctor, String patientName, String phone, String date, String time) {
        this.id = id;
        this.doctor = doctor;
        this.patientName = patientName;
        this.phone = phone;
        this.date = date;
        this.time = time;
    }

    public long getId() { return id; }
    public String getDoctor() { return doctor; }
    public String getPatientName() { return patientName; }
    public String getPhone() { return phone; }
    public String getDate() { return date; }
    public String getTime() { return time; }
}