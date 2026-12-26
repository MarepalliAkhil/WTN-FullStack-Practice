"""Generates 05-demo-data-large.sql: a large, realistic demo data set for the placement portal.

    python generate-demo-data.py        (writes 05-demo-data-large.sql next to this file)

30 companies, 60 drives (open, closed, completed, draft) with rounds, questions and benefits,
180 students of six branches, about 850 applications that went through the rounds, offers,
placement records and the history of every step. The same seed gives the same file every time.

Rules the data keeps, so that the application, the reports and the assistant agree with it:
  * a student applies only to drives he was eligible for (branch, batch, CGPA, backlogs, 10th, 12th);
  * only VERIFIED students have applications;
  * a student accepts at most one offer, and once placed applies only to drives that allow placed students;
  * open drives close in the coming weeks (dates relative to the day the file is loaded: CURDATE()).
Every e-mail address is @example.com (a reserved domain that never receives mail).
"""
import os
import random

random.seed(2027)
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "05-demo-data-large.sql")
BRANCHES = ["CSE", "IT", "ECE", "EEE", "MECH", "CIVIL"]

# ------------------------------------------------------------------ companies
COMPANIES = [
    ("Capgemini", "IT Services", "Mumbai"), ("Cognizant", "IT Services", "Chennai"), ("HCLTech", "IT Services", "Noida"),
    ("Tech Mahindra", "IT Services", "Pune"), ("Deloitte", "Consulting", "Hyderabad"), ("IBM", "Technology", "Bengaluru"),
    ("Microsoft", "Technology", "Hyderabad"), ("Google", "Technology", "Bengaluru"), ("Oracle", "Technology", "Bengaluru"),
    ("Zoho", "Software Products", "Chennai"), ("Freshworks", "Software Products", "Chennai"), ("Salesforce", "Cloud Software", "Hyderabad"),
    ("Adobe", "Software Products", "Noida"), ("Flipkart", "E-commerce", "Bengaluru"), ("Paytm", "Fintech", "Noida"),
    ("PhonePe", "Fintech", "Bengaluru"), ("Goldman Sachs", "Banking", "Bengaluru"), ("JP Morgan Chase", "Banking", "Hyderabad"),
    ("Mu Sigma", "Analytics", "Bengaluru"), ("LTIMindtree", "IT Services", "Mumbai"), ("Mphasis", "IT Services", "Bengaluru"),
    ("Hexaware", "IT Services", "Chennai"), ("Qualcomm", "Semiconductors", "Hyderabad"), ("Texas Instruments", "Semiconductors", "Bengaluru"),
    ("Bosch", "Engineering", "Bengaluru"), ("Larsen and Toubro", "Engineering and Construction", "Chennai"),
    ("Tata Steel", "Manufacturing", "Jamshedpur"), ("Ashok Leyland", "Automobile", "Chennai"), ("Siemens", "Engineering", "Pune"),
    ("Schneider Electric", "Electrical", "Bengaluru"),
]

