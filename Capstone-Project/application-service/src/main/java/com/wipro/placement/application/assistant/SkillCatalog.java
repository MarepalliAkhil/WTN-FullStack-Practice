package com.wipro.placement.application.assistant;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

// The skills the assistant knows: other names for the same skill, what it is used for, a short learning plan and
// free resources. Used to read the "required skills" of drives and the skills of students, to find the skills a
// student is missing, and for the skill suggestions in the profile and on the apply page.
public final class SkillCatalog {

    public record Skill(String name, String category, String usedFor, List<String> plan, List<String> resources,
                        Set<String> aliases) {
    }

    private static final Map<String, Skill> BY_ALIAS = new LinkedHashMap<>();
    private static final List<Skill> ALL = new ArrayList<>();
    private static final Pattern SPLIT = Pattern.compile("(?i)\\s*(?:,|/|;|\\||\\band\\b|\\bor\\b|&)\\s*");
    // words in "required skills" that are not a skill
    private static final Set<String> NOT_A_SKILL = Set.of("any programming language", "any language", "basics",
            "good communication", "none", "na", "n/a", "-");

    static {
        add("Java", "Programming", "back-end services, Android and most service-company coding rounds",
                List.of("Syntax, data types, loops and methods", "OOP: classes, inheritance, interfaces, polymorphism",
                        "Collections (List, Map, Set), exceptions and streams", "Build a small console project, then a REST API"),
                List.of("https://dev.java/learn/", "https://docs.oracle.com/javase/tutorial/"), "java", "core java", "java 17", "java se");
        add("Spring Boot", "Back-end", "REST APIs and microservices in Java",
                List.of("Dependency injection and the Spring Boot starter project", "REST controllers, validation and error handling",
                        "Spring Data JPA with MySQL", "Security with JWT, then tests with JUnit and MockMvc"),
                List.of("https://spring.io/guides", "https://docs.spring.io/spring-boot/"), "spring boot", "springboot", "spring", "spring mvc");
        add("Hibernate / JPA", "Back-end", "saving Java objects in a relational database",
                List.of("Entities, ids and columns", "Relationships: one-to-many, many-to-many", "Repositories and JPQL queries",
                        "Transactions and lazy loading"),
                List.of("https://spring.io/guides/gs/accessing-data-jpa/"), "hibernate", "jpa", "spring data jpa");
        add("Microservices", "Architecture", "splitting a system into small services (Eureka, Gateway, Feign, Kafka)",
                List.of("Why microservices: pros and cons", "Service discovery and an API gateway", "Calls between services, circuit breakers",
                        "Events with Kafka; build two services that talk"),
                List.of("https://microservices.io/", "https://spring.io/microservices"), "microservices", "microservice", "spring cloud");
        add("REST APIs", "Back-end", "how front-ends and services talk over HTTP",
                List.of("HTTP methods and status codes", "Designing resources and URLs", "JSON, validation and errors", "Test APIs with Postman"),
                List.of("https://restfulapi.net/", "https://learning.postman.com/docs/introduction/overview/"), "rest", "rest api", "rest apis", "api", "apis", "postman");
        add("Python", "Programming", "scripting, data analysis, machine learning and automation",
                List.of("Syntax, lists, dictionaries and functions", "Files, modules and error handling", "OOP in Python",
                        "A project: an automation script or a small Flask / Django app"),
                List.of("https://docs.python.org/3/tutorial/", "https://www.learnpython.org/"), "python", "python3", "django", "flask");
        add("C++", "Programming", "competitive programming, systems and game development",
                List.of("Syntax, pointers and references", "Classes and the STL (vector, map, set)", "Memory and RAII",
                        "Solve 30 problems with the STL"),
                List.of("https://www.learncpp.com/", "https://cp-algorithms.com/"), "c++", "cpp", "stl");
        add("C", "Programming", "embedded systems and the basics of programming",
                List.of("Variables, loops and functions", "Arrays, strings and pointers", "Structures and files", "Small programs on a microcontroller simulator"),
                List.of("https://www.learn-c.org/"), "c", "c language", "c programming");
        add("Data Structures and Algorithms", "Problem solving", "coding rounds of almost every company",
                List.of("Arrays, strings and hashing", "Linked lists, stacks, queues, trees and graphs", "Sorting, binary search, recursion, two pointers",
                        "Dynamic programming; solve 2 problems a day"),
                List.of("https://neetcode.io/roadmap", "https://leetcode.com/explore/", "https://cp-algorithms.com/"),
                "dsa", "data structures", "algorithms", "data structures and algorithms", "problem solving", "coding", "competitive programming");
        add("SQL", "Database", "querying data in MySQL, Oracle and every company database",
                List.of("SELECT, WHERE, ORDER BY", "JOINs and GROUP BY", "Subqueries, indexes and normalisation", "Practise 50 queries on a sample database"),
                List.of("https://sqlbolt.com/", "https://www.w3schools.com/sql/"), "sql", "mysql", "dbms", "oracle", "postgresql", "database", "rdbms");
        add("MongoDB", "Database", "document databases for web apps",
                List.of("Documents and collections", "CRUD queries", "Indexes and aggregation", "Use it from Node.js or Spring"),
                List.of("https://learn.mongodb.com/"), "mongodb", "mongo", "nosql");
        add("JavaScript", "Front-end", "every web page and Node.js back-ends",
                List.of("Variables, functions, arrays and objects", "The DOM and events", "Promises, async / await and fetch", "Build a small interactive page"),
                List.of("https://javascript.info/", "https://developer.mozilla.org/en-US/docs/Web/JavaScript/Guide"), "javascript", "js", "es6");
        add("TypeScript", "Front-end", "large JavaScript and Angular projects",
                List.of("Types and interfaces", "Classes and generics", "Using it with React or Angular", "Convert a small JS project"),
                List.of("https://www.typescriptlang.org/docs/handbook/intro.html"), "typescript", "ts");
        add("React", "Front-end", "single-page web applications",
                List.of("Components, props and JSX", "State, events and forms", "Effects, fetching data and routing", "Build a small app that calls a REST API"),
                List.of("https://react.dev/learn"), "react", "reactjs", "react.js");
        add("Angular", "Front-end", "enterprise web applications",
                List.of("Components and templates", "Services and dependency injection", "Routing and HttpClient", "Reactive forms"),
                List.of("https://angular.dev/tutorials"), "angular", "angularjs");
        add("HTML and CSS", "Front-end", "the structure and look of web pages",
                List.of("HTML elements and forms", "CSS selectors, box model and Flexbox", "Grid and responsive design", "Rebuild a page you like"),
                List.of("https://developer.mozilla.org/en-US/docs/Learn"), "html", "css", "html5", "css3", "bootstrap", "tailwind");
        add("Node.js", "Back-end", "JavaScript back-ends and APIs",
                List.of("Modules and npm", "Express routes", "Connect a database", "Build a REST API"),
                List.of("https://nodejs.org/en/learn"), "node", "nodejs", "node.js", "express");
        add("Git", "Tools", "version control in every team",
                List.of("init, add, commit, log", "Branches and merging", "GitHub: push, pull requests", "Resolve a merge conflict"),
                List.of("https://git-scm.com/book/en/v2", "https://learngitbranching.js.org/"), "git", "github", "version control");
        add("Docker", "DevOps", "packaging and running applications anywhere",
                List.of("Images and containers", "Write a Dockerfile", "docker compose for several services", "Run your project in containers"),
                List.of("https://docs.docker.com/get-started/"), "docker", "containers");
        add("Kubernetes", "DevOps", "running containers at scale",
                List.of("Pods and deployments", "Services and ingress", "ConfigMaps and secrets", "Deploy an app on minikube"),
                List.of("https://kubernetes.io/docs/tutorials/kubernetes-basics/"), "kubernetes", "k8s");
        add("AWS", "Cloud", "cloud infrastructure: EC2, S3, RDS, Lambda",
                List.of("Cloud basics and the free tier", "EC2, S3 and IAM", "RDS and Lambda", "Deploy a small app; AWS Cloud Practitioner"),
                List.of("https://skillbuilder.aws/"), "aws", "amazon web services", "cloud", "ec2");
        add("Azure", "Cloud", "Microsoft cloud services",
                List.of("Azure fundamentals (AZ-900)", "Virtual machines and storage", "App Service and Azure SQL", "Deploy a web app"),
                List.of("https://learn.microsoft.com/en-us/training/azure/"), "azure", "microsoft azure");
        add("Linux", "Systems", "servers, DevOps and cloud jobs",
                List.of("Files, directories and permissions", "Processes, services and logs", "Shell scripting", "Set up a web server"),
                List.of("https://linuxjourney.com/"), "linux", "unix", "shell", "bash", "shell scripting");
        add("Computer Networks", "Systems", "infrastructure, cloud and network roles",
                List.of("OSI and TCP/IP models", "IP addressing and subnetting", "DNS, HTTP and TLS", "Routing and switching basics"),
                List.of("https://www.netacad.com/"), "networking", "computer networks", "networks", "tcp/ip", "ccna");
        add("Machine Learning", "Data", "prediction models and AI products",
                List.of("Python, NumPy and pandas", "Regression and classification", "Model evaluation", "A project on a Kaggle dataset"),
                List.of("https://developers.google.com/machine-learning/crash-course", "https://www.kaggle.com/learn"),
                "machine learning", "ml", "ai", "deep learning", "data science", "scikit-learn", "tensorflow");
        add("Data Analysis", "Data", "analyst roles: cleaning data, dashboards and reports",
                List.of("Excel and SQL for analysis", "pandas in Python", "Charts and dashboards (Power BI or Tableau)", "Analyse a public dataset end to end"),
                List.of("https://pandas.pydata.org/docs/getting_started/", "https://learn.microsoft.com/en-us/training/powerplatform/power-bi"),
                "data analysis", "data analytics", "pandas", "excel", "power bi", "tableau", "analytics");
        add("Software Testing", "Quality", "QA and test-automation roles",
                List.of("Test cases and the testing levels", "JUnit / pytest unit tests", "Selenium web automation", "API tests with Postman"),
                List.of("https://junit.org/junit5/docs/current/user-guide/", "https://www.selenium.dev/documentation/"),
                "testing", "software testing", "junit", "selenium", "manual testing", "automation testing", "qa");
        add("Kafka", "Back-end", "event streaming between services",
                List.of("Topics, partitions and offsets", "Producers and consumers", "Spring Kafka", "Send events between two services"),
                List.of("https://kafka.apache.org/quickstart"), "kafka", "apache kafka");
        add("Operating Systems", "Core CS", "interview theory in most technical rounds",
                List.of("Processes and threads", "Scheduling and synchronisation", "Memory management and paging", "Deadlocks; revise with 50 questions"),
                List.of("https://www.geeksforgeeks.org/operating-systems/"), "operating systems", "os");
        add("OOP", "Core CS", "design questions in every technical interview",
                List.of("Classes and objects", "Encapsulation, inheritance, polymorphism, abstraction", "SOLID principles", "Design a small system (library, parking lot)"),
                List.of("https://dev.java/learn/oop/"), "oop", "oops", "object oriented programming");
        add("Aptitude", "Placement", "the first online test of service companies",
                List.of("Quantitative: percentages, ratios, time and work", "Logical reasoning: series, puzzles, arrangements",
                        "Verbal: grammar and reading comprehension", "One timed mock test every day"),
                List.of("https://www.indiabix.com/"), "aptitude", "quantitative aptitude", "reasoning", "logical reasoning", "verbal");
        add("Communication", "Placement", "HR rounds, group discussions and client work",
                List.of("Prepare a 1-minute self introduction", "Answer common HR questions with examples (STAR)",
                        "Practise group discussions with friends", "Mock interviews with the placement cell"),
                List.of("https://www.coursera.org/learn/communication-skills"), "communication", "communication skills", "soft skills", "english");
        add("Embedded Systems", "Core ECE", "embedded and electronics companies",
                List.of("Embedded C and microcontrollers", "GPIO, timers and interrupts", "Serial protocols: UART, SPI, I2C", "A project on Arduino or STM32"),
                List.of("https://www.learn-c.org/", "https://docs.arduino.cc/learn/"), "embedded c", "embedded", "embedded systems", "arduino", "microcontrollers", "vlsi");
        add("MATLAB", "Core EEE", "simulation and analysis in electrical and electronics roles",
                List.of("Matrices and scripts", "Plots", "Simulink models", "Simulate a control system"),
                List.of("https://matlabacademy.mathworks.com/"), "matlab", "simulink");
        add("AutoCAD", "Core MECH / CIVIL", "design roles in mechanical and civil companies",
                List.of("2D drawing commands", "Layers and dimensions", "3D modelling", "Draw a complete part or floor plan"),
                List.of("https://www.autodesk.com/certification/learn"), "autocad", "cad", "solidworks", "catia");
        add("STAAD Pro", "Core CIVIL", "structural design in civil engineering companies",
                List.of("Model a frame", "Loads and load combinations", "Analysis and results", "Design a small building"),
                List.of("https://www.bentley.com/software/staad/"), "staad pro", "staad", "etabs");
    }

