# FlowDesk
### Work Order and Cash Management System
**Runtime Dynamics**  
*Cristopher Lanchimba · Cristopher Guañuna · Julián Jaramillo*

---

## 1. Project Information
- **Software name:** FlowDesk – Work Order and Cash Management System for Small Businesses (v1.0.2).
- **Development company:** Runtime Dynamics.
- **Development team:** Cristopher Lanchimba, Cristopher Guañuna, and Julián Jaramillo.
- **Academic context:** ESPE, Object-Oriented Programming, NRC 36862, Professor Edison Lascano PhD.
- **Case study:** Imprenta Tumbaco, a print shop that manages custom orders, deliveries, payments, quotations, and cash movements.

## 2. Problem Statement
At the print shop, orders, quotations, deliveries, income, and expenses are not well organized. This makes it hard to track jobs, check unpaid balances, validate how much cash is available, and find information quickly.

**FlowDesk** keeps customers, categories, products and services, work orders, payments, cash movements, quotations, and reports in one desktop system so that each operation is easier to track and control.

## 3. Product Overview and Conditions
FlowDesk is a Java 21 + Swing desktop application backed by **MongoDB Atlas** (with an in-memory fallback when the database is unavailable) and **OpenPDF 2.0.3** for PDF documents. The interface is in Spanish and follows an MVC-style structure (`view`, `controller`, `dao`, `model`, `utils`).

- **Customers:** CRUD and search by ID, name, identification number, or phone; Ecuadorian cédula (10 digits) and RUC (13 digits) validation; unique identification number; protected *Consumidor Final* customer; deletion blocked for customers with pending-debt orders; directory preview and PDF export.
- **Categories and Catalog:** categories with unique names and five seeded Imprenta Tumbaco categories; products, services, and custom items with type filtering, 19 seeded items, positive prices, and catalog preview/PDF export. Reference price changes do not modify prices saved in existing orders.
- **Work Orders:** unique WO codes, multiple detail lines, automatic subtotals and totals, initial advances, search and status filters, and one of five statuses: **Pendiente, Aprobado, En proceso, Finalizado, or Entregado**. Delivering an order with a pending balance requires explicit credit-delivery authorization; delivered orders cannot be deleted.
- **Payments and Balances:** full or partial payments with methods **Efectivo, Transferencia, Tarjeta, or Depósito**; no overpayments; each payment creates exactly one linked cash income with rollback on failure and duplicate prevention.
- **Cash Management:** income/expense CRUD with insufficient-balance validation, search and date-range filtering, summary totals, receipt and list PDFs, plus cash-register (arqueo), audit-log, and report-history persistence structures.
- **Quick Quotation (Cotizador Rápido):** proformas with catalog or custom items, volume discounts (5% for 5+, 10% for 10+, 15% for 20+) or manual discount (0–50%), optional 15% IVA, notes, PDF preview/download, MongoDB persistence, and conversion into a work order.
- **Dashboard and Navigation:** KPIs (customers, orders, billed total, cash balance), orders by status with filtering, recent orders with receipt preview, quick actions, role-aware menus, navigation history, light/dark themes, keyboard shortcuts, and confirmation prompts.
- **Reports and Exports:** unified report center (work orders, receivables, cash movements, customers, catalog) and report generator (work orders, cash and payments, combined) with daily, weekly (Monday–Sunday), monthly, annual, date-range, and historical periods; summary of billed, pending, collected, income, expense, and balance; sortable preview; PDF, CSV (without action columns), and print; report history.
- **Users and Security:** four roles — **Administrador, Gerente, Cajero, Empleado** — with differentiated permissions; user CRUD with protection of the last administrator; administrator-authorized self-registration; passwords stored as salted SHA-256 hashes (`SHA256$salt$hash`); encrypted MongoDB URI (AES-256-GCM) or environment variables.
- **Platform:** Windows installer (`FlowDesk-1.0.0-setup.exe`), Linux self-extracting installer (`FlowDesk-1.0.0-linux-installer.sh` with `build-linux-package.sh`), macOS `.app`/`.dmg` packaging scripts, and JUnit 5 test suites (`FlowdeskMvcTest`, `CashAndPaymentsTest`, `CrudOperationsTest`, `UseCasesAndReportsTest`, `ThemeContrastTest` — 32/32 tests passing).

FlowDesk does not include advanced accounting, tax declarations, electronic invoicing, inventory, suppliers, payroll, bank-transfer execution, or payment-gateway integration.

## 4. Background
In a print shop, each order goes through several steps: request, quotation, approval, production, delivery, and payment. When records are kept separately, it is hard to check the status and history of each job. FlowDesk brings these steps, the catalog, and cash control together in one application for the daily work and administration of a print shop; it may also be used by similar small businesses.

## 5. Main Features

| Feature | What FlowDesk Does |
|---|---|
| Customer Management | Register, validate, search, and protect customers (including Consumidor Final) and link them to their orders and quotations; export the directory to PDF. |
| Categories and Catalog | Organize products, services, and custom items by category and type, with seeded data, price independence, and catalog PDF export. |
| Work Orders | Create numbered multi-item orders, manage the five statuses, register payments and balances, control delivery, and export receipts and lists. |
| Cash and Payments | Record income and expenses with balance validation, synchronize order payments with cash, support four payment methods, and generate PDF evidence. |
| Quick Quotations | Build proformas with volume or manual discounts, optional IVA, PDF output, and direct conversion to a work order. |
| Reports | View daily, weekly, monthly, annual, date-range, and historical reports of orders, cash, receivables, customers, catalog, and combined activity, exporting to PDF/CSV. |
| Users and Roles | Authenticate users with four permission profiles, manage accounts, and protect credentials and configuration. |

## 6. Documents
- `FlowDeskSRS.pdf` – Software Requirements Specification (IEEE 830), updated to FlowDesk v1.0.2.
- `hw5ProductBacklog.pdf` – Product Backlog (HW05) with US001–US030 and SRS traceability.
