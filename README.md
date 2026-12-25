## Revisi

1. bug assign
2. penambahan scenario
3. integration test menggunakan autowired
4. komentar (comment)
5.

# KodaDesk — IT Helpdesk & Ticket Management System (Weekly 10)

Backend REST API untuk sistem manajemen tiket IT Helpdesk berbasis **Java Spring Boot 3**, **PostgreSQL**, **Flyway**, **Spring Security (JWT + Argon2)**, dan **Spring Data JPA**. Proyek ini merupakan evolusi dari implementasi _in-memory_ (Weekly 9) menuju arsitektur basis data produksi dengan kontrol akses berbasis peran (RBAC), _transaction management_, _optimistic locking_, dan pengujian otomatis berlapis.

## Application Overview

KodaDesk memfasilitasi pelaporan, penugasan, pengerjaan, dan penyelesaian kendala IT dengan pemisahan hak akses yang ketat antara empat peran pengguna: **`REQUESTER`**, **`AGENT`**, **`SUPERVISOR`**, dan **`ADMIN`**.

### Tech Stack

- **Runtime & Framework:** Java 21, Spring Boot 3, Spring Security, Spring Data JPA (Hibernate)
- **Database & Migration:** PostgreSQL, Flyway (`V1`–`V4` + `R__seed_dev_master_data.sql`)
- **Authentication & Security:** JWT Bearer Token, Argon2 Password Hashing, Method-Level Security (`@PreAuthorize`)
- **File Handling & Validation:** Bean Validation, Apache Tika (deteksi MIME aktual), SHA-256 Checksum
- **API Documentation:** OpenAPI 3 / Scalar
- **Testing:** JUnit 5, Mockito, MockMvc, Spring Security Test, `@DataJpaTest`, `@SpringBootTest`

==============

## 2. Business Flow

### Automatic Ticket Routing & Lifecycle

1. **Pembuatan Tiket (`OPEN`):**
   - `REQUESTER` mengirim judul, deskripsi, `categoryId`, `ticketType`, dan `priority`.
   - `requester_id` diambil otomatis dari JWT (bukan dari input client).
   - `support_team` ditentukan otomatis dari `Category` yang dipilih (_automatic routing_).
   - Sistem membuat nomor tiket unik (`TKT-yyyyMMdd-XXXXXX`) dengan status awal `OPEN` dan `assignee` kosong.
2. **Penugasan (`OPEN`):**
   - `SUPERVISOR` (pada tim terkait) atau `ADMIN` melakukan _assign/reassign_ tiket kepada `AGENT` yang aktif dan terdaftar sebagai anggota tim tersebut.
   - Penugasan tidak langsung mengubah status `OPEN`.
3. **Pengerjaan Tiket:**
   - **Start Working:** `AGENT` assignee memulai pengerjaan (`OPEN` / `PENDING` → `IN_PROGRESS`).
   - **Hold:** `AGENT` assignee menahan tiket (`IN_PROGRESS` → `PENDING`), **wajib** menyertakan `pendingReason`.
   - **Continue:** `AGENT` assignee melanjutkan pengerjaan (`PENDING` → `IN_PROGRESS`).
   - **Resolve:** `AGENT` assignee menyelesaikan pekerjaan teknis (`IN_PROGRESS` → `RESOLVED`), **wajib** menyertakan `resolutionSummary` dan sistem mencatat `resolvedAt`.
4. **Konfirmasi & Penutupan:**
   - **Confirm Resolution:** `REQUESTER` pemilik tiket mengonfirmasi penyelesaian (`RESOLVED` → `CLOSED`), sistem mencatat `closedAt`.
   - **Reopen:** `REQUESTER` pemilik tiket dapat membuka kembali tiket jika kendala belum tuntas.
   - **Cancel:** `REQUESTER` dapat membatalkan tiket miliknya saat status `OPEN`, atau oleh `SUPERVISOR` sesuai aturan otorisasi.
5. **Audit Trail:** Setiap perubahan penting otomatis dicatat ke `ticket_histories` (read-only) dalam satu transaksi database.

## 3. Features

