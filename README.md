# RoomIO – AI-Powered Student Accommodation and Rental Management Platform

> **Find. Book. Stay.**

RoomIO is a modular monolith web application built with **Java 21, Spring Boot 3.5.x, MySQL, and React.js** that connects students with property owners for room discovery, booking, payment, rental management, maintenance, leave/replacement workflows, and 7 practical AI-powered capabilities.

## Single Source of Truth (College Report + Commit Log)

- **[COLLEGE_PROJECT_REPORT.md](COLLEGE_PROJECT_REPORT.md)** — Ready-to-submit **academic college project report** (all modules, features, problems we solve, diagrams, weekly report format, guide signature block).
- **[PROJECT_MASTER_LOG.md](PROJECT_MASTER_LOG.md)** — Technical master tracker (blueprint, module status, raw test evidence, and every Git commit/change).

> **Reminder:** Every completed task, code change, test result, and Git commit must be recorded in `PROJECT_MASTER_LOG.md` and reflected in `COLLEGE_PROJECT_REPORT.md`.

## Repository Structure

```text
RoomIO/
├── backend/                 # Spring Boot 3.5.5 + Maven backend (Java 21 target, DevTools)
├── frontend/                # React + Vite + Bootstrap 5 frontend (Phase 7)
├── database/                # Minimal SQL scripts (create DB + seed data; tables via JPA/Hibernate)
├── documentation/           # Structured college project documentation (01–10)
├── PROJECT_MASTER_LOG.md    # Master tracker: blueprint, commits, weekly reports, tests
├── AGENTS.md                # Persistent workflow reminder for updating master log
├── .gitignore
└── README.md
```

## Development Approach

- **Backend first**, followed by **React frontend** (Phase 7).
- **One task at a time**: explain → implement → test → commit → update `PROJECT_MASTER_LOG.md`.
- **Modular monolith**: feature-based packages under `backend/src/main/java/com/roomio/`.
- **No false completion claims**: only implemented and verified work is marked `Completed`.

## Quick Links

- **GitHub Repository:** https://github.com/AjaySontakke1/RoomIO.git
- **Master Log & Progress Report:** [PROJECT_MASTER_LOG.md](PROJECT_MASTER_LOG.md)
- **Weekly Reports:** [documentation/06-Weekly-Reports/](documentation/06-Weekly-Reports/)
- **Backend Project:** [backend/pom.xml](backend/pom.xml)
- **Frontend Structure:** [frontend/README.md](frontend/README.md)
