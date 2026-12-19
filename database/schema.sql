-- =====================================================================
-- Google Ads Campaign Insights Dashboard - MySQL Schema
-- Database: google_ads_dashboard
-- =====================================================================

CREATE DATABASE IF NOT EXISTS google_ads_dashboard
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE google_ads_dashboard;

-- TABLE 1: users
CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(190) NOT NULL,
  password VARCHAR(255) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- TABLE 2: google_accounts
CREATE TABLE IF NOT EXISTS google_accounts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  customer_id VARCHAR(32) NOT NULL,
  account_name VARCHAR(150) NOT NULL,
  encrypted_refresh_token TEXT NULL,
  connection_status VARCHAR(32) NOT NULL,
  connected_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_google_accounts_user_customer UNIQUE (user_id, customer_id),
  CONSTRAINT fk_google_accounts_user FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_google_accounts_user_id ON google_accounts (user_id);
CREATE INDEX idx_google_accounts_status ON google_accounts (connection_status);

-- TABLE 3: campaigns
CREATE TABLE IF NOT EXISTS campaigns (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  google_campaign_id VARCHAR(64) NOT NULL,
  google_account_id BIGINT NOT NULL,
  campaign_name VARCHAR(200) NOT NULL,
  campaign_type VARCHAR(64) NOT NULL,
  campaign_status VARCHAR(32) NOT NULL,
  daily_budget DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uk_campaigns_account_google_id UNIQUE (google_account_id, google_campaign_id),
  CONSTRAINT fk_campaigns_account FOREIGN KEY (google_account_id)
    REFERENCES google_accounts (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_campaigns_account_id ON campaigns (google_account_id);
CREATE INDEX idx_campaigns_status ON campaigns (campaign_status);

-- TABLE 4: campaign_metrics
CREATE TABLE IF NOT EXISTS campaign_metrics (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  campaign_id BIGINT NOT NULL,
  report_date DATE NOT NULL,
  impressions BIGINT NOT NULL DEFAULT 0,
  clicks BIGINT NOT NULL DEFAULT 0,
  conversions DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
  cost DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  conversion_value DECIMAL(15, 2) NULL,
  CONSTRAINT uk_campaign_metrics_campaign_date UNIQUE (campaign_id, report_date),
  CONSTRAINT fk_campaign_metrics_campaign FOREIGN KEY (campaign_id)
    REFERENCES campaigns (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_campaign_metrics_report_date ON campaign_metrics (report_date);
CREATE INDEX idx_campaign_metrics_campaign_date ON campaign_metrics (campaign_id, report_date);

-- TABLE 5: sync_history
CREATE TABLE IF NOT EXISTS sync_history (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  google_account_id BIGINT NOT NULL,
  sync_started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  sync_completed_at TIMESTAMP NULL,
  sync_status VARCHAR(32) NOT NULL,
  error_message TEXT NULL,
  CONSTRAINT fk_sync_history_account FOREIGN KEY (google_account_id)
    REFERENCES google_accounts (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_sync_history_account_started ON sync_history (google_account_id, sync_started_at DESC);
