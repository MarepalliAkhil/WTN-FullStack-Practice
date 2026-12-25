# database

SQL scripts for the three MySQL databases, one per microservice. The design is in [../documentation/03-database-design.md](../documentation/03-database-design.md).

| Script | Purpose |
|---|---|
| `00-reset-databases.sql` | **Deletes all placement data** and creates the three databases again, empty. Run it once if your databases come from an older version of this project (new tables and new status values), then start the services |
| `01-create-databases.sql` | Creates `placement_student_db`, `placement_company_db` and `placement_application_db` (the services also create them automatically) |
| `02-schema.sql` | All 14 tables, keys and indexes. The services create the same tables themselves (`ddl-auto=update`). Tested on empty databases |
| `03-sample-data.sql` | Optional demo data: 5 companies; 5 drives with branches, benefits, rounds and questions; 8 students (without logins); 8 applications at every stage with answers and history; placement records. Run it after the services have started once. Running it twice changes nothing |
| `04-report-queries.sql` | 9 report queries (placement % by branch, packages, offers by company, the pipeline by round, open drives, eligible students, pending verification, the rounds of every drive, the history of one application) |
| `04-report-queries-output.txt` | The real output of `04-report-queries.sql` on the sample data |

Run in MySQL Workbench (**File → Open SQL Script → Execute**), or:

```
mysql -u root -p < 03-sample-data.sql
```