# job templates: role, type, (min, max) LPA, skills, branches, cgpa, backlogs, rounds
SOFTWARE = ["CSE", "IT"]
CIRCUIT = ["CSE", "IT", "ECE", "EEE"]
ALL = BRANCHES
ROLES = {
    "service": [("Associate Software Engineer", "FULL_TIME", (3.6, 4.5), "Java, SQL, OOP", ALL, 6.0, 1),
                ("Systems Engineer", "FULL_TIME", (4.0, 5.0), "Python or Java, SQL, Aptitude", CIRCUIT + ["MECH"], 6.0, 1),
                ("Digital Engineer", "FULL_TIME", (6.5, 7.5), "Java, Spring Boot, REST APIs, SQL", CIRCUIT, 7.0, 0),
                ("Cloud Support Associate", "FULL_TIME", (4.5, 5.5), "Linux, Computer Networks, AWS", CIRCUIT, 6.5, 0),
                ("Software Engineer Intern", "INTERNSHIP_PPO", (5.0, 6.0), "Java, Data Structures and Algorithms, Git", SOFTWARE, 7.0, 0)],
    "product": [("Software Development Engineer", "FULL_TIME", (14.0, 32.0), "Data Structures and Algorithms, Java or C++, OOP, Operating Systems", SOFTWARE, 8.0, 0),
                ("Member Technical Staff", "FULL_TIME", (8.0, 14.0), "Data Structures and Algorithms, Java, SQL", SOFTWARE + ["ECE"], 7.5, 0),
                ("Front-end Developer", "FULL_TIME", (7.0, 12.0), "JavaScript, React, HTML and CSS, Git", SOFTWARE, 7.0, 0),
                ("Back-end Developer", "FULL_TIME", (8.0, 15.0), "Java, Spring Boot, Microservices, SQL, Docker", SOFTWARE, 7.5, 0),
                ("Software Engineer Intern", "INTERNSHIP_PPO", (10.0, 18.0), "Data Structures and Algorithms, Python or Java", SOFTWARE, 8.0, 0)],
    "finance": [("Analyst", "FULL_TIME", (12.0, 20.0), "Data Structures and Algorithms, SQL, Python, Aptitude", CIRCUIT, 8.0, 0),
                ("Data Analyst", "FULL_TIME", (6.0, 10.0), "SQL, Python, Data Analysis, Excel", ALL, 7.0, 0)],
    "analytics": [("Decision Scientist", "FULL_TIME", (5.5, 7.5), "SQL, Python, Data Analysis, Aptitude", ALL, 6.5, 0),
                  ("Machine Learning Engineer", "FULL_TIME", (9.0, 16.0), "Python, Machine Learning, SQL", SOFTWARE + ["ECE"], 7.5, 0)],
    "core_ece": [("Hardware Engineer", "FULL_TIME", (8.0, 16.0), "Embedded Systems, C, Computer Networks", ["ECE", "EEE"], 7.5, 0),
                 ("Embedded Software Engineer", "FULL_TIME", (7.0, 12.0), "Embedded Systems, C++, Python", ["ECE", "EEE", "CSE"], 7.0, 0)],
    "core_mech": [("Graduate Engineer Trainee", "FULL_TIME", (4.5, 7.0), "AutoCAD, Communication", ["MECH", "CIVIL", "EEE"], 6.5, 0),
                  ("Design Engineer", "FULL_TIME", (5.0, 8.0), "AutoCAD, MATLAB", ["MECH", "EEE"], 7.0, 0),
                  ("Site Engineer", "FULL_TIME", (4.0, 6.0), "STAAD Pro, AutoCAD", ["CIVIL"], 6.0, 1),
                  ("Electrical Engineer Trainee", "FULL_TIME", (4.5, 7.0), "MATLAB, Communication", ["EEE", "ECE"], 6.5, 0)],
}
KIND = {"Capgemini": "service", "Cognizant": "service", "HCLTech": "service", "Tech Mahindra": "service", "Deloitte": "analytics",
        "IBM": "service", "Microsoft": "product", "Google": "product", "Oracle": "product", "Zoho": "product", "Freshworks": "product",
        "Salesforce": "product", "Adobe": "product", "Flipkart": "product", "Paytm": "product", "PhonePe": "product",
        "Goldman Sachs": "finance", "JP Morgan Chase": "finance", "Mu Sigma": "analytics", "LTIMindtree": "service",
        "Mphasis": "service", "Hexaware": "service", "Qualcomm": "core_ece", "Texas Instruments": "core_ece", "Bosch": "core_ece",
        "Larsen and Toubro": "core_mech", "Tata Steel": "core_mech", "Ashok Leyland": "core_mech", "Siemens": "core_ece",
        "Schneider Electric": "core_mech"}
ROUNDS = {"service": [["Online test", "Technical interview", "HR interview"], ["Aptitude test", "Technical and HR interview"]],
          "product": [["Coding round", "Technical interview 1", "Technical interview 2", "HR interview"], ["Online assessment", "Technical interview", "Managerial interview"]],
          "finance": [["Online assessment", "Technical interview", "HR interview"]],
          "analytics": [["Aptitude test", "Case study", "HR interview"], ["Online test", "Technical interview", "HR interview"]],
          "core_ece": [["Online test", "Technical interview", "HR interview"]],
          "core_mech": [["Aptitude test", "Group discussion", "Technical interview", "HR interview"], ["Written test", "Technical and HR interview"]]}
BENEFITS = ["Health insurance", "Relocation support", "Learning budget", "Joining bonus", "Transport", "Work from home",
            "Stock options", "Free meals", "Gym", "Paid certifications"]
