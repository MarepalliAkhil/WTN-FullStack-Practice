# database

SQL scripts for the three MySQL databases, one per microservice. The design is in [../documentation/03-database-design.md](../documentation/03-database-design.md).

| Script | Purpose |
|---|---|
| `01-create-databases.sql` | Creates `placement_student_db`, `placement_company_db` and `placement_application_db` (the services also create them automatically) |
| `02-schema.sql` | All tables, keys and indexes. The services create the same tables themselves (`ddl-auto=update`). Tested on empty databases |
| `03-sample-data.sql` | Optional demo data: 5 companies, 5 drives, 8 students (without logins), applications and placement records. Run it after the services have started once. Running it twice changes nothing |
| `04-report-queries.sql` | 7 report queries (placement % by branch, packages, offers by company, pipeline, open drives, eligible students, pending verification) |
| `04-report-queries-output.txt` | The real output of `04-report-queries.sql` on the sample data |

Run in MySQL Workbench (**File → Open SQL Script → Execute**), or:

```
mysql -u root -p < 03-sample-data.sql
```
