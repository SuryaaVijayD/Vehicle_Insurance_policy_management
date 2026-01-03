package com.example.demo.DTO;

import com.example.demo.model.PolicyStatus;

import java.sql.Date;

public class PolicyDTO
{
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    private Integer id;
   private Long policyNumber;
    private PolicyStatus policyStatus;
    private Long premiumAmount;
    private Date startDate;
    private Date endDate;
    private Integer customerId;
    private Long vehicleId;

    public PolicyDTO(Integer id,Long policyNumber, PolicyStatus policyStatus, Long premiumAmount, Date startDate, Date endDate , Integer customerId , Long vehicleId) {
        this.id = id;
        this.policyNumber = policyNumber;
        this.policyStatus = policyStatus;
        this.premiumAmount = premiumAmount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public Integer getcustomerId() {
        return customerId;
    }

    public void setcustomerId(){
        this.customerId = customerId;
    }

    public Long getPolicyNumber() {
        return policyNumber;
    }

    public void setPolicyNumber(Long policyNumber) {
        this.policyNumber = policyNumber;
    }

    public PolicyStatus getPolicyStatus() {
        return policyStatus;
    }

    public void setPolicyStatus(PolicyStatus policyStatus) {
        this.policyStatus = policyStatus;
    }

    public Long getPremiumAmount() {
        return premiumAmount;
    }

    public void setPremiumAmount(Long premiumAmount) {
        this.premiumAmount = premiumAmount;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }


}
