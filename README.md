# SmartCheck Decision Engine (`smartcheck-decision-engine-backend`)

---

## 🎓 Student Information
* **First Name:** Mojgan
* **Last Name:** Rezaei
* **Student ID (Matrikelnummer):** 202421264
* **Degree Program:** Informatik – Intelligente Systeme (Master)
* **Institution:** Westfälische Hochschule

---

## 🔗 Project Repository Cross-Links
To navigate between the different layers of this distributed architecture, use the official links below:
* 🧠 **Machine Learning Model Core:** [QMNIST-Confidence-Calibration-Model](https://github.com/mojganrerezaei/QMNIST-Confidence-Calibration-Model-)
* 💻 **User Interface & Portal:** [smartcheck-client-portal-frontend](https://github.com/mojganrerezaei/smartcheck-client-portal-frontend)
* ⚙️ **Core Decision Engine (This Repository):** [smartcheck-decision-engine-backend](https://github.com/mojganrerezaei/smartcheck-decision-engine-backend)

---

## 📝 Project Overview

This repository contains the backend core of the **SmartCheck** system—an automated banking check digit validation and risk-routing gateway.

Built on **Spring Boot** and powered by a calibrated **PyTorch FNN (Feed-Forward Neural Network)**, this engine mitigates the classic "overconfidence" issue of deep learning models in financial environments. It translates mathematical probabilities into structured business decisions using a native, low-latency execution bridge.

---

## 🚀 Key Features

* **Calibrated AI Integration:** Executes native, local Python inference processes via Java's `ProcessBuilder`, bypassing the need for heavy, external cloud-based REST APIs.
* **Smart Risk-Routing Decision Matrix:**
    * **Confidence $\ge$ 90%:** Automated Approval (`AUTOMATED_APPROVED`) — The transaction is executed instantly.
    * **Confidence between 65% and 90%:** Escapes to Human Review (`PENDING_HUMAN_REVIEW`) — Routed to the admin dashboard for manual inspection.
    * **Confidence < 65%:** Automated Rejection (`AUTOMATED_REJECTED`) — Transaction is terminated.
* **Relational Database Sync:** Leverages **PostgreSQL** to maintain transaction histories, audit logs, and status updates.
* **CORS-enabled REST Endpoints:** Exposed securely for Next.js micro-frontends.

---

## 🛠️ Tech Stack

* **Core Framework:** Spring Boot 3.x / Java 17+
* **Database & Persistence:** PostgreSQL, Spring Data JPA, Hibernate
* **External Process Runner:** Java Native `ProcessBuilder`
* **Build Tool:** Maven

---

## 📂 Architecture Overview

```text
smartcheck-decision-engine/
├── src/
│   ├── main/
│   │   ├── java/com/smartcheck/
│   │   │   ├── config/          # CORS and system configurations
│   │   │   ├── controller/      # REST Endpoints (e.g., /api/documents/upload)
│   │   │   ├── entity/          # JPA Entities & TransactionStatus Enums
│   │   │   ├── repository/      # PostgreSQL repositories
│   │   │   └── service/         
│   │   │       ├── ai/          # AI Inference Bridge (ProcessBuilder logic)
│   │   │       └── DocumentService # Core Business Logic
│   │   └── resources/
│   │       ├── application.properties # File-upload and database settings
│   │       └── inference.py           # PyTorch inference script
└── pom.xml