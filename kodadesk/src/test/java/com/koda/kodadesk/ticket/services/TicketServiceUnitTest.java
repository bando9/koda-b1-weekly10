package com.koda.kodadesk.ticket.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.auth.repositories.UserRepository;
import com.koda.kodadesk.category.models.Category;
import com.koda.kodadesk.category.repositories.CategoryRepository;
import com.koda.kodadesk.supportteam.models.SupportTeam;
import com.koda.kodadesk.supportteammember.enums.TeamMemberRole;
import com.koda.kodadesk.supportteammember.repositories.SupportTeamMemberRepository;
import com.koda.kodadesk.ticket.dtos.AssignTicketRequest;
import com.koda.kodadesk.ticket.dtos.CreateTicketRequest;
import com.koda.kodadesk.ticket.dtos.HoldTicketRequest;
import com.koda.kodadesk.ticket.dtos.TicketActionRequest;
import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.enums.TicketType;
import com.koda.kodadesk.ticket.exceptions.InvalidTicketRequestException;
import com.koda.kodadesk.ticket.histories.models.TicketHistory;
import com.koda.kodadesk.ticket.histories.repositories.TicketHistoryRepository;
import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticket.repositories.TicketRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class TicketServiceUnitTest {
        @Mock
        private TicketRepository ticketRepository;
        @Mock
        private CategoryRepository categoryRepository;
        @Mock
        private SupportTeamMemberRepository supportTeamMemberRepository;
        @Mock
        private UserRepository userRepository;
        @Mock
        private TicketHistoryRepository ticketHistoryRepository;

        @InjectMocks
        private TicketService ticketService;

        private User requester;
        private User supervisor;
        private User agent;
        private SupportTeam teamA;
        private Category categoryTeamA;

        @BeforeEach
        void setUp() {
                teamA = mock(SupportTeam.class);
                when(teamA.getId()).thenReturn(1L);
                when(teamA.isActive()).thenReturn(true);

                categoryTeamA = mock(Category.class);
                when(categoryTeamA.getId()).thenReturn(10L);
                when(categoryTeamA.isActive()).thenReturn(true);
                when(categoryTeamA.getSupportTeam()).thenReturn(teamA);

                requester = mock(User.class);
                when(requester.getId()).thenReturn(100L);
                when(requester.getIsActive()).thenReturn(true);

                supervisor = mock(User.class);
                when(supervisor.getId()).thenReturn(200L);
                when(supervisor.hasRole(RoleCode.SUPERVISOR)).thenReturn(true);

                agent = mock(User.class);
                when(agent.getId()).thenReturn(300L);
                when(agent.getIsActive()).thenReturn(true);

                when(teamA.getCode()).thenReturn("TEAM_A");
                when(teamA.getName()).thenReturn("Support Team A");
                when(categoryTeamA.getCode()).thenReturn("PRINTER");
        }

        @Test
        void createShouldAutoRouteSupportTeamFromCategoryAndStartOpen() {
                CreateTicketRequest request = new CreateTicketRequest(
                                3L, "Printer Rusak", "Lampu merah berkedip", TicketType.INCIDENT, TicketPriority.HIGH);

                when(categoryRepository.findWithSupportTeamById(3L)).thenReturn(Optional.of(categoryTeamA));
                when(ticketRepository.saveAndFlush(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

                Ticket result = ticketService.create(request, requester);

                assertEquals(TicketStatus.OPEN, result.getStatus());
                assertEquals(teamA, result.getSupportTeam());
                assertNull(result.getAssignee());
                assertNotNull(result.getTicketNumber());
                verify(ticketHistoryRepository, times(1)).save(any(TicketHistory.class));
        }

        @Test
        void assignShouldFailWhenAgentIsNotActiveMemberOfTicketTeam() {
                Ticket ticket = new Ticket(
                                "TKT-20261222-000001",
                                requester,
                                categoryTeamA,
                                "Printer",
                                "Desc",
                                TicketType.INCIDENT,
                                TicketPriority.MEDIUM);

                when(ticketRepository.findWithDetailsById(1L)).thenReturn(Optional.of(ticket));
                when(supportTeamMemberRepository
                                .existsBySupportTeamIdAndUserIdAndMemberRoleAndIsActiveTrue(1L, 200L,
                                                TeamMemberRole.SUPERVISOR))
                                .thenReturn(true);
                when(userRepository.findById(300L)).thenReturn(Optional.of(agent));
                when(supportTeamMemberRepository
                                .findBySupportTeamIdAndUserIdAndIsActiveTrue(1L, 300L))
                                .thenReturn(Optional.empty());

                AssignTicketRequest request = new AssignTicketRequest(300L, 0L);

                assertThrows(InvalidTicketRequestException.class,
                                () -> ticketService.assign(
                                                1L,
                                                request.agentUserId(),
                                                request.version(),
                                                supervisor));
        }

        @Test
        void startWorkingShouldThrowWhenTicketIsNotInOpenOrPendingState() {
                Ticket ticket = new Ticket(
                                "TKT-20261222-000001",
                                requester,
                                categoryTeamA,
                                "Printer",
                                "Desc",
                                TicketType.INCIDENT,
                                TicketPriority.MEDIUM);
                ticket.assignTo(agent);
                ticket.startWorking(); // status -> IN_PROGRESS

                when(ticketRepository.findWithDetailsById(2L)).thenReturn(Optional.of(ticket));

                TicketActionRequest request = new TicketActionRequest(ticket.getVersion());

                assertThrows(IllegalStateException.class,
                                () -> ticketService.startWorking(
                                                2L,
                                                request.version(),
                                                agent));
        }

        @Test
        void holdShouldFailWhenPendingReasonIsBlank() {
                HoldTicketRequest request = new HoldTicketRequest(1L, "   ");
                assertThrows(InvalidTicketRequestException.class,
                                () -> ticketService.hold(
                                                1L,
                                                request.reason(),
                                                request.version(),
                                                agent));

        }
}