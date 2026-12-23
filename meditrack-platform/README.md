# MediTrack Platform

Wraps the core `MediTrack` domain/manager classes in Spring Boot while preserving `src/Main.java` for CLI grading.

## Local Setup
1. Copy `.env.example` to `.env` (gitignored) and fill in your Supabase Session Pooler URI (port `5432`, `sslmode=require`).
2. Run `mvn package` and start with `mvn spring-boot:run -Dspring-boot.run.profiles=local-dev` (or `prod` once Supabase keys are set).

## Manual Review Before Clinical Go-Live
- **MFA & RBAC:** Confirm public sign-up is disabled, TOTP (`aal2`) is enforced in Supabase Auth, and all 7 roles (`ADMIN`, `RECEPTIONIST`, `NURSE`, `DOCTOR`, `LAB_TECH`, `PHARMACIST`, `CASHIER`) deny unauthorized calls.
- **Backups / PITR:** Free-tier Supabase projects are not sufficient for live hospital recovery; enable automated backups or scheduled `pg_dump` before storing real patient data.
- **Data Residency:** Confirm local healthcare compliance permits storing records in `eu-west-1` or migrate to an in-country/self-hosted PostgreSQL instance.