QUESTIONS = [("Are you willing to relocate to any of our locations?", "YES_NO", None),
             ("Preferred work location", "CHOICE", "Bengaluru|Hyderabad|Chennai|Pune|Any"),
             ("Link to your best project (GitHub or portfolio)", "TEXT", None),
             ("Why do you want to join us?", "TEXT", None),
             ("Do you have any certification relevant to this role?", "YES_NO", None)]
VENUES = ["Seminar hall, Block A", "Seminar hall, Block C", "Placement cell", "Conference room, Block B", "Computer lab 3"]

# ------------------------------------------------------------------ students
FIRST = ["Aarav", "Aditya", "Akhil", "Anil", "Arjun", "Bharath", "Charan", "Deepak", "Ganesh", "Harsha", "Jagadeesh", "Karthik",
         "Kiran", "Krishna", "Lokesh", "Mahesh", "Manoj", "Naveen", "Nikhil", "Pavan", "Praveen", "Rahul", "Rakesh", "Ravi",
         "Sai", "Sandeep", "Santhosh", "Srikanth", "Surya", "Teja", "Varun", "Venkat", "Vijay", "Vinay", "Vishnu", "Yaswanth",
         "Aishwarya", "Akshaya", "Ananya", "Anusha", "Bhavana", "Chandana", "Deepika", "Divya", "Gayathri", "Harika", "Jahnavi",
         "Keerthi", "Lahari", "Lakshmi", "Meghana", "Mounika", "Navya", "Pooja", "Pranavi", "Priya", "Ramya", "Sahithi", "Sindhu",
         "Sneha", "Sravani", "Swathi", "Tejaswini", "Vaishnavi", "Varsha", "Yamini"]
LAST = ["Reddy", "Naidu", "Chowdary", "Rao", "Varma", "Sharma", "Kumar", "Prasad", "Murthy", "Patel", "Raju", "Goud",
        "Yadav", "Shetty", "Iyer", "Nair", "Pillai", "Gupta", "Sastry", "Babu"]
SKILLS = {
    "CSE": ["Java", "Python", "C++", "SQL", "Data Structures and Algorithms", "Spring Boot", "React", "JavaScript", "Git",
            "OOP", "Operating Systems", "Machine Learning", "Docker", "REST APIs", "HTML and CSS", "AWS", "Microservices"],
    "IT": ["Java", "Python", "SQL", "JavaScript", "React", "Angular", "Git", "HTML and CSS", "Node.js", "Data Analysis",
           "Data Structures and Algorithms", "Spring Boot", "Linux", "Computer Networks", "Software Testing"],
    "ECE": ["C", "C++", "Embedded Systems", "Python", "MATLAB", "Computer Networks", "Java", "SQL", "Linux", "Machine Learning"],
    "EEE": ["MATLAB", "C", "Python", "Embedded Systems", "AutoCAD", "Java", "SQL", "Communication"],
    "MECH": ["AutoCAD", "MATLAB", "Python", "Communication", "SQL", "Data Analysis"],
    "CIVIL": ["AutoCAD", "STAAD Pro", "Communication", "Data Analysis", "Python"],
}


def q(v):
    """SQL literal"""
    if v is None:
        return "NULL"
    if isinstance(v, bool):
        return "b'1'" if v else "b'0'"
    if isinstance(v, (int, float)):
        return str(round(v, 2)) if isinstance(v, float) else str(v)
    if isinstance(v, Raw):
        return v.sql
    return "'" + str(v).replace("\\", "\\\\").replace("'", "''") + "'"


class Raw:
    def __init__(self, sql):
        self.sql = sql


def day(n):
    """a date n days from the day the file is loaded"""
    return Raw(f"DATE_ADD(CURDATE(), INTERVAL {n} DAY)")


def at(n, hour=10):
    """a date-time n days from now (negative = in the past)"""
    return Raw(f"TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL {n} DAY), '{hour:02d}:{random.choice([0, 15, 30, 45]):02d}:00')")


def insert(table, cols, rows):
    if not rows:
        return ""
    out = [f"INSERT IGNORE INTO {table} ({', '.join(cols)}) VALUES"]
    out.append(",\n".join(" (" + ", ".join(q(v) for v in r) + ")" for r in rows) + ";\n")
    return "\n".join(out)


