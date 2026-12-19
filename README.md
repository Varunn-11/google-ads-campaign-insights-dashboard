# Google Ads Campaign Insights Dashboard

A full-stack advertising analytics web application built with **React.js + Vite + Bootstrap + Recharts + Axios + React Router**, **Java 17 + Spring Boot + Spring Security (JWT) + Spring Data JPA (Hibernate)**, **MySQL**, and the **official Google Ads API Java SDK**.

---

## System Architecture

```
React.js Frontend (Vite + Bootstrap + Recharts + Axios)
        │  REST/JSON + Bearer JWT
        ▼
Java Spring Boot Backend (Spring Security + Controllers + Services)
        ├── AnalyticsService (BigDecimal KPIs from aggregate totals)
        ├── CampaignDataProvider Interface
        │     ├── DemoCampaignDataProvider (6 campaigns, 35 days in MySQL)
        │     └── GoogleAdsCampaignDataProvider (Live OAuth 2.0 + GAQL)
        ▼
MySQL Database (`google_ads_dashboard`)
```

---

## Prerequisites

- **Java 17+** & **Maven 3.9+**
- **MySQL 8.0+**
- **Node.js 20+** & **npm**
- *(Optional for Live Mode)* Google Cloud OAuth 2.0 Client ID/Secret and an approved Google Ads Developer Token

---

## 1. MySQL Database Setup

1. Start your local MySQL server.
2. Execute the schema script to create the `google_ads_dashboard` database and all 5 tables (`users`, `google_accounts`, `campaigns`, `campaign_metrics`, `sync_history`):

```bash
mysql -u root -p < database/schema.sql
```

---

## 2. Environment Configuration

Copy `.env.example` to `.env` in your environment or export the variables before starting Spring Boot:

```bash
cp .env.example .env
```

Required variables for local development:
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`
- `JWT_SECRET` (recommended: `openssl rand -base64 32`)
- `ENCRYPTION_KEY` (32-byte Base64 AES-256 key for encrypting OAuth refresh tokens at rest)

Optional variables for **Live Google Ads API Mode**:
- `GOOGLE_ADS_CLIENT_ID`
- `GOOGLE_ADS_CLIENT_SECRET`
- `GOOGLE_ADS_DEVELOPER_TOKEN`
- `GOOGLE_ADS_LOGIN_CUSTOMER_ID` (required if accessing a client account through an MCC manager account)
- `GOOGLE_OAUTH_REDIRECT_URI` (default: `http://localhost:8080/api/google-ads/callback`)

---

## 3. Running the Spring Boot Backend

```bash
cd backend
mvn clean test
mvn spring-boot:run
```

The REST API starts on `http://localhost:8080`.

---

## 4. Running the React Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend runs on `http://localhost:5173` and proxies `/api` requests to `http://localhost:8080` (or uses `VITE_API_BASE_URL`).

---

## 5. Demo Mode vs Live Mode

- **Demo Mode (Default on Registration):** Registering a new user automatically provisions a `DEMO_ACTIVE` account (`DEMO-842-1904`) in MySQL with 6 realistic campaigns and 35 days of daily metrics via `DemoCampaignDataProvider`. All demo views are explicitly labeled **DEMO DATA**.
- **Live Mode (Google Ads API):** Navigate to **Google Ads Accounts**, enter your 10-digit Customer ID, and click **Connect Google Ads** to complete the OAuth 2.0 consent flow. The backend exchanges the authorization code, encrypts the refresh token with AES-256-GCM, executes GAQL queries via `GoogleAdsClientService`, converts micros to standard currency units, and stores synchronized metrics in MySQL.

---

## 6. Testing with Postman & JUnit 5

- Import `postman/Google_Ads_Dashboard.postman_collection.json` into Postman.
- Run `POST /api/auth/register` or `POST /api/auth/login`, copy the returned `token` into the `jwtToken` collection variable, and test all Dashboard, Campaign, Google Ads, and Report endpoints.
- Run backend unit tests with `mvn test` inside `backend/`.
