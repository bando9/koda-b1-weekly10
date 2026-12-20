package com.koda.kodadesk.supportteam.services;

import java.util.List;
import java.util.Locale;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodadesk.supportteam.dtos.SupportTeamRequest;
import com.koda.kodadesk.supportteam.dtos.SupportTeamResponse;
import com.koda.kodadesk.supportteam.dtos.UpdateSupportTeamRequest;
import com.koda.kodadesk.supportteam.models.SupportTeam;
import com.koda.kodadesk.supportteam.repositories.SupportTeamRepository;
import com.koda.kodadesk.ticket.exceptions.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SupportTeamService {
    private final SupportTeamRepository supportTeamRepository;

    @Transactional(readOnly = true)
    public List<SupportTeamResponse> findAll(boolean activeOnly) {
        List<SupportTeam> teams = activeOnly
                ? supportTeamRepository.findByIsActiveTrueOrderByNameAsc()
                : supportTeamRepository.findAllByOrderByNameAsc();

        return teams.stream().map(SupportTeamResponse::from).toList();
    }

    public SupportTeamResponse findById(long id) {
        SupportTeam team = getEntity(id);
        return SupportTeamResponse.from(team);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public SupportTeamResponse create(SupportTeamRequest request) {
        String code = request.code().strip().toUpperCase(Locale.ROOT);
        String name = request.name().strip();
        String description = request.description() == null ? null : request.description().strip();

        if (supportTeamRepository.existsByCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("Support team code already exists: " + code);
        }

        if (supportTeamRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("support team name already exists: " + name);
        }

        var newSupportTeam = new SupportTeam(code, name, description);
        SupportTeam saved = supportTeamRepository.save(newSupportTeam);
        return SupportTeamResponse.from(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public SupportTeamResponse update(long id, UpdateSupportTeamRequest request) {
        SupportTeam team = getEntity(id);
        String name = request.name().strip();
        String description = request.description() == null ? null : request.description().strip();

        if (supportTeamRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new IllegalArgumentException("Support team name already exists: " + name);
        }

        team.updateDetails(name, description);
        return SupportTeamResponse.from(team);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public SupportTeamResponse activate(long id) {
        SupportTeam team = getEntity(id);
        team.activate();
        return SupportTeamResponse.from(team);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public SupportTeamResponse deactivate(long id) {
        SupportTeam team = getEntity(id);
        team.deactivate();
        return SupportTeamResponse.from(team);
    }

    // *helper
    public SupportTeam getEntity(long id) {
        return supportTeamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("support team not found with id: " + id));
    }

}
