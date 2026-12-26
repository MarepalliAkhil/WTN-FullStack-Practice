# company-service

Recruiting **companies** and **placement drives** (job postings): job details, package, eligibility rules,
benefits, the **selection rounds** (the drive flow) and the **questions** of the application form.

| | |
|---|---|
| Port | 8082 |
| Database | `placement_company_db` (tables `companies`, `drives`, `drive_branches`, `drive_benefits`, `drive_rounds`, `drive_questions`) |
| Swagger UI | http://localhost:8082/swagger-ui.html |
| Kafka produces | `drive-published` (when a drive becomes OPEN, eligible students get a notification and an e-mail) |

## A drive

- **Company:** typed by the admin (`companyName`): an existing company is found in any case, a new one is created; or `companyId`.
- **Job:** role, type (FULL_TIME / INTERNSHIP / INTERNSHIP_PPO), location, work mode, openings, joining date, description.
- **Package:** CTC (LPA), base salary (not more than the CTC), stipend, joining bonus, bond in months.
- **Eligibility:** branches, graduation year, minimum CGPA, maximum active backlogs, minimum 10th and 12th % (optional), skills wanted, whether placed students may apply.
- **Benefits**, **rounds** (at least one, in order, each with mode, date and venue), **questions** (TEXT, YES_NO, CHOICE with at least two options; required or not), resume required or not.

## Rules

- **Drive status:** DRAFT → OPEN → CLOSED → (OPEN again or COMPLETED). COMPLETED is final.
- **Opening a drive:** needs a last date that has not passed.
- **Automatic closing:** `DriveAutoCloser` runs every minute and sets OPEN drives whose last date has passed to CLOSED.
- **Deleting:** only DRAFT drives can be deleted; a company can be deleted only when it has no drives.
- **Search:** `GET /drives?status=&companyId=&jobType=&workMode=&minPackage=&location=&q=` (`q` searches role, company and skills).
- **`GET /drives/eligible?branch=&cgpa=&backlogs=&graduationYear=&tenthPercent=&twelfthPercent=`:** a JPQL query (`member of` on the branch collection) plus the 10th / 12th rules; student-service uses it.

## Roles

- **Reading (every logged-in user):** companies and drives.
- **Changing (ADMIN only):** adding, editing, opening, closing and deleting.

Details: [../documentation/04-api-endpoints.md](../documentation/04-api-endpoints.md#company-service-8082).

## Run and test

Settings: `DB_USERNAME`, `DB_PASSWORD` and `JWT_SECRET`, from `wipro-local.properties` or environment variables.

```
cd Capstone-Project\company-service
mvnw.cmd spring-boot:run
mvnw.cmd test
```

`mvnw.cmd test` runs 26 tests.
