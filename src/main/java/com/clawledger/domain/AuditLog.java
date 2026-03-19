package com.clawledger.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "audit_logs")
public class AuditLog extends AuditableEntity {
    @Column(name = "actor_user_id")
    private UUID actorUserId;
    @Column(name = "actor_type", nullable = false)
    private String actorType;
    @Column(name = "resource_type", nullable = false)
    private String resourceType;
    @Column(name = "resource_id", nullable = false)
    private UUID resourceId;
    @Column(nullable = false)
    private String action;
    @Column(name = "before_json", columnDefinition = "TEXT")
    private String beforeJson;
    @Column(name = "after_json", columnDefinition = "TEXT")
    private String afterJson;
    @Column(name = "request_id")
    private String requestId;
    @Column(name = "source_ip")
    private String sourceIp;

    public UUID getActorUserId() { return actorUserId; }
    public void setActorUserId(UUID actorUserId) { this.actorUserId = actorUserId; }
    public String getActorType() { return actorType; }
    public void setActorType(String actorType) { this.actorType = actorType; }
    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }
    public UUID getResourceId() { return resourceId; }
    public void setResourceId(UUID resourceId) { this.resourceId = resourceId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getBeforeJson() { return beforeJson; }
    public void setBeforeJson(String beforeJson) { this.beforeJson = beforeJson; }
    public String getAfterJson() { return afterJson; }
    public void setAfterJson(String afterJson) { this.afterJson = afterJson; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getSourceIp() { return sourceIp; }
    public void setSourceIp(String sourceIp) { this.sourceIp = sourceIp; }
}
