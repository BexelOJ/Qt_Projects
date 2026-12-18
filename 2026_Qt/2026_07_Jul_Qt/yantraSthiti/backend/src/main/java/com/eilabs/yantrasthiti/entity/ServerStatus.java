
package com.eilabs.yantrasthiti.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "server_status")
public class ServerStatus {

    @Id
    @Column(name = "server_id")
    private Long serverId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "server_id")
    private Server server;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "Unknown";

    @Column(name = "status_message")
    private String statusMessage;

    @Column(name = "updated_at", nullable = false,
            insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    public ServerStatus() {}

    public Long getServerId() { return serverId; }
    public Server getServer() { return server; }
    public void setServer(Server server) { this.server = server; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getStatusMessage() { return statusMessage; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}

