# Day 1 - Spring Boot Basics (Labs 01-03)

Today I built the **Student Management REST API** with Spring Boot, then connected it to MySQL with Spring Data JPA and added advanced JPA features.

| Lab | Topic | Folder | What was built and checked |
|---|---|---|---|
| 01 | Spring REST API Fundamentals | [Lab-01-Spring-REST](Lab-01-Spring-REST) | CRUD REST API (GET, POST, PUT, DELETE), data kept in memory. Postman: 6 requests, 7 tests passed |
| 02 | Spring Data JPA and Database Connectivity | [Lab-02-Spring-Data-JPA](Lab-02-Spring-Data-JPA) | Student entity in MySQL (`studentdb`), JpaRepository, custom finder methods, sample data. Postman: 9 requests, 14 tests passed |
| 03 | Spring Data JPA Advanced Operations | [Lab-03-JPA-Advanced](Lab-03-JPA-Advanced) | Pagination and sorting, One-to-One, One-to-Many and Many-to-Many relationships, JPQL queries (`studentdb_advanced`). Postman: 16 requests, 26 tests passed |

## What I learned

- **REST basics:** `@RestController`, `@GetMapping` / `@PostMapping` / `@PutMapping` / `@DeleteMapping`, and status codes 200, 201, 204 and 404.
- **Layers:** Controller → Service → Repository.
- **Spring Data JPA:** `@Entity`, `JpaRepository`, derived query methods (`findByDepartment`, `findByMarksGreaterThan`).
- **Paging and sorting:** `Pageable`, `PageRequest`, `Sort`.
- **Relationships:** `@OneToOne`, `@OneToMany` / `@ManyToOne`, `@ManyToMany` with a join table, and `@Query` (JPQL).

## Needed

- Java 17+, Maven, and Eclipse or Spring Tool Suite
- MySQL 8
- Postman

## How to run

Each lab folder has its own `README.md` with the steps, the output and viva questions.

1. Import the lab folder in Eclipse: **File → Import → Existing Maven Projects**.
2. Labs 02 and 03 need the database login. Set it in **Run Configurations → Environment**:
   - `DB_USERNAME=root`
   - `DB_PASSWORD=<your MySQL password>`

   No password is stored in the code.
3. Run the `...Application.java` class and open `http://localhost:8080/students`.
4. Import the collection from the lab's `postman/` folder and run it.
