package com.koda.kodadesk.ticket.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodadesk.auth.repositories.UserRepository;
import com.koda.kodadesk.ticket.histories.repositories.TicketHistoryRepository;
import com.koda.kodadesk.ticket.repositories.TicketRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TicketLifecycleAndSecurityIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private TicketRepository ticketRepository;

  @Autowired
  private TicketHistoryRepository ticketHistoryRepository;

  @Autowired
  private UserRepository userRepository;

  @Test
  @DisplayName("REQUESTER dapat membuat tiket dan auto-route ke support team serta tercatat di history")
  void createTicket_ShouldAutoRouteAndRecordHistory() throws Exception {
    registerUser("req.create", "EMP-9101", "Requester Create", "req.create@koda.local", "PasswordKuat123!");
    String reqToken = loginAndExtractToken("req.create@koda.local", "PasswordKuat123!");

    String response = mockMvc.perform(post("/api/tickets")
        .header("Authorization", "Bearer " + reqToken)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "categoryId": 1,
              "title": "Laptop tidak bisa terhubung ke WiFi",
              "description": "Sejak pagi SSID kantor tidak muncul di perangkat.",
              "ticketType": "INCIDENT",
              "priority": "HIGH"
            }
            """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.ticketNumber").isNotEmpty())
        .andExpect(jsonPath("$.status").value("OPEN"))
        .andExpect(jsonPath("$.version").value(0))
        .andExpect(jsonPath("$.supportTeam.code").value("IT-SUP"))
        .andReturn().getResponse().getContentAsString();

    long ticketId = objectMapper.readTree(response).get("id").asLong();

    assertThat(ticketRepository.findById(ticketId)).isPresent();
    assertThat(ticketHistoryRepository.findByTicketIdOrderByCreatedAtAsc(ticketId))
        .isNotEmpty()
        .anyMatch(h -> "CREATED".equals(h.getAction()));
  }

  @Test
  @DisplayName("RBAC & Ownership: REQUESTER lain ditolak saat melihat tiket milik orang lain")
  void getTicket_ByDifferentRequester_ShouldBeForbiddenOrNotFound() throws Exception {
    registerUser("req.owner", "EMP-9102", "Requester Owner", "req.owner@koda.local", "PasswordKuat123!");
    registerUser("req.other", "EMP-9103", "Requester Other", "req.other@koda.local", "PasswordKuat123!");

    String ownerToken = loginAndExtractToken("req.owner@koda.local", "PasswordKuat123!");
    String otherToken = loginAndExtractToken("req.other@koda.local", "PasswordKuat123!");

    long ticketId = createTicketAsRequester(ownerToken, 1L, "Masalah Printer Lantai 2");

    // Pemilik boleh akses
    mockMvc.perform(get("/api/tickets/" + ticketId)
        .header("Authorization", "Bearer " + ownerToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(ticketId));

    // Requester lain ditolak (sesuaikan isForbidden() atau isNotFound() sesuai
    // kebijakan TicketQueryService kamu)
    mockMvc.perform(get("/api/tickets/" + ticketId)
        .header("Authorization", "Bearer " + otherToken))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("REQUESTER ditolak 403 Forbidden saat mencoba mengirim internal note")
  void addComment_AsInternalByRequester_ShouldReturn403() throws Exception {
    registerUser("req.comment", "EMP-9104", "Requester Comment", "req.comment@koda.local",
        "PasswordKuat123!");
    String reqToken = loginAndExtractToken("req.comment@koda.local", "PasswordKuat123!");

    long ticketId = createTicketAsRequester(reqToken, 1L, "Minta akses VPN");

    mockMvc.perform(post("/api/tickets/" + ticketId + "/comments")
        .header("Authorization", "Bearer " + reqToken)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "content": "Catatan internal yang seharusnya ditolak",
              "isInternal": true
            }
            """))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("SUPERVISOR dapat assign tiket ke AGENT aktif, dan version lama memicu 409 Conflict")
  void assignTicket_ShouldSucceedAndRejectStaleVersionWith409() throws Exception {
    registerUser("req.assign", "EMP-9105", "Requester Assign", "req.assign@koda.local", "PasswordKuat123!");
    String reqToken = loginAndExtractToken("req.assign@koda.local", "PasswordKuat123!");
    long ticketId = createTicketAsRequester(reqToken, 1L, "Monitor berkedip");

    // Gunakan akun seeded dari Flyway R__seed_dev_master_data.sql (sesuaikan
    // password jika berbeda)
    String spvToken = loginAndExtractToken("budi.spv@kodadesk.local", "PasswordKuat123!");

    // Assign pertama dengan version = 0 berhasil (version naik jadi 1)
    mockMvc.perform(patch("/api/tickets/" + ticketId + "/assign")
        .header("Authorization", "Bearer " + spvToken)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "agentUserId": 3,
              "version": 0
            }
            """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("OPEN"))
        .andExpect(jsonPath("$.version").value(1));

    // Assign ulang memakai version lama (0) harus ditolak 409 Conflict
    mockMvc.perform(patch("/api/tickets/" + ticketId + "/assign")
        .header("Authorization", "Bearer " + spvToken)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "agentUserId": 4,
              "version": 0
            }
            """))
        .andExpect(status().isConflict());
  }

  @Test
  @DisplayName("Summary endpoint mengembalikan total dan seluruh status sesuai scope REQUESTER")
  void getSummary_AsRequester_ShouldReturnScopedCounts() throws Exception {
    registerUser("req.summary", "EMP-9106", "Requester Summary", "req.summary@koda.local",
        "PasswordKuat123!");
    String reqToken = loginAndExtractToken("req.summary@koda.local", "PasswordKuat123!");

    createTicketAsRequester(reqToken, 1L, "Tiket Summary 1");
    createTicketAsRequester(reqToken, 1L, "Tiket Summary 2");

    mockMvc.perform(get("/api/tickets/summary")
        .header("Authorization", "Bearer " + reqToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.total").value(2))
        .andExpect(jsonPath("$.OPEN").value(2));
  }

  // ==================== HELPER METHODS ====================

  private long createTicketAsRequester(String token, long categoryId, String title) throws Exception {
    String response = mockMvc.perform(post("/api/tickets")
        .header("Authorization", "Bearer " + token)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "categoryId": %d,
              "title": "%s",
              "description": "Deskripsi pengujian otomatis",
              "ticketType": "INCIDENT",
              "priority": "MEDIUM"
            }
            """.formatted(categoryId, title)))
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString();

    return objectMapper.readTree(response).get("id").asLong();
  }

  private void registerUser(String username, String employeeNumber, String fullName, String email,
      String password)
      throws Exception {
    mockMvc.perform(post("/api/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "username": "%s",
              "employeeNumber": "%s",
              "fullName": "%s",
              "email": "%s",
              "phone": "081234567891",
              "password": "%s"
            }
            """.formatted(username, employeeNumber, fullName, email, password)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.roles[0]").value("REQUESTER"));
  }

  private String loginAndExtractToken(String email, String password) throws Exception {
    String loginResponse = mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "email": "%s",
              "password": "%s"
            }
            """.formatted(email, password)))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    JsonNode json = objectMapper.readTree(loginResponse);
    return json.get("accessToken").asText();
  }
}
