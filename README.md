# KodaDesk — Helpdesk Management System API

## Application Overview

**KodaDesk** adalah aplikasi backend RESTful API berbasis **Java Spring Boot** untuk mengelola sistem Helpdesk & Ticketing. Aplikasi ini dirancang untuk menangani pencatatan laporan kendala pengguna (tickets), pengelolaan kategori permasalahan (categories), serta pengunggahan dan pengunduhan dokumen pendukung (attachments) secara aman.

Pada tahap ini, aplikasi menggunakan mekanisme penyimpanan **In-Memory Repository** yang thread-safe (`ConcurrentHashMap` / `ConcurrentSkipListMap`) dengan arsitektur berlapis (layered architecture) yang bersih, sehingga siap untuk diintegrasikan dengan relational database pada tahap pengembangan berikutnya tanpa mengubah kontrak API maupun business logic.

## Key Features

### 1. Ticket & Category Management

- **CRUD Operations:** Pengelolaan penuh data `Ticket` dan `Category` dengan HTTP status code standar (`200 OK`, `201 Created` dengan header `Location`, `204 No Content`, `400 Bad Request`, `404 Not Found`, `409 Conflict`, `422 Unprocessable Entity`).
- **Domain Rules & Validation:**
  - Otomatisasi penomoran laporan tiket yang unik dan status awal `OPEN`.
  - Klasifikasi prioritas tiket (`LOW`, `MEDIUM`, `HIGH`, `CRITICAL`).
  - Pemisahan _Bean Validation_ (`@Valid` pada DTO) dan _Business Validation_ (pencegahan duplikasi kategori, proteksi penghapusan kategori yang masih direferensikan tiket, serta larangan membuka kembali tiket berstatus `CLOSED`).
- **Consistent Error Handling:** Penanganan seluruh error secara terpusat melalui `@RestControllerAdvice` dengan struktur JSON `ErrorResponse` yang seragam.

### 2. Data Processing (Search, Filter, Sort & Pagination)

- Pemrosesan data tiket menggunakan **Java Stream API**.
- Pencarian berdasarkan kata kunci (_keyword_) serta penyaringan (_filtering_) dinamis berdasarkan **Category**, **Priority**, dan **Status**.
- Pengurutan (_sorting_) dinamis (`asc`/`desc`) dan pembagian halaman (_pagination_) dengan validasi batas ukuran halaman.

### 3. Secure File Upload & Download

- Mendukung `multipart/form-data` untuk melampirkan dokumen pendukung pada tiket.
- **Multi-Layer File Validation:** Menggunakan **Apache Tika** untuk memeriksa _file signature_ (_magic bytes_) dan struktur konten file yang sebenarnya, sehingga file berbahaya yang hanya diubah ekstensinya (_extension spoofing_) otomatis ditolak.
- **Storage Security:** Penyimpanan file di direktori eksternal (terpisah dari _public/static resources_) menggunakan _server-generated filename_ (`UUID`) serta validasi pencegahan serangan **Path Traversal**.
- Pengunduhan file melalui _identifier_ terkelola dengan header `Content-Disposition` dan `X-Content-Type-Options: nosniff`.

### 4. Middleware, API Security & Observability

- **Servlet Filter:** Penyuntikan HTTP Security Headers (`X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`) dan manajemen **Correlation ID** menggunakan SLF4J **MDC** (_Mapped Diagnostic Context_).
- **HandlerInterceptor:** Pencatatan audit akses HTTP request/response tanpa mengekspos data sensitif.
- **Spring AOP:** Pemantauan waktu eksekusi (_execution time_) method pada layer `Service`.
- **Environment-Based CORS:** Konfigurasi Global CORS berbasis profile (`dev` dan `prod`) menggunakan `@ConfigurationProperties`.
- **Actuator & OpenAPI:** Monitoring kesehatan aplikasi via Spring Boot Actuator (`/actuator/health`, `/actuator/metrics`) dan dokumentasi interaktif menggunakan Scalar UI.

## Tech Stack

- **Language:** Java 25
- **Framework:** Spring Boot 4.x (Web, Validation, AOP, Actuator)
- **Build Tool:** Maven
- **File Inspection:** Apache Tika
- **API Documentation:** SpringDoc OpenAPI (Scalar UI)
- **Testing:** JUnit 5, Mockito, Spring MockMvc

## Project Structure

