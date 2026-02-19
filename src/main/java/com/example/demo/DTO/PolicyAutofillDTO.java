package com.example.demo.DTO;

public class PolicyAutofillDTO {

    private Integer premiumAmount;
    private Integer policyDuration;
    private Integer customerId;
    private Long vehicleId;

    public Integer getPremiumAmount() {
        return premiumAmount;
    }

    public void setPremiumAmount(Integer premiumAmount) {
        this.premiumAmount = premiumAmount;
    }

    public Integer getPolicyDuration() {
        return policyDuration;
    }

    public void setPolicyDuration(Integer policyDuration) {
        this.policyDuration = policyDuration;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }
}
