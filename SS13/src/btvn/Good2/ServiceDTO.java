package btvn.Good2;

import java.security.Timestamp;
import java.util.Scanner;

class ServiceDTO {
    private int serviceId;
    private String serviceName;
    private String type;
    private int quantity;
    private Timestamp usedAt;

    public ServiceDTO() {}

    public ServiceDTO(int serviceId, String serviceName, String type, int quantity, Timestamp usedAt) {
        this.serviceId = serviceId;
        this.serviceName = serviceName;
        this.type = type;
        this.quantity = quantity;
        this.usedAt = usedAt;
    }

    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public Timestamp getUsedAt() { return usedAt; }
    public void setUsedAt(Timestamp usedAt) { this.usedAt = usedAt; }

    @Override
    public String toString() {
        return "ServiceUsage{" +
                "serviceId=" + serviceId +
                ", serviceName='" + serviceName + '\'' +
                ", type='" + type + '\'' +
                ", quantity=" + quantity +
                ", usedAt=" + usedAt +
                '}';
    }

    public void setUsedAt(java.sql.Timestamp thoiGianSuDung) {
        
    }
}
