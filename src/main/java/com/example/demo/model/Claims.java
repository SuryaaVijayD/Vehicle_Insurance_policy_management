package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

@Entity
@Table(name = "claims")
public class Claims {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer claimId;

    @NotNull
    private Integer policyId;

    private Long claimAmount;
    private String claimReason;
    private Date claimDate;

    @Enumerated(EnumType.STRING)
    private SubmitStatus claimStatus;

    @Temporal(TemporalType.TIMESTAMP)
    private Date claimAt;

    public Integer getClaimId() {
        return claimId;
    }

    public void setClaimId(Integer claimId) {
        this.claimId = claimId;
    }

    public Integer getPolicyId() {
        return policyId;
    }

    public void setPolicyId(Integer policyId) {
        this.policyId = policyId;
    }

    public Long getClaimAmount() {
        return claimAmount;
    }

    public void setClaimAmount(Long claimAmount) {
        this.claimAmount = claimAmount;
    }

    public String getClaimReason() {
        return claimReason;
    }

    public void setClaimReason(String claimReason) {
        this.claimReason = claimReason;
    }

    public Date getClaimDate() {
        return claimDate;
    }

    public void setClaimDate(Date claimDate) {
        this.claimDate = claimDate;
    }

    public String getClaimStatus() {
        return claimStatus.toString();
    }

    public void setClaimStatus(SubmitStatus claimStatus) {
        this.claimStatus = claimStatus;
    }

    public Date getClaimAt() {
        return claimAt;
    }

    public void setClaimAt(Date claimAt) {
        this.claimAt = claimAt;
    }
}