# ------------------------------------------------------------------ build the students
students = []
used = set()
for i in range(180):
    sid = 1101 + i
    branch = BRANCHES[i % 6] if i < 150 else random.choice(["CSE", "IT", "ECE"])
    while True:
        first, last = random.choice(FIRST), random.choice(LAST)
        email = f"{first.lower()}.{last.lower()}@example.com"
        if email not in used:
            used.add(email)
            break
    cgpa = round(min(9.8, max(5.6, random.gauss(7.6, 0.85))), 1)
    backlogs = 0 if cgpa >= 7 or random.random() < 0.7 else random.choice([1, 1, 2])
    tenth = round(min(99.0, max(60.0, random.gauss(84, 8))), 1)
    twelfth = round(min(98.0, max(58.0, random.gauss(81, 9))), 1)
    pool = SKILLS[branch]
    skills = random.sample(pool, k=random.randint(3, min(6, len(pool))))
    year = 2027 if i < 165 else 2028
    status = "VERIFIED" if random.random() < 0.86 else random.choice(["PENDING", "PENDING", "REJECTED"])
    remarks = {"VERIFIED": "Checked with the marks memo", "PENDING": None, "REJECTED": "12th marks memo missing, please upload"}[status]
    students.append(dict(id=sid, roll=f"23000{31000 + i}", name=f"{first} {last}", email=email,
                         phone=f"9{random.randint(100000000, 999999999)}", branch=branch, year=year, cgpa=cgpa,
                         backlogs=backlogs, tenth=tenth, twelfth=twelfth, skills=", ".join(skills), status=status,
                         remarks=remarks, created=-random.randint(60, 120), placed=None))

# ------------------------------------------------------------------ build the drives
drives = []
statuses = ["COMPLETED"] * 18 + ["CLOSED"] * 10 + ["OPEN"] * 28 + ["DRAFT"] * 4
company_ids = {}
for n, (name, industry, city) in enumerate(COMPANIES):
    company_ids[name] = 111 + n
for n in range(60):
    did = 211 + n
    cname = COMPANIES[n % 30][0]
    kind = KIND[cname]
    role, jtype, (lo, hi), skills, branches, mincg, maxbl = random.choice(ROLES[kind])
    status = statuses[n]
    pkg = round(random.uniform(lo, hi), 1)
    base = round(pkg * random.uniform(0.75, 0.9), 1)
    if status == "COMPLETED":
        last, ddate = -random.randint(15, 70), None
    elif status == "CLOSED":
        last, ddate = -random.randint(2, 12), None
    elif status == "OPEN":
        last, ddate = random.randint(3, 40), None
    else:
        last, ddate = random.randint(30, 60), None
    rounds = random.choice(ROUNDS[kind])
    nq = random.choice([0, 1, 1, 2])
    questions = random.sample(QUESTIONS, nq)
    drives.append(dict(id=did, company=cname, cid=company_ids[cname], kind=kind, role=role, jtype=jtype, pkg=pkg, base=base,
                       stipend=random.choice([15000, 20000, 25000, 30000]) if jtype == "INTERNSHIP_PPO" else None,
                       bonus=random.choice([None, None, 50000, 100000, 200000]) if pkg > 8 else None,
                       bond=random.choice([None, None, 12, 24]) if kind in ("service", "core_mech") else None,
                       mincg=mincg, maxbl=maxbl, year=2027, min10=random.choice([None, 60.0, 70.0]) if kind != "product" else 75.0,
                       min12=random.choice([None, 60.0]), skills=skills, branches=branches, allowPlaced=pkg >= 12,
                       last=last, status=status, rounds=rounds, questions=questions,
                       benefits=random.sample(BENEFITS, random.randint(1, 4)), openings=random.choice([5, 10, 20, 40, 60, 100]),
                       city=city if random.random() < 0.7 else random.choice(["Bengaluru", "Hyderabad", "Chennai", "Pune"]),
                       mode=random.choice(["ON_SITE", "ON_SITE", "HYBRID", "REMOTE"])))


def eligible(s, d):
    return (s["status"] == "VERIFIED" and s["branch"] in d["branches"] and s["year"] == d["year"]
            and s["cgpa"] >= d["mincg"] and s["backlogs"] <= d["maxbl"]
            and (d["min10"] is None or s["tenth"] >= d["min10"]) and (d["min12"] is None or s["twelfth"] >= d["min12"]))


