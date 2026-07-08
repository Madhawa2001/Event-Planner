# Infra

Infrastructure and local development services.

## Current Shape

```text
infra/
└── local/
    └── docker-compose.yml
```

Local services should start here first: PostgreSQL, Redis, MinIO, and any future development-only tools.

Production deployment files can later be added under:

```text
infra/aws/
infra/ci/
```