```text
kodadesk/
├── .mvn/
├── .vscode/
├── src/
│   ├── main/
│   │   ├── java/com/koda/kodadesk/
│   │   │   ├── category/                # Domain Category (Controller, Service, Repository, DTO, Model)
│   │   │   ├── common/
│   │   │   │   ├── aspect/              # Spring AOP untuk monitoring execution time
│   │   │   │   ├── filter/              # Servlet Filters (Security Headers & Correlation ID)
│   │   │   │   └── interceptor/         # HandlerInterceptor untuk request logging
│   │   │   ├── config/                  # Konfigurasi aplikasi (WebMvc, CORS, OpenAPI)
│   │   │   ├── exception/               # Global Exception Handling & Custom Exceptions
│   │   │   ├── storage/
│   │   │   │   ├── config/              # Konfigurasi penyimpanan & validasi file
│   │   │   │   ├── exceptions/          # Custom Exceptions khusus file storage
│   │   │   │   ├── health/              # Custom Health Indicator untuk storage
│   │   │   │   ├── models/              # Model metadata file attachment
│   │   │   │   └── services/            # Service upload, download, & validasi Apache Tika
│   │   │   ├── ticket/                  # Domain Ticket (Controller, Service, Repository, DTO, Model)
│   │   │   └── KodadeskApplication.java # Main entry point aplikasi Spring Boot
│   │   └── resources/                   # application.yml, application-dev.yml, application-prod.yml, logback
│   └── test/
│       └── java/com/koda/kodadesk/      # Unit Tests & Controller Tests (JUnit 5, Mockito, MockMvc)
├── storage/
│   └── tickets/                         # Direktori eksternal penyimpanan file attachment
├── target/                              # Hasil build Maven
├── .gitattributes
├── .gitignore
├── HELP.md
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Configuration

Aplikasi menggunakan externalized configuration dengan dukungan Spring Profiles (dev dan prod). Tidak diperlukan konfigurasi database eksternal untuk menjalankan aplikasi ini.

## Environment Profiles

- dev (Default): Mengaktifkan kategori bawaan (data seeding), mengizinkan origin frontend lokal (http://localhost:5173), dan menampilkan detail health check.

- prod: Membatasi origin CORS secara ketat dan menonaktifkan data seeding otomatis.

## Key Application Properties (application.yml / application-dev.yml)

```yml
spring:
  profiles:
    active: dev
  servlet:
    multipart:
      max-file-size: 5MB
      max-request-size: 10MB

kodadesk:
  ticket:
    max-page-size: 50
  storage:
    upload-dir: ./uploads/tickets
    allowed-mime-types:
      - application/pdf
      - image/png
      - image/jpeg
  cors:
    allowed-origins:
      - http://localhost:5173

management:
  endpoints:
    web:
      exposure:
        include: health,metrics,info
```

## How to Run

Prerequisites

- JDK 21 atau lebih baru
- Maven 3.9+ (atau gunakan Maven Wrapper ./mvnw yang tersedia di proyek)

### 1. Clone Repository

```Bash
git clone https://github.com/bando9/koda-b1-weekly9
cd kodadesk
```

### 2. Run Automated Tests

Jalankan seluruh unit test dan controller test sebelum menjalankan aplikasi:

```Bash
./mvnw clean test
```

### 3. Run Application

Jalankan aplikasi menggunakan Spring Boot Maven Plugin (default profile dev):

```Bash
./mvnw spring-boot:run
```

Untuk menjalankan dengan profile tertentu (misalnya prod):

```Bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

Aplikasi akan berjalan secara default di http://localhost:9099.

API Documentation & Testing
Interactive API Docs (Scalar UI)
Setelah aplikasi berjalan, buka dokumentasi interaktif melalui browser:

Scalar UI: http://localhost:9099/api

OpenAPI JSON Spec: http://localhost:8080/v3/api-docs

Health Check & Metrics (Actuator)
Health Check: GET http://localhost:8080/actuator/health

Application Metrics: GET http://localhost:8080/actuator/metrics

### Main Endpoints Overview

| Method   | Endpoint                                                | Description                                                        |
| :------- | :------------------------------------------------------ | :----------------------------------------------------------------- |
| `POST`   | `/api/categories`                                       | Membuat kategori baru                                              |
| `GET`    | `/api/categories`                                       | Mengambil semua daftar kategori                                    |
| `GET`    | `/api/categories/{id}`                                  | Mengambil detail kategori berdasarkan ID                           |
| `PUT`    | `/api/categories/{id}`                                  | Memperbarui data kategori                                          |
| `DELETE` | `/api/categories/{id}`                                  | Menghapus kategori (jika tidak digunakan tiket)                    |
| `POST`   | `/api/tickets`                                          | Membuat tiket helpdesk baru (status: OPEN)                         |
| `GET`    | `/api/tickets`                                          | Pencarian, filter (category, priority, status), sort, & pagination |
| `GET`    | `/api/tickets/{id}`                                     | Mengambil detail tiket berdasarkan ID                              |
| `PUT`    | `/api/tickets/{id}`                                     | Memperbarui data atau status tiket                                 |
| `DELETE` | `/api/tickets/{id}`                                     | Menghapus tiket                                                    |
| `POST`   | `/api/tickets/{id}/attachments`                         | Mengunggah file lampiran tiket (multipart/form-data)               |
| `GET`    | `/api/tickets/{id}/attachments/{attachmentId}/download` | Mengunduh file lampiran berdasarkan ID                             |