    private SkillCatalog() {
    }

    private static void add(String name, String category, String usedFor, List<String> plan, List<String> resources,
                            String... aliases) {
        Set<String> all = new LinkedHashSet<>();
        all.add(norm(name));
        for (String a : aliases) {
            all.add(norm(a));
        }
        Skill skill = new Skill(name, category, usedFor, plan, resources, all);
        ALL.add(skill);
        all.forEach(a -> BY_ALIAS.put(a, skill));
    }

    static String norm(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9+#./ ]", " ").replaceAll("\\s+", " ").trim();
    }

    public static List<Skill> all() {
        return List.copyOf(ALL);
    }

    public static Optional<Skill> find(String text) {
        return Optional.ofNullable(BY_ALIAS.get(norm(text)));
    }

    // "Java or C++, Spring Boot / REST" -> [Java, C++, Spring Boot, REST APIs]; unknown words are kept as they are
    public static List<String> parse(String text) {
        Set<String> out = new LinkedHashSet<>();
        if (text == null || text.isBlank()) {
            return List.of();
        }
        for (String part : SPLIT.split(text)) {
            String p = part.trim();
            if (p.isEmpty() || NOT_A_SKILL.contains(norm(p))) {
                continue;
            }
            out.add(find(p).map(Skill::name).orElse(Character.toUpperCase(p.charAt(0)) + p.substring(1)));
        }
        return List.copyOf(out);
    }

    // the catalog skills named anywhere in a question, longest names first ("spring boot" before "spring")
    public static List<Skill> mentionedIn(String question) {
        String q = " " + norm(question) + " ";
        List<Skill> found = new ArrayList<>();
        BY_ALIAS.entrySet().stream()
                .filter(e -> e.getKey().length() > 1 || e.getKey().equals("c"))
                .sorted((a, b) -> b.getKey().length() - a.getKey().length())
                .forEach(e -> {
                    String alias = e.getKey();
                    // single letters like "c" or "ai" must stand alone
                    if (q.contains(" " + alias + " ") && !found.contains(e.getValue())
                            && !(alias.equals("c") && !q.contains(" c language ") && !q.contains(" learn c ")
                            && !q.contains(" in c ") && !q.contains(" c programming "))) {
                        found.add(e.getValue());
                    }
                });
        return found;
    }
}
