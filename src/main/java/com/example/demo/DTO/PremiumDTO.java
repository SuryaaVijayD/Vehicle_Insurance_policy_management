package com.example.demo.DTO;

public class PremiumDTO {
    private Integer policyDuration;
    private Long vehicleId;
    private String paymentMode;
    private String addOn;

    public Integer getPolicyDuration() {
        return policyDuration;
    }

    public void setPolicyDuration(Integer policyDuration) {
        this.policyDuration = policyDuration;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getAddOn() {
        return addOn;
    }

    public void setAddOn(String addOn) {
        this.addOn = addOn;
    }
}
