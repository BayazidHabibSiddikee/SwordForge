# Product architecture and boundaries

## SwordForge Android

A local-first file manager that lets a learner browse a user-selected folder, open a document, read it and write study notes without leaving the app.

First milestone: user-selected folders through Android Storage Access Framework, directory browsing, PDF rendering through Android PdfRenderer, text / Markdown preview and local document-specific notes. Use scoped document URIs; do not scan the entire device.

Future milestones: bookmarks, highlights, reading progress, document search, Office preview/editing, tablet layouts and Google Drive sync. The existing Drive integration must be brought into this repository and verified before being called available.

## SwordHall Control

An operator-only console planned for future shared services used by MechaSim and SwordForge. Planned sections: overview, users, subscriptions, products and plans, AI credits, provider costs, access controls and audit log.

The first console is a sample-data UI prototype. It is not connected to real accounts, billing, AI providers or a database.

## Commercial boundary

MechaSim Core, its existing MCP functionality and SwordForge Core remain free. Future subscriptions are for optional hosted AI and other explicitly paid hosted services. Do not gate local simulation, file browsing or reading behind an AI subscription.

## Future shared platform

A server-side platform service should own stable identity mapping, products, plans, entitlements, billing-state normalization, the append-only credit ledger, provider routing, spend caps and administrator audit events. MechaSim and SwordForge should not each implement a different subscription rule engine.

Security requirements: verify billing webhooks, enforce entitlements on the server, reserve credits atomically, store provider keys server-side, require MFA for production administration, and record all privileged changes.
