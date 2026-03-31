package com.complaint.model;

import java.sql.Timestamp;

public class ComplaintResponse {
    private int id;
    private int complaintId;
    private int responderId;
    private String responderName;
    private String responderRole;
    private String message;
    private boolean isInternal;
    private Timestamp createdAt;

    public ComplaintResponse() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getComplaintId() { return complaintId; }
    public void setComplaintId(int complaintId) { this.complaintId = complaintId; }

    public int getResponderId() { return responderId; }
    public void setResponderId(int responderId) { this.responderId = responderId; }

    public String getResponderName() { return responderName; }
    public void setResponderName(String responderName) { this.responderName = responderName; }

    public String getResponderRole() { return responderRole; }
    public void setResponderRole(String responderRole) { this.responderRole = responderRole; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isInternal() { return isInternal; }
    public void setInternal(boolean internal) { isInternal = internal; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
