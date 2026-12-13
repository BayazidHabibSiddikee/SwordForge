# Shared platform service contract

Documentation only: this milestone does not implement a production backend.

Core entities: User, Product, Plan, Subscription, Entitlement, CreditAccount, UsageEvent, ProviderUsage and AuditEvent.

Every entitlement check identifies a product and feature. A person may have optional AI access in one product while keeping free core access in both.

Example feature keys:
- mechasim.core
- mechasim.mcp
- mechasim.ai.report
- mechasim.ai.presentation
- swordforge.core
- swordforge.ai.study_assistant

Future API direction:
- GET /v1/me
- GET /v1/entitlements
- GET /v1/usage
- POST /v1/ai/jobs
- GET /v1/ai/jobs/{jobId}
- POST /v1/billing/checkout
- POST /v1/webhooks/{provider}
- GET /v1/admin/overview

Production requires authentication, server-side authorization, validation, rate limits, idempotency, database migrations and an append-only audit trail. Do not expose admin endpoints to ordinary product clients.
