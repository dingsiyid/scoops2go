# Snyk Security Scan Configuration

## Overview
This file configures Snyk vulnerability scanning for the Scoops2Go project.

## Usage

### Prerequisites
1. Install Snyk CLI: `npm install -g snyk`
2. Authenticate: `snyk auth`
3. Configure API token (stored in environment or `.snyk` file)

### Running Security Scans

#### Backend (Java/Spring Boot)
```bash
cd api
snyk test --file=pom.xml
snyk monitor --file=pom.xml
```

#### Frontend (Node.js/Vue)
```bash
cd app
snyk test --file=package.json
snyk monitor --file=package.json
```

## Vulnerability Categories Scanned

| Category | Description | Severity Levels |
|----------|-------------|-----------------|
| SQL Injection | Database query injection | Critical, High |
| XSS | Cross-site scripting | Critical, High, Medium |
| Authentication | Auth bypass, weak credentials | Critical, High |
| Dependencies | Known CVEs in libraries | Low to Critical |
| Configuration | Insecure config settings | High, Medium |

## Scan Results Log

| Scan Date | Target | Vulnerabilities | Critical | High | Medium | Low |
|-----------|--------|-----------------|----------|------|--------|-----|
| 2026-04-17 | Backend (pom.xml) | 14 | 1 | 7 | 4 | 2 |
| 2026-04-17 | Frontend (package.json) | 0 | 0 | 0 | 0 | 0 |

## Defect Log Entry Format

When vulnerabilities are found, document them here:

| Defect ID | Source | Vulnerability | Severity | Affected Component | Status |
|-----------|--------|---------------|----------|-------------------|--------|
| SEC-001 | Snyk | External Initialization of Trusted Variables or Data Stores | Medium | logback-core | Open |
| SEC-002 | Snyk | Incorrect Authorization | High | spring-core | Open |
| SEC-003 | Snyk | Improper Encoding or Escaping of Output | Medium | tomcat-embed-core | Open |
| SEC-004 | Snyk | Open Redirect | Medium | tomcat-embed-core | Open |
| SEC-005 | Snyk | Improper Resource Shutdown or Release | Medium | tomcat-embed-core | Open |
| SEC-006 | Snyk | Improper Authentication | High | tomcat-embed-core | Open |
| SEC-007 | Snyk | Allocation of Resources Without Limits or Throttling | High | jackson-core | Open |
| SEC-008 | Snyk | Allocation of Resources Without Limits or Throttling | High | jackson-core | Open |
| SEC-009 | Snyk | Improper Authentication | High | tomcat-embed-core | Open |
| SEC-010 | Snyk | HTTP Request Smuggling | High | tomcat-embed-core | Open |
| SEC-011 | Snyk | Directory Traversal | High | spring-webmvc | Open |
| SEC-012 | Snyk | Incorrect Authorization | High | tomcat-embed-core | Open |
| SEC-013 | Snyk | Relative Path Traversal | High | tomcat-embed-core | Open |
| SEC-014 | Snyk | Improper Certificate Validation | Critical | tomcat-embed-core | Open |

## Notes
- Run Snyk scans during CI/CD pipeline
- Set SNYK_TOKEN environment variable
- Review and remediate vulnerabilities before release
