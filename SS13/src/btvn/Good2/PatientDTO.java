package btvn.Good2;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class PatientDTO {
    private int patientId;
    private String patientName;
    private int age;
    private String gender;
    private List<ServiceDTO> services;

    public PatientDTO() {
        services = new ArrayList<>();
    }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public List<ServiceDTO> getServices() { return services; }
    public void setServices(List<ServiceDTO> services) { this.services = services; }
}
