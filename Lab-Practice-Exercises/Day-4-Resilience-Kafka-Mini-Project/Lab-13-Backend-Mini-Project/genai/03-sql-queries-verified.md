# GenAI Exercise 3 - Generate SQL queries and verify their correctness

**Tool:** Claude (Anthropic)

**Prompt:** "Write MySQL queries for my Student Management databases (student_service_db.students, course_service_db.courses, marks_service_db.marks, marks_service_db.marks_sheets) for: students of a department, count per department, average score per course, one student's report card, students without marks, the topper, and students registered through Kafka."

The queries are in `database/04-report-queries.sql`.

**How they were verified**

1. Ran every query on the real databases with the known sample data (3 students, 3 courses, 3 marks rows).
2. Worked out each expected answer by hand from that data and compared it with the output.
3. Tried a typical flawed version to check that mistakes would be caught.

| # | Query | Expected (worked out by hand) | Actual | Correct? |
|---|---|---|---|---|
| Q1 | CSE students by name | Kiran Rao, Ravi Kumar | Kiran Rao, Ravi Kumar | Yes |
| Q2 | Students per department | CSE 2, ECE 1 | CSE 2, ECE 1 | Yes |
| Q3 | Average score per course | Networks 91.50, Java 85.00, DBMS 78.00 | same | Yes |
| Q4 | Report card of student 1 | DBMS 78, Java 85 | same | Yes |
| Q5 | Students with no marks | Kiran Rao | Kiran Rao | Yes |
| Q6 | Highest score | Priya Sharma, Networks, 91.5 | same | Yes |
| Q7 | Registered through Kafka | the students added through the API | as expected | Yes |

**How a wrong query is caught**

A common wrong way to write Q2 (it often appears in AI-generated or hand-written SQL) was run on purpose:

```sql
SELECT department, student_name, COUNT(*) FROM student_service_db.students GROUP BY department;
```

MySQL 8 (ONLY_FULL_GROUP_BY mode, the default) rejects it:

```
ERROR 1055 (42000): 'student_service_db.students.student_name' isn't in GROUP BY
```

`student_name` has many values per department, so the query asks for something that doesn't exist. The corrected Q2 selects only `department` and `COUNT(*)`.

**Note:** these queries join three databases. That works only because all three are on one MySQL server; it is fine for reports and checking data, but the services themselves must exchange data through their APIs or Kafka, never by joining another service's tables.
