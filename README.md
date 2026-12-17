# 112 Acil Çağrı Merkezi Dispatch Sistemi

Gerçek zamanlı vaka yönetimi, otomatik en yakın ekip yönlendirme ve canlı harita tabanlı rota simülasyonu sunan full-stack acil durum komuta-kontrol uygulaması.

---

## Öne Çıkan Özellikler

- **Akıllı Ekip Atama:** Haversine formülü ile olay yerine en yakın müsait ekibi (Ambulans, Polis, İtfaiye) otomatik belirler; `TransactionSynchronizationManager.afterCommit` ile eşzamanlı atama çakışmalarını önler.
- **Gerçek Zamanlı Harita & Rota Simülasyonu:** OSRM API üzerinden gerçek sürüş rotaları alır (erişim kesintisinde düz-hat fallback desteğiyle) ve WebSocket (STOMP) üzerinden araç hareketlerini, olay yerine varışı, müdahale beklemesini ve üsse dönüşü saniyede bir canlı olarak haritada yayınlar.
- **Canlı Operasyon Paneli:** Yeni ihbar, ekip durumu, tesis doluluk oranı ve rota güncellemeleri tüm açık ekranlara anlık olarak yansır.
- **Rol Tabanlı Güvenlik & JWT:** Spring Security + JWT kimlik doğrulaması (`ADMIN` ve `OPERATOR` rolleri). Detaylı istatistik paneli yalnızca `ADMIN` rolüne açıktır.
- **KVKK Uyumlu Maskeleme:** Arayan kişi adı ve telefon numarası hem sunucu loglarında hem de arayüzde (liste, detay, harita popup, bildirim) maskelenerek gösterilir.
- **Hazır İstanbul Başlangıç Verisi:** İlk çalıştırmada `DataSeeder` otomatik olarak 2 demo kullanıcı, İstanbul genelinde 15 tesis (5 hastane, 5 emniyet müdürlüğü, 5 itfaiye istasyonu) ve 75 ekip oluşturur.

---

## Teknoloji Yığını

### Backend (Maven — `pom.xml`)

| Kütüphane | Versiyon | Amaç |
|-----------|----------|------|
| Spring Boot (`web`, `security`, `websocket`, `data-jpa`, `validation`) | 4.0.5 | REST API, güvenlik, STOMP WebSocket, ORM |
| Java | 25 | Çalışma zamanı |
| `jjwt-api` / `jjwt-impl` / `jjwt-jackson` | 0.12.6 | JWT token üretimi ve doğrulaması |
| PostgreSQL JDBC Driver | Spring Boot yönetir | PostgreSQL / Supabase veritabanı bağlantısı |
| Jackson (`jackson-databind`) | Spring Boot yönetir | JSON serileştirme |

### Frontend (npm — `frontend/package.json`)

| Kütüphane | Versiyon | Amaç |
|-----------|----------|------|
| React & React DOM | 19.2.5 | Kullanıcı arayüzü |
| Leaflet / React Leaflet | 1.9.4 / 5.0.0 | Etkileşimli canlı harita |
| Axios | 1.15.2 | HTTP istemcisi ve JWT interceptor |
| `@stomp/stompjs` | 7.3.0 | Gerçek zamanlı WebSocket STOMP istemcisi |
| `sockjs-client` | 1.6.1 | WebSocket fallback |
| Vite | 8.0.9 | Build aracı ve geliştirme sunucusu |

---

## Kurulum ve Çalıştırma

### Gereksinimler

- Java 25+
- Node.js 18+
- PostgreSQL (yerel veya Supabase)
- Maven (veya proje içindeki `mvnw` / `mvnw.cmd`)

### 1. Ortam Değişkenlerini Ayarlama

Proje kök dizinindeki `.env.example` dosyasını `.env` olarak kopyalayın ve kendi veritabanı / JWT ayarlarınızı girin:

```bash
cp .env.example .env
```

| Değişken | Varsayılan Değer | Açıklama |
|----------|------------------|----------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/dispatch` | PostgreSQL / Supabase JDBC bağlantı adresi |
| `DB_USERNAME` | `postgres` | Veritabanı kullanıcı adı |
| `DB_PASSWORD` | `change_me` | Veritabanı şifresi |
| `JWT_SECRET` | — | En az 256-bit (32+ karakter) JWT imzalama anahtarı |
| `JWT_EXPIRATION` | `86400000` | Token geçerlilik süresi (ms — varsayılan 24 saat) |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | İzin verilen frontend adresleri (virgülle ayrılabilir) |

> `application.properties`, kök dizindeki `.env` dosyasını otomatik olarak okur (`spring.config.import=optional:file:.env[.properties]`). Değerler dilerseniz sistem ortam değişkeni olarak da verilebilir.

### 2. Backend

```bash
./mvnw spring-boot:run
```

Windows için:

```cmd
mvnw.cmd spring-boot:run
```

Backend varsayılan olarak `http://localhost:8080` adresinde çalışır. İlk açılışta veritabanı boşsa `DataSeeder` varsayılan demo hesaplarını oluşturur:
- **Admin:** `admin` / `admin123`
- **Operatör:** `operatör` / `112112`

