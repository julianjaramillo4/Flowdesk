# FlowDesk – Business Management System

## 1. Project Name
**FlowDesk – Work Order and Cash Management System for Small Businesses**  
Runtime Dynamics – Imprenta Tumbaco case study – FlowDesk v1.0.2

## 2. Project Team Members
- Cristopher Lanchimba
- Cristopher Guañuna
- Julián Jaramillo

Course: Object-Oriented Programming (OOP) – NRC 36862 – Professor Edison Lascano PhD

## 3. Description of the Problem and Product Conditions

Imprenta Tumbaco manages custom orders, quotations, deliveries, payments, income, and expenses across several stages. When this information is kept in separate records, it is difficult to identify pending orders, verify outstanding balances, control available cash, and produce reliable reports.

**FlowDesk** is a Java 21 and Swing desktop application that centralizes customers, categories, a catalog of products and services, multi-item work orders, partial and full payments, cash income and expenses, quick quotations (proformas), reports, and user accounts with four roles (Administrator, Manager, Cashier, and Employee).

Key product conditions:
- Customers are validated with Ecuadorian cédula/RUC rules and include the protected *Consumidor Final* customer; customers with pending-debt orders cannot be deleted.
- Work orders use unique WO codes, multiple detail lines, statuses **Pendiente, Aprobado, En proceso, Finalizado, and Entregado**, and block regular delivery while a balance remains unless credit delivery is authorized.
- Payments support **Efectivo, Transferencia, Tarjeta, and Depósito**, reject overpayments, and generate exactly one synchronized cash income linked to the payment.
- Cash expenses cannot exceed the available balance; cash movements, receipts, and lists are recorded and exported.
- The quick quotation module applies automatic volume discounts (5%, 10%, 15%) or a manual discount, optional 15% IVA, PDF proforma output, and conversion into a work order.
- Reports cover work orders, cash, receivables, customers, catalog, and combined activity with daily, weekly (Monday–Sunday), monthly, annual, date-range, and historical periods; exports include PDF, CSV, and printing.
- Data is stored in **MongoDB Atlas** through a DAO layer with encrypted connection configuration and an in-memory fallback; PDFs are generated with OpenPDF 2.0.3.
- Deliverables include a Windows installer (`FlowDesk-1.0.0-setup.exe`), a Linux self-extracting installer (`FlowDesk-1.0.0-linux-installer.sh`), and macOS packaging scripts, plus JUnit 5 automated tests (32 passing tests).

## 4. Documentation
- `hw04ProjectDefinition.pdf` – Full Project Definition (HW04).
- `../02Requirements/FlowDeskSRS.pdf` – Software Requirements Specification (IEEE 830).
- `../02Requirements/hw5ProductBacklog.pdf` – Product Backlog (HW05).
