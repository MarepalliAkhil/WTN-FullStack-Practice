# database

SQL scripts for the three MySQL databases, one per microservice. The design is in [../documentation/03-database-design.md](../documentation/03-database-design.md).

| Script | Purpose |
|---|---|
| `00-reset-databases.sql` | **Deletes all placement data** and creates the three databases again, empty. Run it once if your databases come from an older version of this project (new tables and new status values), then start the services |
| `01-create-databases.sql` | Creates `placement_student_db`, `placement_company_db` and `placement_application_db` (the services also create them automatically) |
| `02-schema.sql` | All 16 tables, keys and indexes. The services create the same tables themselves (`ddl-auto=update`). Tested on empty databases |
| `03-sample-data.sql` | Optional demo data: 5 companies; 5 drives with branches, benefits, rounds and questions; 8 students (without logins); 8 applications at every stage with answers and history; placement records. Run it after the services have started once. Running it twice changes nothing |
| `05-demo-data-large.sql` | Optional LARGE demo data made by `generate-demo-data.py`: 30 companies, 60 drives (28 open, dates relative to the day it is loaded), 180 students, about 850 applications through the rounds, offers, placement records and history. Running it again first removes its own rows (ids 111-140, 211-270, 1101-1280, applications 401+). Every address is `@example.com`. Logins: `DEMO_PASSWORD` + Admin → Users → Create demo logins |
| `generate-demo-data.py` | Makes `05-demo-data-large.sql` (`python generate-demo-data.py`); the same seed gives the same file |
| `04-report-queries.sql` | 9 report queries (placement % by branch, packages, offers by company, the pipeline by round, open drives, eligible students, pending verification, the rounds of every drive, the history of one application) |
| `04-report-queries-output.txt` | The real output of `04-report-queries.sql` on the sample data |

Run in MySQL Workbench (**File → Open SQL Script → Execute**), or:

```
mysql -u root -p < 03-sample-data.sql
mysql -u root -p < 05-demo-data-large.sql
```

or `load-demo-data.bat` in the Capstone-Project folder, which joins both files and loads them with one password prompt.
