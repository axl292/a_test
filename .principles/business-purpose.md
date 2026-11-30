# Business Purpose

Business context is taken from the `Equifax/okf-test` bundle (`service/credit-profile-service.md`, `requirements/`). The code is at skeleton stage, so statements here describe intended scope, not shipped behavior.

## What is this project?

A service that stores a consumer's credit profile (the consumer and their tradelines) and, over eight planned phases, adds scoring, disputes, alerts and monitoring.

## Business problem

Consumer-data analysts need a reliable record of consumers and their credit accounts, with consistent rules for status, utilization and score, and a controlled way to handle disputes.

## Who uses it

| Actor | Use |
|-------|-----|
| Consumer-data analyst | Creates consumers, adds and reviews tradelines |
| Consumer | Reads their own profile and opens disputes (Phase 5 onward) |
| Platform operator | Monitors health and metrics (Phase 8) |

## How it fits

Standalone REST service under `/api/v1`. It is also the practice target for the Equifax AI SDLC workflows.

## Business value delivered

| Value | Outcome |
|-------|---------|
| Compliance | PII handling and audit trails built in |
| Consistency | One rule set for status, utilization and score |
| Speed | Contract-first requirements shorten design and review |