# ------------------------------------------------------------------ applications through the rounds
apps, answers, history = [], [], []
app_id, ans_id, hist_id = 401, 40001, 400001
recruiters = ["recruiter@example.com", "placement.officer@example.com", "faculty@example.com"]

# completed drives first (oldest first), so that a placed student is skipped later
order = sorted(drives, key=lambda d: (["COMPLETED", "CLOSED", "OPEN", "DRAFT"].index(d["status"]), d["last"]))
for d in order:
    if d["status"] == "DRAFT":
        continue
    pool = [s for s in students if eligible(s, d) and (s["placed"] is None or d["allowPlaced"])]
    share = {"COMPLETED": 0.55, "CLOSED": 0.5, "OPEN": 0.3}[d["status"]]
    chosen = random.sample(pool, int(len(pool) * share))
    nrounds = len(d["rounds"])
    offers_left = max(2, min(d["openings"] // 5 + 2, len(chosen) // 3))
    # stronger candidates first, so they reach the later rounds
    chosen.sort(key=lambda s: -(s["cgpa"] + random.uniform(-0.8, 0.8)))
    for rank, s in enumerate(chosen):
        applied = d["last"] - random.randint(2, 18)
        if d["status"] == "OPEN":
            applied = min(applied, -1)
        # how far the candidate got
        if d["status"] == "COMPLETED":
            if offers_left > 0 and rank < len(chosen) * 0.5 and (s["placed"] is None or d["allowPlaced"]):
                reached, outcome = nrounds, "SELECTED"
                offers_left -= 1
            else:
                reached = random.randint(1, nrounds)
                outcome = "REJECTED" if random.random() < 0.93 else "WITHDRAWN"
        elif d["status"] == "CLOSED":
            reached = random.randint(1, nrounds)
            outcome = "IN_PROCESS" if random.random() < 0.7 else "REJECTED"
        else:
            reached = 0 if random.random() < 0.65 else 1
            outcome = "APPLIED" if reached == 0 else "IN_PROCESS"
        if outcome == "WITHDRAWN":
            reached = 0
        offer = None
        responded = None
        if outcome == "SELECTED":
            offer = "ACCEPTED" if s["placed"] is None and random.random() < 0.85 else "DECLINED"
            if offer == "ACCEPTED":
                s["placed"] = (d["company"], d["pkg"], d["last"] + 10 + nrounds)
        rname = d["rounds"][reached - 1] if reached >= 1 else None
        remarks = {"SELECTED": "Cleared all rounds", "REJECTED": f"Did not clear the {rname.lower() if rname else 'screening'}",
                   "WITHDRAWN": "Withdrew the application", "IN_PROCESS": None, "APPLIED": None}[outcome]
        t = applied
        steps = [(None, "Applied", s["email"], t)]
        prev = "Applied"
        for r in range(1, reached + 1):
            t += random.randint(1, 3)
            stage = f"Round {r}: {d['rounds'][r - 1]}"
            steps.append((prev, stage, random.choice(recruiters), t))
            prev = stage
        if outcome == "SELECTED":
            t += 1
            steps.append((prev, "Selected (offer)", random.choice(recruiters), t))
            prev = "Selected (offer)"
            t += 1
            steps.append((prev, "Offer accepted" if offer == "ACCEPTED" else "Offer declined", s["email"], t))
        elif outcome == "REJECTED":
            t += random.randint(1, 2)
            steps.append((prev, "Rejected", random.choice(recruiters), t))
        elif outcome == "WITHDRAWN":
            t += 1
            steps.append((prev, "Withdrawn", s["email"], t))
        if d["status"] == "OPEN":
            t = min(t, 0)
        updated = steps[-1][3]
        apps.append([app_id, s["id"], d["id"], s["name"], s["roll"], s["email"], s["phone"], s["branch"], s["year"], s["cgpa"],
                     s["backlogs"], s["tenth"], s["twelfth"], s["skills"], None, None, d["company"], d["role"], d["jtype"], d["pkg"],
                     outcome, reached, rname, offer, at(updated, 17) if offer else None, remarks, at(applied, 9 + rank % 8),
                     at(min(updated, 0) if d["status"] == "OPEN" else updated, 16)])
        for (frm, to, by, when) in steps:
            history.append([hist_id, app_id, frm, to, None if to != "Rejected" else remarks, by,
                            at(min(when, 0) if d["status"] == "OPEN" else when, 11)])
            hist_id += 1
        for qn, (text, qtype, opts) in enumerate(d["questions"], start=1):
            ans = {"YES_NO": random.choice(["Yes", "Yes", "No"]), "CHOICE": random.choice((opts or "Any").split("|")),
                   "TEXT": "https://github.com/" + s["email"].split("@")[0].replace(".", "-") + "/portfolio"
                   if "Link" in text else "To learn from experienced engineers and grow with the company."}[qtype]
            answers.append([ans_id, app_id, d["id"] * 10 + qn, qn, text, ans])
            ans_id += 1
        app_id += 1

# ------------------------------------------------------------------ write the file
sql = ["""-- University Placement Management System - LARGE demo data (optional), generated by generate-demo-data.py
-- Run it AFTER the services have started once (they create the tables), in MySQL Workbench
-- (File > Open SQL Script > this file > Execute) or with load-demo-data.bat. It can be run again at any time:
-- it first removes its own rows (the id ranges below), so the dates move with the day you load it.
-- Ids: companies 111-140, drives 211-270, students 1101-1280, applications 401+, history 400001+.
-- Every e-mail address is @example.com: such addresses never receive e-mail (the portal skips them).
-- Login accounts for these students: set DEMO_PASSWORD in wipro-local.properties, then
-- Admin > Users > "Create demo logins" (no password is stored in this file).

SET @OLD_FK = @@FOREIGN_KEY_CHECKS;
SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM placement_application_db.application_history WHERE history_id >= 400001;
DELETE FROM placement_application_db.application_answers WHERE answer_id >= 40001;
DELETE FROM placement_application_db.applications WHERE application_id BETWEEN 401 AND 99999;
DELETE FROM placement_application_db.placement_records WHERE student_id BETWEEN 1101 AND 1280;
DELETE FROM placement_company_db.drive_questions WHERE drive_id BETWEEN 211 AND 270;
DELETE FROM placement_company_db.drive_rounds WHERE drive_id BETWEEN 211 AND 270;
DELETE FROM placement_company_db.drive_benefits WHERE drive_id BETWEEN 211 AND 270;
DELETE FROM placement_company_db.drive_branches WHERE drive_id BETWEEN 211 AND 270;
DELETE FROM placement_company_db.drives WHERE drive_id BETWEEN 211 AND 270;
DELETE FROM placement_company_db.companies WHERE company_id BETWEEN 111 AND 140;
DELETE FROM placement_student_db.notifications WHERE student_id BETWEEN 1101 AND 1280;
DELETE FROM placement_student_db.students WHERE student_id BETWEEN 1101 AND 1280;
SET FOREIGN_KEY_CHECKS = @OLD_FK;
"""]
sql.append("\n-- ---------- placement_company_db ----------\n")
sql.append(insert("placement_company_db.companies", ["company_id", "name", "industry", "website", "location", "description", "created_at"],
                  [[company_ids[n], n, ind, "https://www.example.com/careers/" + n.lower().replace(" ", "-"), city,
                    f"{n} recruits from the campus every year ({ind.lower()}).", Raw("NOW()")] for n, ind, city in COMPANIES]))
sql.append(insert("placement_company_db.drives",
                  ["drive_id", "company_id", "job_role", "job_type", "job_location", "work_mode", "openings", "joining_date", "description",
                   "package_lpa", "base_salary_lpa", "stipend_per_month", "joining_bonus", "bond_months", "min_cgpa", "max_backlogs",
                   "graduation_year", "min_tenth_percent", "min_twelfth_percent", "required_skills", "allow_placed_students",
                   "resume_required", "last_date_to_apply", "drive_date", "status", "created_at"],
                  [[d["id"], d["cid"], d["role"], d["jtype"], d["city"], d["mode"], d["openings"], day(d["last"] + 180),
                    f"{d['role']} at {d['company']}: {d['kind'].replace('_', ' ')} role for the 2027 batch. Training after joining.",
                    d["pkg"], d["base"], d["stipend"], d["bonus"], d["bond"], d["mincg"], d["maxbl"], d["year"], d["min10"], d["min12"],
                    d["skills"], d["allowPlaced"], True, day(d["last"]), day(d["last"] + 7) if d["status"] != "DRAFT" else None,
                    d["status"], Raw(f"DATE_ADD(NOW(), INTERVAL {min(d['last'] - 25, -1)} DAY)")] for d in drives]))
sql.append(insert("placement_company_db.drive_branches", ["drive_id", "branch"], [[d["id"], b] for d in drives for b in d["branches"]]))
sql.append(insert("placement_company_db.drive_benefits", ["drive_id", "benefit"], [[d["id"], b] for d in drives for b in d["benefits"]]))
sql.append(insert("placement_company_db.drive_rounds", ["round_id", "drive_id", "round_no", "name", "mode", "round_date", "venue"],
                  [[d["id"] * 10 + r, d["id"], r, name, "ONLINE" if any(w in name.lower() for w in ("online", "coding", "test", "assessment")) else "OFFLINE",
                    day(d["last"] + 6 + r) if d["status"] != "DRAFT" else None,
                    None if any(w in name.lower() for w in ("online", "coding")) else random.choice(VENUES)]
                   for d in drives for r, name in enumerate(d["rounds"], start=1)]))
sql.append(insert("placement_company_db.drive_questions", ["question_id", "drive_id", "question_no", "text", "type", "options", "required"],
                  [[d["id"] * 10 + n, d["id"], n, t, qt, o, qt != "TEXT" or "Link" in t] for d in drives
                   for n, (t, qt, o) in enumerate(d["questions"], start=1)]))
sql.append("\n-- ---------- placement_student_db ----------\n")
sql.append(insert("placement_student_db.students",
                  ["student_id", "roll_number", "full_name", "email", "phone", "branch", "graduation_year", "cgpa", "backlogs",
                   "tenth_percent", "twelfth_percent", "skills", "resume_link", "linkedin_url", "github_url", "verification_status",
                   "verification_remarks", "created_at", "updated_at"],
                  [[s["id"], s["roll"], s["name"], s["email"], s["phone"], s["branch"], s["year"], s["cgpa"], s["backlogs"], s["tenth"],
                    s["twelfth"], s["skills"], None, None, None, s["status"], s["remarks"], at(s["created"], 9), at(s["created"] + 5, 15)]
                   for s in students]))
sql.append("\n-- ---------- placement_application_db ----------\n")
sql.append(insert("placement_application_db.placement_records",
                  ["student_id", "student_name", "roll_number", "branch", "graduation_year", "placed", "company_name", "package_lpa",
                   "registered_at", "placed_at"],
                  [[s["id"], s["name"], s["roll"], s["branch"], s["year"], s["placed"] is not None,
                    s["placed"][0] if s["placed"] else None, s["placed"][1] if s["placed"] else None, at(s["created"], 9),
                    at(min(s["placed"][2], -1), 17) if s["placed"] else None] for s in students]))
APP_COLS = ["application_id", "student_id", "drive_id", "student_name", "roll_number", "email", "phone", "branch", "graduation_year",
            "cgpa", "backlogs", "tenth_percent", "twelfth_percent", "skills", "resume_id", "resume_title", "company_name", "job_role",
            "job_type", "package_lpa", "status", "current_round", "current_round_name", "offer_status", "offer_responded_at", "remarks",
            "applied_at", "updated_at"]
for i in range(0, len(apps), 200):
    sql.append(insert("placement_application_db.applications", APP_COLS, apps[i:i + 200]))
for i in range(0, len(answers), 300):
    sql.append(insert("placement_application_db.application_answers",
                      ["answer_id", "application_id", "question_id", "question_no", "question_text", "answer"], answers[i:i + 300]))
for i in range(0, len(history), 400):
    sql.append(insert("placement_application_db.application_history",
                      ["history_id", "application_id", "from_stage", "to_stage", "remarks", "changed_by", "changed_at"], history[i:i + 400]))

placed = sum(1 for s in students if s["placed"])
sql.append(f"\n-- {len(COMPANIES)} companies, {len(drives)} drives, {len(students)} students, {len(apps)} applications, "
           f"{len(history)} history rows, {placed} students placed.\n")
with open(OUT, "w", encoding="utf-8", newline="\n") as f:
    f.write("\n".join(sql))
print(f"{OUT}: {len(apps)} applications, {placed} placed, {sum(1 for d in drives if d['status'] == 'OPEN')} open drives")
