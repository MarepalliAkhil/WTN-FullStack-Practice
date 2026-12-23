# database

SQL scripts for the three MySQL databases (one per microservice). The design is in [../documentation/03-database-design.md](../documentation/03-database-design.md).

| Script | Purpose | Status |
|---|---|---|
| `01-create-databases.sql` | Creates `placement_student_db`, `placement_company_db`, `placement_application_db` | Done |
| `02-schema.sql` | Tables, keys and indexes | Added with the services |
| `03-sample-data.sql` | Sample companies, drives and students for the demo | Added with the services |
| `04-report-queries.sql` | Placement report queries | Added with the services |