### 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend varsayılan olarak `http://localhost:5173` adresinde çalışır. Farklı bir backend adresi için `frontend/.env` içinde `VITE_API_URL` ve `VITE_WS_URL` tanımlanabilir.

---

## Proje Yapısı

```text
dispatch/
├── src/main/java/com/merkez112/dispatch/
│   ├── DispatchApplication.java
│   ├── DataSeeder.java
│   ├── config/
│   │   ├── ApplicationConfig.java
│   │   ├── SecurityConfig.java
│   │   ├── JwtAuthenticationFilter.java
│   │   └── WebSocketConfig.java
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── DispatchController.java
│   │   ├── TeamController.java
│   │   ├── FacilityController.java
│   │   └── ReportController.java
│   ├── service/
│   │   ├── DispatchService.java
│   │   ├── AuthService.java
│   │   ├── JwtService.java
│   │   ├── MapService.java
│   │   ├── RouteSimulationService.java
│   │   ├── FacilityService.java
│   │   └── ReportService.java
│   ├── entity/
│   │   ├── Incident.java
│   │   ├── Dispatch.java
│   │   ├── Team.java
│   │   ├── Facility.java
│   │   ├── Location.java
│   │   └── User.java
│   ├── repository/
│   ├── dto/
│   ├── enums/
│   ├── util/
│   │   └── KvkkMaskUtils.java
│   └── exception/
│       └── GlobalExceptionHandler.java
├── src/main/resources/
│   └── application.properties
├── frontend/
│   ├── src/
│   │   ├── api/
│   │   │   ├── apiClient.js
│   │   │   └── websocket.js
│   │   ├── pages/
│   │   │   ├── Login.jsx
│   │   │   └── Dashboard.jsx
│   │   ├── components/
│   │   │   ├── LiveMap.jsx
│   │   │   ├── IncidentList.jsx
│   │   │   ├── IncidentDetail.jsx
│   │   │   ├── TeamList.jsx
│   │   │   ├── FacilityList.jsx
│   │   │   ├── CreateIncidentModal.jsx
│   │   │   └── StatsPanel.jsx
│   │   └── utils/
│   │       └── kvkkMask.js
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
├── .env.example
└── pom.xml
```

---

## API Endpointleri

### Kimlik Doğrulama

| Yöntem | Endpoint | Açıklama |
|--------|----------|----------|
| POST | `/api/v1/auth/login` | Giriş — JWT token döner |

### Vaka Yönetimi

| Yöntem | Endpoint | Açıklama |
|--------|----------|----------|
| GET | `/api/v1/dispatch/incidents` | Tüm vakaları listele |
| GET | `/api/v1/dispatch/incidents/status/{status}` | Duruma göre filtrele |
| GET | `/api/v1/dispatch/incident/{incidentId}` | Vakaya ait yönlendirme kaydını getir |
| POST | `/api/v1/dispatch/incident` | Yeni vaka oluştur |
| POST | `/api/v1/dispatch/assign/{incidentId}` | En yakın ekibi otomatik ata |
| PATCH | `/api/v1/dispatch/complete/{dispatchId}` | Yönlendirmeyi tamamla |

### Ekip Yönetimi

| Yöntem | Endpoint | Açıklama |
|--------|----------|----------|
| GET | `/api/v1/teams` | Tüm ekipleri listele |
| PATCH | `/api/v1/teams/{id}/status` | Ekip durumunu güncelle |

### Tesis Yönetimi

| Yöntem | Endpoint | Açıklama |
|--------|----------|----------|
| GET | `/api/v1/facilities` | Tüm tesisleri listele |
| PATCH | `/api/v1/facilities/{id}/occupancy` | Doluluk oranını güncelle |

### Raporlar

| Yöntem | Endpoint | Erişim | Açıklama |
|--------|----------|--------|----------|
| GET | `/api/v1/reports/summary` | Giriş yapmış kullanıcı | Üst bar özet istatistikleri |
| GET | `/api/v1/reports/stats` | `ADMIN` | Detaylı analiz ve dağılımlar |

---

## WebSocket Kanalları

STOMP üzerinden (`/ws` endpoint):

| Kanal | Açıklama |
|-------|----------|
| `/topic/incidents` | Vaka güncellemeleri |
| `/topic/teams` | Ekip konum ve durum güncellemeleri |
| `/topic/dispatch` | Atama bildirimleri |
| `/topic/facilities` | Tesis doluluk güncellemeleri |
| `/topic/routes` | Rota simülasyonu adımları |

---

## Ekip

- İsmail Bayram ([@ismailbayram32](https://github.com/ismailbayram32))
- Emir Özkılıç ([@EmirOzkilic](https://github.com/EmirOzkilic))
- Ahmet Efe Karahan ([@Ahmetefekr](https://github.com/Ahmetefekr))
- Yiğit Aytürk
- Yunus Emre Arıslan
