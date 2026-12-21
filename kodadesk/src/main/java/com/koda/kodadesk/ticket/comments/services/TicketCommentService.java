package com.koda.kodadesk.ticket.comments.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.ticket.comments.dtos.CreateCommentRequest;
import com.koda.kodadesk.ticket.comments.dtos.TicketCommentResponse;
import com.koda.kodadesk.ticket.comments.models.TicketComment;
import com.koda.kodadesk.ticket.comments.repositories.TicketCommentRepository;
import com.koda.kodadesk.ticket.exceptions.AccessDeniedException;
import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticket.services.TicketQueryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketCommentService {
    private final TicketQueryService ticketQueryService;
    private final TicketCommentRepository commentRepository;

    @Transactional(readOnly = true)
    public List<TicketCommentResponse> findByTicketId(
            long ticketId,
            User currentUser) {
        ticketQueryService.findById(ticketId, currentUser);

        boolean isInternalEmployee = isAdminOrSuperVisor(currentUser);
        List<TicketComment> comments = isInternalEmployee
                ? commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId)
                : commentRepository.findByTicketIdAndIsInternalFalseOrderByCreatedAtAsc(ticketId);

        return comments.stream().map(TicketCommentResponse::from).toList();
    }

    @Transactional
    public TicketCommentResponse create(long ticketId, CreateCommentRequest request, User currentUser) {
        Ticket ticket = ticketQueryService.findById(ticketId, currentUser);

        if (request.isInternal() && !isAdminOrSuperVisor(currentUser)) {
            throw new AccessDeniedException("Only support staff can create internal notes");
        }

        TicketComment comment = new TicketComment(
                ticket,
                currentUser,
                request.content(),
                request.isInternal());

        TicketComment saved = commentRepository.save(comment);
        return TicketCommentResponse.from(saved);
    }

    // *helper
    private boolean isAdminOrSuperVisor(User user) {
        return user.hasRole(RoleCode.AGENT)
                || user.hasRole(RoleCode.SUPERVISOR)
                || user.hasRole(RoleCode.ADMIN);
    }
}
