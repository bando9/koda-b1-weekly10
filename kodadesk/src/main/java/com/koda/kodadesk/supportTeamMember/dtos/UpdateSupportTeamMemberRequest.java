package com.koda.kodadesk.supportteammember.dtos;

import com.koda.kodadesk.supportteammember.enums.TeamMemberRole;

import jakarta.validation.constraints.NotNull;

public record UpdateSupportTeamMemberRequest(
                @NotNull TeamMemberRole memberRole) {

}
