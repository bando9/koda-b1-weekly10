package com.koda.kodadesk.supportteammember.services;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.auth.repositories.UserRepository;
import com.koda.kodadesk.supportteam.models.SupportTeam;
import com.koda.kodadesk.supportteam.services.SupportTeamService;
import com.koda.kodadesk.supportteammember.dtos.AddTeamMemberRequest;
import com.koda.kodadesk.supportteammember.dtos.SupportTeamMemberResponse;
import com.koda.kodadesk.supportteammember.dtos.UpdateSupportTeamMemberRequest;
import com.koda.kodadesk.supportteammember.models.SupportTeamMember;
import com.koda.kodadesk.supportteammember.repositories.SupportTeamMemberRepository;
import com.koda.kodadesk.ticket.exceptions.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupportTeamMemberService {
    private final SupportTeamMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final SupportTeamService supportTeamService;

    @Transactional(readOnly = true)
    public List<SupportTeamMemberResponse> findByTeam(long supportTeamId, boolean activeOnly) {
        supportTeamService.getEntity(supportTeamId);

        List<SupportTeamMember> members = activeOnly
                ? memberRepository.findBySupportTeamIdAndIsActiveTrue(supportTeamId)
                : memberRepository.findBySupportTeamId(supportTeamId);

        return members.stream().map(SupportTeamMemberResponse::from).toList();
    };

    @Transactional(readOnly = true)
    public SupportTeamMemberResponse findById(long id) {
        return SupportTeamMemberResponse.from(getEntity(id));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public SupportTeamMemberResponse addMember(AddTeamMemberRequest request) {
        log.info("masuk?");
        SupportTeam team = supportTeamService.getEntity(request.supportTeamId());
        User user = userRepository.findByIdAndIsActiveTrue(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("Active user not found with ID: " + request.userId()));

        if (memberRepository.existsBySupportTeamIdAndUserId(
                team.getId(), user.getId())) {
            throw new IllegalArgumentException("user is already a member of support team");
        }
        SupportTeamMember saved = memberRepository.save(new SupportTeamMember(team, user, request.memberRole()));
        return SupportTeamMemberResponse.from(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public SupportTeamMemberResponse updateRole(long id, UpdateSupportTeamMemberRequest request) {
        SupportTeamMember member = getEntity(id);
        member.changeMemberRole(request.memberRole());
        return SupportTeamMemberResponse.from(member);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public SupportTeamMemberResponse activate(long id) {
        SupportTeamMember member = getEntity(id);
        member.activate();
        return SupportTeamMemberResponse.from(member);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public SupportTeamMemberResponse deactivate(long id) {
        SupportTeamMember member = getEntity(id);
        member.deactivate();
        return SupportTeamMemberResponse.from(member);
    }

    // *Helper
    public SupportTeamMember getEntity(long id) {
        return memberRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Support Team member not found with ID: " + id));
    }

}
