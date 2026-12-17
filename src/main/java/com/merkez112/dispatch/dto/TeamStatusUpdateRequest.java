package com.merkez112.dispatch.dto;

import com.merkez112.dispatch.enums.TeamStatus;

public class TeamStatusUpdateRequest {
    private TeamStatus status;

    public TeamStatus getStatus() { return status; }
    public void setStatus(TeamStatus status) { this.status = status; }
}
