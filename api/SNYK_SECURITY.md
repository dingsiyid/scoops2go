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
| - | Backend (pom.xml) | Pending | - | - | - | - |
| - | Frontend (package.json) | Pending | - | - | - | - |

## Defect Log Entry Format

When vulnerabilities are found, document them here:

| Defect ID | Source | Vulnerability | Severity | Affected Component | Status |
|-----------|--------|---------------|----------|-------------------|--------|
| SEC-001 | Snyk | [Name] | [Critical/High/Medium/Low] | [File/Dependency] | [Open/Fixed/Ignored] |

## Notes
- Run Snyk scans during CI/CD pipeline
- Set SNYK_TOKEN environment variable
- Review and remediate vulnerabilities before release