- **Authentication & Authorization:** Register, Login, `/api/auth/me`, JWT Bearer Auth, dan standar error `ProblemDetail` dengan `Correlation ID` (`401`, `403`, `404`, `409`, `400`, `422`).
- **Master Data & Support Team Management:** Manajemen `User`, `Role`, `Support Team`, `Support Team Member`, dan `Category` oleh `ADMIN` dengan mekanisme **soft-disable** (`is_active`), tanpa penghapusan fisik (`DELETE`) pada data yang berelasi dengan tiket/riwayat.
- **Ticket Management:** Automatic routing, workflow transitions dengan validasi Domain & Service Layer, serta deteksi data stale menggunakan `@Version` (_Optimistic Locking_ → `409 Conflict`).
- **Comments, Attachments & History:**
  - Public reply & _internal note_ (`is_internal` otomatis disembunyikan dari `REQUESTER`).
  - Secure file upload & download di luar folder _public/static_, penamaan `UUID`, validasi Apache Tika, pembatasan ukuran (`copyBounded`), `Semaphore(4)`, SHA-256, dan _compensation delete_ jika insert DB gagal.
  - Immutable audit trail (`GET /api/tickets/{id}/histories`).
- **Advanced Query, Reporting & Optimization:**
  - Pencarian, filter (`categoryId`, `ticketType`, `priority`, `status`, `supportTeamId`, `assigneeId`, `createdFrom`, `createdTo`, `keyword`), sorting, dan pagination di database (JPQL + `Pageable` + `countQuery`).
  - DTO Projection (`TicketListItemResponse` & `TicketStatusSummaryResponse`) dan `@EntityGraph` untuk mencegah _N+1 query_.
  - Ringkasan jumlah tiket per status (`GET /api/tickets/summary`) sesuai scope RBAC user.
  - Ekspor CSV (`GET /api/tickets/export`) dengan pencegahan _CSV Formula Injection_.

## 4. Project Structure

```text
src/
├── main/
│   ├── java/com/koda/kodadesk/
│   │   ├── auth/                # Login, register, JWT filter & provider
│   │   ├── category/            # Category entity, repo, service, controller
│   │   ├── common/              # GlobalExceptionHandler, ProblemDetail, audit/storage config
│   │   ├── supportteam/         # SupportTeam management
│   │   ├── supportteammember/   # SupportTeamMember management
│   │   ├── ticket/              # Ticket lifecycle, comments, attachments, histories, summary, export
│   │   │   ├── controllers/
│   │   │   ├── dtos/
│   │   │   ├── enums/
│   │   │   ├── models/
│   │   │   ├── repositories/
│   │   │   └── services/
│   │   └── user/                # User & Role management
│   └── resources/
│       ├── db/migration/        # Flyway migrations (V1–V3, R__seed_dev_master_data.sql)
│       ├── application.yml
│       └── application-dev.yml
└── test/
    ├── java/com/koda/kodadesk/  # Unit, @DataJpaTest, MockMvc, Rollback & Concurrency tests
    └── resources/
        └── application-test.yml # Konfigurasi database PostgreSQL testing terpisah
```

# 5. Database Configuration

KodaDesk menggunakan PostgreSQL dengan Flyway dan spring.jpa.hibernate.ddl-auto=validate.

Environment / application-dev.yml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/kodadesk
    username: postgres
    password: <your_password>
  jpa:
    hibernate:
      ddl-auto: validate
  flyway:
    enabled: true

kodadesk:
  storage:
    root-directory: ./storage/uploads
```

# 6. Role & Permission

![ticket-status-lifecycle](images/ticket-status-lifecycle.png)

# 7. How to Run

1. Pastikan PostgreSQL berjalan dan buat database kodadesk serta kodadesk_test (untuk testing).

2. Atur environment variables (atau sesuaikan di application-dev.yml):

```yaml
DB_URL
DB_USERNAME
DB_PASSWORD
JWT_SECRET (format Base64 yang valid)
```

3.  Jalankan aplikasi:

    ```bash
    mvn spring-boot:run -Dspring-boot.run.profiles=dev
    ```

4.  Buka dokumentasi interaktif API (Scalar):
    Akses http://localhost:9099/scalar (sesuaikan port pada konfigurasi), lakukan login di POST /api/auth/login, lalu tempel accessToken ke kolom Bearer Auth.

# 8. How to Test

Automated Test Suite

Pastikan database kodadesk_test tersedia dan sesuai dengan src/test/resources/application-test.yml, lalu jalankan:

contoh:

```bash
mvn test -Dtest=TicketServiceUnitTest#createShouldAutoRouteSupportTeamFromCategoryAndStartOpen
```

# 9. Entity Diagram

![erd-kodadesk](images/erd-kodadesk.png)
