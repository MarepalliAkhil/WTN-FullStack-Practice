package com.wipro.placement.application.assistant;

import com.wipro.placement.application.client.DriveDto;
import com.wipro.placement.application.client.ResumeDto;
import com.wipro.placement.application.client.StudentDto;
import com.wipro.placement.application.dto.ApplicationView;
import com.wipro.placement.application.dto.EligibilityCheck;
import com.wipro.placement.application.dto.FeedResponse;
import com.wipro.placement.application.dto.MyApplicationView;
import com.wipro.placement.application.dto.ReportSummary;
import com.wipro.placement.application.entity.ApplicationStatus;
import com.wipro.placement.application.entity.OfferStatus;
import com.wipro.placement.application.security.AuthUser;
import com.wipro.placement.application.service.ApplicationService;
import com.wipro.placement.application.service.FeedService;
import com.wipro.placement.application.service.RemoteLookup;
import com.wipro.placement.application.service.ReportService;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

// The placement assistant of the student portal. It answers from the application's own data:
//   the student's profile, the open drives with the eligibility checklist, the student's applications and
//   rounds, the placement statistics, and the skills the drives ask for (with a learning plan).
// It works without any outside service. When GEMINI_API_KEY is set, questions it cannot answer from the data
// (general or learning questions) go to Gemini together with a summary of the same data.
@Service
public class AssistantService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    // first words of company names that are also ordinary words ("Tech Mahindra": "tech skills" is not about it)
    private static final Set<String> COMMON_WORDS = Set.of("tech", "data", "global", "digital", "info", "the", "new",
            "smart", "bank", "first", "united", "general", "national", "my", "open", "best", "top");

    enum Intent {
        GREETING, THANKS, COMPANY, OFFER, APPLICATIONS, DEADLINES, SALARY, ELIGIBLE, JOBS, PROFILE, RESUME,
        STATISTICS, INTERVIEW, SKILLS, UNKNOWN
    }

    public record Reply(String answer, List<String> suggestions, String source) {
    }

    private final FeedService feedService;
    private final ApplicationService applicationService;
    private final ReportService reportService;
    private final RemoteLookup remote;
    private final GeminiClient gemini;
    private final Clock clock;

    public AssistantService(FeedService feedService, ApplicationService applicationService, ReportService reportService,
                            RemoteLookup remote, GeminiClient gemini, Clock clock) {
        this.feedService = feedService;
        this.applicationService = applicationService;
        this.reportService = reportService;
        this.remote = remote;
        this.gemini = gemini;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ the data of one question
    // Each part is read only when the answer needs it, and at most once.
    final class Context {
        final AuthUser user;
        private final Map<String, Object> cache = new LinkedHashMap<>();

        Context(AuthUser user) {
            this.user = user;
        }

        @SuppressWarnings("unchecked")
        private <T> T once(String key, Supplier<T> load) {
            return (T) cache.computeIfAbsent(key, k -> load.get());
        }

        StudentDto student() {
            return once("student", () -> remote.student(user.getStudentId()));
        }

        FeedResponse feed() {
            return once("feed", () -> feedService.feed(user));
        }

        List<FeedResponse.Item> open() {
            return feed().items();
        }

        List<MyApplicationView> mine() {
            return once("mine", () -> applicationService.mine(user));
        }

        ReportSummary stats() {
            return once("stats", reportService::summary);
        }

        List<ResumeDto> resumes() {
            return once("resumes", remote::myResumes);
        }

        LocalDate today() {
            return LocalDate.now(clock);
        }
    }

    public Reply chat(AuthUser user, String message) {
        String q = message == null ? "" : message.trim();
        Context c = new Context(user);
        Intent intent = intent(q, c);
        return switch (intent) {
            case GREETING -> greeting(c);
            case THANKS -> new Reply("You're welcome! All the best for your placements. Ask me anything else.",
                    List.of("Which jobs am I eligible for?", "What skills should I learn?"), "built-in");
            case COMPANY -> company(c, q);
            case OFFER -> offers(c);
            case APPLICATIONS -> applications(c);
            case DEADLINES -> deadlines(c);
            case SALARY -> salary(c);
            case ELIGIBLE -> eligible(c);
            case JOBS -> jobs(c);
            case PROFILE -> profile(c);
            case RESUME -> resume(c);
            case STATISTICS -> statistics(c);
            case INTERVIEW -> interview(c, q);
            case SKILLS -> skills(c, q);
            case UNKNOWN -> unknown(c, q);
        };
    }

    // ------------------------------------------------------------------ understanding the question
    Intent intent(String question, Context c) {
        String q = " " + SkillCatalog.norm(question) + " ";
        if (q.isBlank()) {
            return Intent.GREETING;
        }
        if (has(q, " thank", " thanks ", " bye ")) {
            return Intent.THANKS;
        }
        if (has(q, "explain", "what is", "what are", "difference between", "how does", "how do i write")
                && !SkillCatalog.mentionedIn(question).isEmpty()) {
            // a learning question about a skill: Gemini explains it, else the built-in skill plan
            return gemini.enabled() ? Intent.UNKNOWN : Intent.SKILLS;
        }
        if (companyIn(question, c).isPresent() && !has(q, "statistic", "stats")) {
            return has(q, "interview", "prepare", "preparation", "round", "tips") && !has(q, "my application")
                    ? Intent.INTERVIEW : Intent.COMPANY;
        }
        if (has(q, "prepare", "preparation", "tips") && has(q, "round", "interview")) {
            return Intent.INTERVIEW;
        }
        if (has(q, "offer", "placed", "selected", "accept")) {
            return Intent.OFFER;
        }
        if (has(q, "my application", "applications", "applied", "status", "shortlist", "my round", "next round",
                "result", "progress", "where am i")) {
            return Intent.APPLICATIONS;
        }
        if (has(q, "deadline", "last date", "closing", "close soon", "due", "expire", "soon")) {
            return Intent.DEADLINES;
        }
        if (has(q, "salary", "ctc", "lpa", "package", "highest paying", "best paying", "pay ", "stipend")
                && !has(q, "average", "statistic", "stats", "highest package", "placement")) {
            return Intent.SALARY;
        }
        if (has(q, "eligible", "eligibility", "can i apply", "qualify", "criteria", "why can t i", "not eligible")) {
            return Intent.ELIGIBLE;
        }
        if (has(q, "statistic", "stats", "placement rate", "percentage", "how many", "average", "highest package",
                "report", "trend", "record", "compare")) {
            return Intent.STATISTICS;
        }
        if (has(q, "interview", "hr round", "technical round", "coding round", "aptitude test", "group discussion",
                "tips", "crack")) {
            return Intent.INTERVIEW;
        }
        if (has(q, "skill", "learn", "improve", "roadmap", "course", "study", "prepare", "preparation", "missing",
                "upskill", "weak", "certification") || !SkillCatalog.mentionedIn(question).isEmpty()) {
            return Intent.SKILLS;
        }
        if (has(q, "job", "jobs", "drive", "drives", "opening", "openings", "vacanc", "hiring", "companies",
                "company", "opportunit", "post")) {
            return Intent.JOBS;
        }
        if (has(q, "resume", " cv ")) {
            return Intent.RESUME;
        }
        if (has(q, "profile", "my details", "cgpa", "backlog", "verified", "verification", "my data", "about me",
                "who am i", "my marks")) {
            return Intent.PROFILE;
        }
        if (has(q, " hi ", "hello", " hey ", " help ", "what can you do", "good morning", "good evening")) {
            return Intent.GREETING;
        }
        return Intent.UNKNOWN;
    }

    private static boolean has(String q, String... words) {
        for (String w : words) {
            if (q.contains(w)) {
                return true;
            }
        }
        return false;
    }

    // an open drive (or one of my applications) whose company is named in the question
    Optional<DriveDto> companyIn(String question, Context c) {
        String q = " " + SkillCatalog.norm(question) + " ";
        List<DriveDto> drives = new ArrayList<>();
        if (c.feed().available()) {
            c.open().forEach(i -> drives.add(i.drive()));
        }
        return drives.stream()
                .filter(d -> d.companyName() != null && d.companyName().length() > 1)
                .filter(d -> {
                    String name = SkillCatalog.norm(d.companyName());
                    String firstWord = name.split(" ")[0];
                    return q.contains(" " + name + " ") || (firstWord.length() >= 3 && !COMMON_WORDS.contains(firstWord)
                            && q.contains(" " + firstWord + " "));
                })
                // the role named too ("TCS digital") picks the right drive of that company
                .sorted(Comparator.comparing((DriveDto d) -> !q.contains(SkillCatalog.norm(d.jobRole()))))
                .findFirst();
    }

    // ------------------------------------------------------------------ answers
    private Reply greeting(Context c) {
        StudentDto s = c.student();
        String first = s.fullName() == null ? "" : " " + s.fullName().split(" ")[0];
        long eligible = c.feed().available() ? c.open().stream().filter(FeedResponse.Item::eligible).count() : 0;
        String answer = "Hi" + first + "! I'm your placement assistant. I answer from the placement portal's own data:\n"
                + "- **Jobs:** the open drives, which ones you are eligible for and why not\n"
                + "- **Your applications:** your round, what comes next, your offers\n"
                + "- **Statistics:** placement rate, packages, top recruiters, your branch\n"
                + "- **Skills:** the skills companies ask for, the ones you are missing and how to learn them\n"
                + "- **Interviews:** the rounds of a company and how to prepare\n\n"
                + (c.feed().available() ? "Right now there are **" + c.open().size() + " open drives** and you are eligible for **"
                + eligible + "**." : "The job posts are temporarily unavailable.");
        return new Reply(answer, List.of("Which jobs am I eligible for?", "Show my applications",
                "What skills should I learn?", "Placement statistics"), "built-in");
    }

    private Reply jobs(Context c) {
        if (!c.feed().available()) {
            return unavailable();
        }
        List<FeedResponse.Item> open = c.open();
        if (open.isEmpty()) {
            return new Reply("There are no open drives at the moment. You get a notification and an e-mail as soon as "
                    + "a drive you are eligible for is published.", List.of("What skills should I learn?", "Placement statistics"),
                    "built-in");
        }
        StringBuilder a = new StringBuilder("There are **" + open.size() + " open drives** (eligible first, then the "
                + "nearest last date):\n");
        open.stream().limit(10).forEach(i -> a.append("- ").append(line(i, c.today())).append('\n'));
        if (open.size() > 10) {
            a.append("…and ").append(open.size() - 10).append(" more on the **Jobs** page.\n");
        }
        if (c.feed().message() != null) {
            a.append('\n').append(c.feed().message());
        }
        String first = open.get(0).drive().companyName();
        return new Reply(a.toString().trim(), List.of("Which jobs am I eligible for?", "Tell me about " + first,
                "Which drives close soon?", "Highest paying jobs"), "built-in");
    }

    private Reply eligible(Context c) {
        if (!c.feed().available()) {
            return unavailable();
        }
        List<FeedResponse.Item> yes = c.open().stream().filter(FeedResponse.Item::eligible).toList();
        List<FeedResponse.Item> no = c.open().stream().filter(i -> !i.eligible()).toList();
        StringBuilder a = new StringBuilder();
        if (yes.isEmpty()) {
            a.append("You are not eligible for any open drive right now.\n");
        } else {
            a.append("You are eligible for **").append(yes.size()).append("** of ").append(c.open().size()).append(" open drives:\n");
            yes.forEach(i -> a.append("- ").append(line(i, c.today())).append('\n'));
        }
        if (!no.isEmpty()) {
            a.append("\nNot eligible (the reason):\n");
            no.stream().limit(8).forEach(i -> a.append("- **").append(title(i.drive())).append("**: ")
                    .append(reasons(i.checks())).append('\n'));
        }
        long applied = yes.stream().filter(i -> i.applicationId() != null).count();
        if (yes.size() > applied) {
            a.append("\nYou have not applied to ").append(yes.size() - applied)
                    .append(" of the drives you are eligible for yet: apply from the **Jobs** page.");
        }
        if (c.feed().message() != null) {
            a.append("\n\n").append(c.feed().message());
        }
        return new Reply(a.toString().trim(), List.of("Which drives close soon?", "What skills am I missing?",
                "Show my applications"), "built-in");
    }

    private Reply company(Context c, String q) {
        DriveDto d = companyIn(q, c).orElseThrow();
        FeedResponse.Item item = c.open().stream().filter(i -> i.drive().driveId().equals(d.driveId())).findFirst().orElse(null);
        StringBuilder a = new StringBuilder("**" + title(d) + "** (" + jobType(d.jobType()) + ")\n");
        a.append("- Package: ").append(pay(d)).append('\n');
        if (d.bondMonths() != null && d.bondMonths() > 0) {
            a.append("- Service agreement: ").append(d.bondMonths()).append(" months\n");
        }
        a.append("- Location: ").append(Objects.requireNonNullElse(d.jobLocation(), "not given"))
                .append(d.workMode() == null ? "" : " (" + d.workMode().replace('_', ' ').toLowerCase(Locale.ROOT) + ")")
                .append(d.openings() == null ? "" : ", " + d.openings() + " openings").append('\n');
        a.append("- Last date to apply: ").append(day(d.lastDateToApply())).append(" (").append(daysLeft(d.lastDateToApply(), c.today())).append(")\n");
        if (!d.roundList().isEmpty()) {
            a.append("- Selection process: ").append(d.roundList().stream().map(r -> r.roundNo() + ". " + r.name())
                    .collect(Collectors.joining(" → "))).append('\n');
        }
        List<String> required = SkillCatalog.parse(d.requiredSkills());
        if (!required.isEmpty()) {
            a.append("- Skills asked: ").append(String.join(", ", required)).append('\n');
        }
        if (d.benefits() != null && !d.benefits().isEmpty()) {
            a.append("- Benefits: ").append(String.join(", ", d.benefits())).append('\n');
        }
        if (item != null) {
            a.append('\n');
            if (item.applicationId() != null) {
                a.append("You have applied: **").append(item.applicationStage()).append("**.\n");
            } else if (item.eligible()) {
                a.append("✅ You are **eligible**: apply from the **Jobs** page before ").append(day(d.lastDateToApply())).append(".\n");
            } else {
                a.append("❌ You are **not eligible**: ").append(reasons(item.checks())).append(".\n");
            }
        }
        List<String> missing = missing(required, c.student());
        if (!missing.isEmpty()) {
            a.append("\nSkills to strengthen for this role: **").append(String.join(", ", missing)).append("**.");
        } else if (!required.isEmpty()) {
            a.append("\nYour skills match everything this drive asks for. 👍");
        }
        return new Reply(a.toString().trim(), List.of("How do I prepare for " + d.companyName() + "?",
                "Which jobs am I eligible for?", "Show my applications"), "built-in");
    }

    private Reply applications(Context c) {
        List<MyApplicationView> mine = c.mine();
        if (mine.isEmpty()) {
            return new Reply("You have not applied to any drive yet. Ask me \"Which jobs am I eligible for?\" to start.",
                    List.of("Which jobs am I eligible for?", "What skills should I learn?"), "built-in");
        }
        Map<ApplicationStatus, Long> count = mine.stream()
                .collect(Collectors.groupingBy(m -> m.application().status(), LinkedHashMap::new, Collectors.counting()));
        StringBuilder a = new StringBuilder("You have **" + mine.size() + " application" + (mine.size() == 1 ? "" : "s") + "**: "
                + count.entrySet().stream().map(e -> e.getValue() + " " + status(e.getKey())).collect(Collectors.joining(", ")) + ".\n");
        for (MyApplicationView m : mine) {
            ApplicationView v = m.application();
            a.append("- **").append(v.companyName()).append(" - ").append(v.jobRole()).append("**: ").append(v.stage());
            next(m).ifPresent(n -> a.append(". ").append(n));
            a.append('\n');
        }
        return new Reply(a.toString().trim(), List.of("Do I have an offer?", "How do I prepare for my next round?",
                "Which jobs am I eligible for?"), "built-in");
    }

    private Optional<String> next(MyApplicationView m) {
        ApplicationView v = m.application();
        if (v.status() == ApplicationStatus.APPLIED) {
            return Optional.of("Waiting to be shortlisted");
        }
        if (v.status() == ApplicationStatus.IN_PROCESS) {
            return m.rounds().stream().filter(r -> Objects.equals(r.roundNo(), v.currentRound())).findFirst()
                    .map(r -> "Now: " + r.name() + (r.roundDate() == null ? "" : " on " + day(r.roundDate()))
                            + (r.venue() == null ? "" : " at " + r.venue())
                            + (m.rounds().size() > v.currentRound() ? " (round " + v.currentRound() + " of " + m.rounds().size() + ")" : " (last round)"));
        }
        if (v.status() == ApplicationStatus.SELECTED && v.offerStatus() == OfferStatus.PENDING) {
            return Optional.of("Accept or decline the offer on **My applications**");
        }
        return Optional.empty();
    }

    private Reply offers(Context c) {
        List<ApplicationView> offers = c.mine().stream().map(MyApplicationView::application)
                .filter(v -> v.status() == ApplicationStatus.SELECTED).toList();
        if (offers.isEmpty()) {
            long active = c.mine().stream().filter(m -> m.application().status() == ApplicationStatus.IN_PROCESS
                    || m.application().status() == ApplicationStatus.APPLIED).count();
            return new Reply("No offer yet. You have " + active + " application" + (active == 1 ? "" : "s")
                    + " still in progress. Keep preparing: every round you clear brings you closer!",
                    List.of("Show my applications", "How do I prepare for interviews?", "What skills should I learn?"), "built-in");
        }
        StringBuilder a = new StringBuilder("Congratulations! 🎉 Your offers:\n");
        for (ApplicationView v : offers) {
            a.append("- **").append(v.companyName()).append(" - ").append(v.jobRole()).append("**, ")
                    .append(v.packageLpa() == null ? "" : v.packageLpa() + " LPA, ")
                    .append(switch (v.offerStatus() == null ? OfferStatus.PENDING : v.offerStatus()) {
                        case PENDING -> "waiting for your answer: accept or decline it on **My applications**";
                        case ACCEPTED -> "accepted";
                        case DECLINED -> "declined";
                    }).append('\n');
        }
        return new Reply(a.toString().trim(), List.of("Show my applications", "Placement statistics"), "built-in");
    }

    private Reply deadlines(Context c) {
        if (!c.feed().available()) {
            return unavailable();
        }
        List<FeedResponse.Item> soon = c.open().stream()
                .sorted(Comparator.comparing(i -> i.drive().lastDateToApply())).limit(8).toList();
        if (soon.isEmpty()) {
            return new Reply("There are no open drives right now.", List.of("Placement statistics"), "built-in");
        }
        StringBuilder a = new StringBuilder("Drives by last date to apply:\n");
        for (FeedResponse.Item i : soon) {
            a.append("- **").append(title(i.drive())).append("**: ").append(day(i.drive().lastDateToApply()))
                    .append(" (").append(daysLeft(i.drive().lastDateToApply(), c.today())).append(")")
                    .append(i.applicationId() != null ? " · applied" : i.eligible() ? " · ✅ eligible, not applied yet" : " · not eligible")
                    .append('\n');
        }
        return new Reply(a.toString().trim(), List.of("Which jobs am I eligible for?", "Highest paying jobs"), "built-in");
    }

    private Reply salary(Context c) {
        if (!c.feed().available()) {
            return unavailable();
        }
        List<FeedResponse.Item> byPay = c.open().stream()
                .sorted(Comparator.comparing((FeedResponse.Item i) -> i.drive().packageLpa() == null ? 0 : i.drive().packageLpa()).reversed())
                .limit(8).toList();
        StringBuilder a = new StringBuilder("Open drives by package (highest first):\n");
        byPay.forEach(i -> a.append("- ").append(line(i, c.today())).append('\n'));
        OptionalDoubleText avg = new OptionalDoubleText(c.open().stream().map(i -> i.drive().packageLpa())
                .filter(Objects::nonNull).mapToDouble(Double::doubleValue).average());
        a.append("\nAverage package of the open drives: **").append(avg).append("**.");
        return new Reply(a.toString().trim(), List.of("Which jobs am I eligible for?", "Placement statistics",
                "What skills do the top companies ask for?"), "built-in");
    }

    private Reply profile(Context c) {
        StudentDto s = c.student();
        StringBuilder a = new StringBuilder("**" + s.fullName() + "** (" + s.rollNumber() + ")\n");
        a.append("- ").append(s.branch()).append(", batch ").append(s.graduationYear()).append('\n');
        a.append("- CGPA ").append(s.cgpa()).append(", backlogs ").append(s.backlogs()).append('\n');
        if (s.tenthPercent() != null || s.twelfthPercent() != null) {
            a.append("- 10th: ").append(s.tenthPercent() == null ? "-" : s.tenthPercent() + " %")
                    .append(", 12th / diploma: ").append(s.twelfthPercent() == null ? "-" : s.twelfthPercent() + " %").append('\n');
        }
        a.append("- Skills: ").append(s.skills() == null || s.skills().isBlank() ? "none added yet" : s.skills()).append('\n');
        a.append("- Profile: **").append(s.verificationStatus()).append("**");
        if (!"VERIFIED".equals(s.verificationStatus())) {
            a.append(" (the placement cell must verify it before you can apply)");
        }
        List<ResumeDto> resumes = c.resumes();
        a.append("\n- Resumes: ").append(resumes.size()).append(resumes.isEmpty() ? " (upload one on the **Resumes** page)" : "");
        long applied = c.mine().size();
        a.append("\n- Applications: ").append(applied);
        return new Reply(a.toString(), List.of("What skills should I learn?", "Which jobs am I eligible for?",
                "How do I compare with my branch?"), "built-in");
    }

    private Reply resume(Context c) {
        List<ResumeDto> resumes = c.resumes();
        StringBuilder a = new StringBuilder();
        if (resumes.isEmpty()) {
            a.append("You have no resume yet. Upload a PDF (at most 2 MB) on the **Resumes** page: most drives need one.\n");
        } else {
            a.append("You have **").append(resumes.size()).append("** resume").append(resumes.size() == 1 ? "" : "s").append(": ")
                    .append(resumes.stream().map(ResumeDto::title).collect(Collectors.joining(", "))).append(". You choose one for each application.\n");
        }
        a.append("\nResume tips:\n- One page; your name, e-mail, phone, GitHub and LinkedIn at the top\n"
                + "- Projects with the stack and what you built, with links\n"
                + "- Put the skills the drive asks for first (keep a version per job type)\n"
                + "- CGPA, internships and certifications; no photo or long objective");
        return new Reply(a.toString(), List.of("What skills should I learn?", "Which jobs am I eligible for?"), "built-in");
    }

    private Reply statistics(Context c) {
        ReportSummary r = c.stats();
        StudentDto s = c.student();
        StringBuilder a = new StringBuilder("**Placement statistics**\n");
        a.append("- Placed: **").append(r.placedStudents()).append(" of ").append(r.totalStudents()).append("** students (")
                .append(r.placementPercentage()).append(" %)\n");
        a.append("- Highest package: ").append(r.highestPackageLpa() == null ? "-" : r.highestPackageLpa() + " LPA")
                .append(", average: ").append(r.averagePackageLpa() == null ? "-" : r.averagePackageLpa() + " LPA").append('\n');
        a.append("- Applications so far: ").append(r.totalApplications()).append(" (")
                .append(r.applicationsByStatus().entrySet().stream().filter(e -> e.getValue() > 0)
                        .map(e -> e.getValue() + " " + status(ApplicationStatus.valueOf(e.getKey()))).collect(Collectors.joining(", ")))
                .append(")\n");
        r.byBranch().stream().filter(b -> b.branch().equals(s.branch())).findFirst().ifPresent(b ->
                a.append("- Your branch ").append(b.branch()).append(": ").append(b.placed()).append(" of ").append(b.registered())
                        .append(" placed (").append(b.placementPercentage()).append(" %)\n"));
        if (!r.byCompany().isEmpty()) {
            a.append("- Top recruiters: ").append(r.byCompany().stream().limit(5)
                    .map(x -> x.companyName() + " (" + x.offers() + (x.offers() == 1 ? " offer" : " offers") + ")")
                    .collect(Collectors.joining(", "))).append('\n');
        }
        List<ReportSummary.BranchStats> best = r.byBranch().stream()
                .sorted(Comparator.comparingDouble(ReportSummary.BranchStats::placementPercentage).reversed()).limit(3).toList();
        if (!best.isEmpty()) {
            a.append("- Best branches: ").append(best.stream().map(b -> b.branch() + " " + b.placementPercentage() + " %")
                    .collect(Collectors.joining(", "))).append('\n');
        }
        if (c.feed().available()) {
            a.append("- Open drives now: ").append(c.open().size()).append(", eligible for you: ")
                    .append(c.open().stream().filter(FeedResponse.Item::eligible).count());
        }
        return new Reply(a.toString().trim(), List.of("Which jobs am I eligible for?", "What skills should I learn?",
                "Highest paying jobs"), "built-in");
    }

    private Reply interview(Context c, String q) {
        Optional<DriveDto> drive = companyIn(q, c);
        if (drive.isEmpty()) {
            // the next round of my own applications
            Optional<MyApplicationView> current = c.mine().stream()
                    .filter(m -> m.application().status() == ApplicationStatus.IN_PROCESS).findFirst();
            if (current.isPresent()) {
                MyApplicationView m = current.get();
                String round = m.application().currentRoundName();
                StringBuilder a = new StringBuilder("Your next round: **" + m.application().companyName() + " - "
                        + round + "**.\n\n").append(tips(round));
                return new Reply(a.toString().trim(), List.of("Show my applications", "What skills should I learn?"), "built-in");
            }
            return new Reply("**Typical rounds and how to prepare**\n" + tips("online test") + "\n" + tips("technical interview")
                    + "\n" + tips("hr interview"), List.of("Which jobs am I eligible for?", "What skills should I learn?"), "built-in");
        }
        DriveDto d = drive.get();
        StringBuilder a = new StringBuilder("**How to prepare for " + title(d) + "**\n");
        if (d.roundList().isEmpty()) {
            a.append("The rounds are not published yet.\n\n").append(tips("technical interview"));
        } else {
            for (DriveDto.Round r : d.roundList()) {
                a.append("\n**Round ").append(r.roundNo()).append(": ").append(r.name()).append("**")
                        .append(r.roundDate() == null ? "" : " (" + day(r.roundDate()) + ")").append('\n').append(tips(r.name()));
            }
        }
        List<String> missing = missing(SkillCatalog.parse(d.requiredSkills()), c.student());
        if (!missing.isEmpty()) {
            a.append("\nRevise first: **").append(String.join(", ", missing)).append("** (asked for this role, not on your profile).");
        }
        return new Reply(a.toString().trim(), List.of("Tell me about " + d.companyName(), "What skills should I learn?"), "built-in");
    }

    // tips for one round, from its name
    static String tips(String roundName) {
        String r = roundName == null ? "" : roundName.toLowerCase(Locale.ROOT);
        if (r.contains("hr")) {
            return "- Prepare a 1-minute introduction and \"why this company\"\n- Strengths, weaknesses, a challenge you solved (STAR)\n"
                    + "- Know your resume and the company; ask one good question at the end\n";
        }
        if (r.contains("group") || r.contains("gd")) {
            return "- Start or summarise the discussion; facts and examples\n- Listen, let others speak, stay calm\n";
        }
        if (r.contains("coding") || r.contains("online") || r.contains("test") || r.contains("assessment")
                || r.contains("aptitude") || r.contains("qualifier")) {
            return "- Aptitude: percentages, time and work, probability, puzzles (timed practice)\n"
                    + "- Coding: arrays, strings, hashing, sorting, two pointers; 2 problems a day\n"
                    + "- Read every question fully; attempt easy ones first\n";
        }
        if (r.contains("technical") || r.contains("interview") || r.contains("bar raiser") || r.contains("managerial")) {
            return "- Explain your projects: the problem, your part, the stack, what you would improve\n"
                    + "- Core subjects: OOP, DBMS / SQL, operating systems, computer networks\n"
                    + "- Write clean code on paper and say your thinking out loud\n";
        }
        return "- Read the round details on the drive page and revise the skills the drive asks for\n";
    }

    private Reply skills(Context c, String q) {
        List<SkillCatalog.Skill> asked = SkillCatalog.mentionedIn(q);
        if (!asked.isEmpty()) {
            SkillCatalog.Skill s = asked.get(0);
            StringBuilder a = new StringBuilder("**" + s.name() + "** (" + s.category() + ") is used for " + s.usedFor() + ".\n");
            if (c.feed().available()) {
                List<String> drives = c.open().stream()
                        .filter(i -> SkillCatalog.parse(i.drive().requiredSkills()).contains(s.name()))
                        .map(i -> title(i.drive())).toList();
                a.append(drives.isEmpty() ? "No open drive asks for it right now.\n"
                        : "Open drives that ask for it (" + drives.size() + "): " + String.join(", ", drives.stream().limit(6).toList()) + ".\n");
            }
            a.append("\n**4-step plan:**\n");
            for (int i = 0; i < s.plan().size(); i++) {
                a.append(i + 1).append(". ").append(s.plan().get(i)).append('\n');
            }
            a.append("\nFree resources: ").append(String.join(" · ", s.resources()));
            boolean have = SkillCatalog.parse(c.student().skills()).contains(s.name());
            if (!have) {
                a.append("\n\nWhen you know it, add **").append(s.name()).append("** to your skills on **My profile**.");
            }
            return new Reply(a.toString().trim(), List.of("What skills am I missing?", "Which jobs am I eligible for?"), "built-in");
        }
        // which skills the open drives ask for, and which of them the student is missing
        Map<String, Long> demand = new LinkedHashMap<>();
        if (c.feed().available()) {
            c.open().forEach(i -> SkillCatalog.parse(i.drive().requiredSkills())
                    .forEach(sk -> demand.merge(sk, 1L, Long::sum)));
        }
        List<Map.Entry<String, Long>> top = demand.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(10).toList();
        List<String> mine = SkillCatalog.parse(c.student().skills());
        StringBuilder a = new StringBuilder();
        a.append("Your skills: ").append(mine.isEmpty() ? "none added yet (add them on **My profile**)" : String.join(", ", mine)).append(".\n\n");
        if (top.isEmpty()) {
            a.append("No open drive lists skills right now. Strong all-round skills for placements: Data Structures and Algorithms, "
                    + "SQL, OOP, one language (Java or Python), Aptitude and Communication.");
            return new Reply(a.toString(), List.of("Learn Data Structures and Algorithms", "Learn SQL"), "built-in");
        }
        a.append("**Skills the open drives ask for** (number of drives):\n");
        top.forEach(e -> a.append("- ").append(e.getKey()).append(" (").append(e.getValue()).append(")")
                .append(mine.contains(e.getKey()) ? " ✅" : "").append('\n'));
        List<String> missing = top.stream().map(Map.Entry::getKey).filter(s -> !mine.contains(s)).limit(3).toList();
        if (missing.isEmpty()) {
            a.append("\nYou already have the most asked skills. Next: build a project with them and practise interviews.");
            return new Reply(a.toString().trim(), List.of("How do I prepare for interviews?", "Which jobs am I eligible for?"), "built-in");
        }
        a.append("\n**Learn next:**\n");
        for (String m : missing) {
            Optional<SkillCatalog.Skill> skill = SkillCatalog.find(m);
            a.append("- **").append(m).append("**: ").append(skill.map(s -> s.plan().get(0) + " → " + s.plan().get(s.plan().size() - 1)
                    + " (" + s.resources().get(0) + ")").orElse("search the official documentation and build a small project")).append('\n');
        }
        return new Reply(a.toString().trim(), missing.stream().map(m -> "Learn " + m).limit(3).toList(), "built-in");
    }

    private Reply unknown(Context c, String q) {
        if (gemini.enabled()) {
            Optional<String> answer = gemini.ask(systemPrompt(c), q);
            if (answer.isPresent()) {
                return new Reply(answer.get(), List.of("Which jobs am I eligible for?", "Show my applications",
                        "What skills should I learn?"), "gemini");
            }
            return new Reply("The AI service did not answer just now, so I can only answer from the placement data. "
                    + "Try one of these:", defaultSuggestions(), "built-in");
        }
        return new Reply("I answer questions about your placements from the portal's data. I didn't understand that one. Try:\n"
                + "- \"Which jobs am I eligible for?\"\n- \"Tell me about Infosys\"\n- \"Show my applications\"\n"
                + "- \"Placement statistics\"\n- \"What skills should I learn?\" or \"Learn SQL\"\n- \"How do I prepare for the HR interview?\"",
                defaultSuggestions(), "built-in");
    }

    private static List<String> defaultSuggestions() {
        return List.of("Which jobs am I eligible for?", "Show my applications", "Placement statistics",
                "What skills should I learn?");
    }

    // The data Gemini may use: this student's own data and overall numbers only
    String systemPrompt(Context c) {
        StudentDto s = c.student();
        StringBuilder p = new StringBuilder("You are the placement assistant of a university placement portal in India. "
                + "Answer the student's question briefly (at most 200 words), kindly and practically. Use the data below when it "
                + "is relevant; never invent drives, companies, dates or numbers that are not in it. If the question is about "
                + "learning, give a short plan and free resources.\n\n");
        p.append("STUDENT: ").append(s.fullName()).append(", ").append(s.branch()).append(", batch ").append(s.graduationYear())
                .append(", CGPA ").append(s.cgpa()).append(", backlogs ").append(s.backlogs()).append(", skills: ")
                .append(s.skills()).append(", profile ").append(s.verificationStatus()).append(".\n");
        if (c.feed().available()) {
            p.append("OPEN DRIVES:\n");
            c.open().stream().limit(25).forEach(i -> p.append("- ").append(title(i.drive())).append(", ").append(pay(i.drive()))
                    .append(", last date ").append(i.drive().lastDateToApply()).append(", skills: ").append(i.drive().requiredSkills())
                    .append(", eligible: ").append(i.eligible() ? "yes" : "no (" + reasons(i.checks()) + ")")
                    .append(i.applicationId() != null ? ", applied: " + i.applicationStage() : "").append('\n'));
        }
        p.append("MY APPLICATIONS:\n");
        c.mine().forEach(m -> p.append("- ").append(m.application().companyName()).append(" ").append(m.application().jobRole())
                .append(": ").append(m.application().stage()).append('\n'));
        ReportSummary r = c.stats();
        p.append("STATISTICS: ").append(r.placedStudents()).append(" of ").append(r.totalStudents()).append(" placed (")
                .append(r.placementPercentage()).append(" %), highest ").append(r.highestPackageLpa()).append(" LPA, average ")
                .append(r.averagePackageLpa()).append(" LPA.\nTODAY: ").append(c.today()).append('\n');
        return p.toString();
    }

    // ------------------------------------------------------------------ helpers
    private Reply unavailable() {
        return new Reply("The job posts are temporarily unavailable (Company Service is not answering). "
                + "I can still show your applications and the statistics.", List.of("Show my applications", "Placement statistics"),
                "built-in");
    }

    private static String line(FeedResponse.Item i, LocalDate today) {
        DriveDto d = i.drive();
        return "**" + title(d) + "** · " + pay(d) + " · apply by " + day(d.lastDateToApply()) + " (" + daysLeft(d.lastDateToApply(), today) + ")"
                + (i.applicationId() != null ? " · applied (" + i.applicationStage() + ")" : i.eligible() ? " · ✅ eligible" : " · ❌ not eligible");
    }

    private static String title(DriveDto d) {
        return d.companyName() + " - " + d.jobRole();
    }

    private static String pay(DriveDto d) {
        if (d.packageLpa() != null) {
            return trim(d.packageLpa()) + " LPA";
        }
        return d.stipendPerMonth() == null ? "package not given" : "stipend " + d.stipendPerMonth() + " / month";
    }

    private static String trim(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    private static String jobType(String t) {
        return switch (t == null ? "" : t) {
            case "INTERNSHIP" -> "internship";
            case "INTERNSHIP_PPO" -> "internship + pre-placement offer";
            default -> "full time";
        };
    }

    private static String reasons(List<EligibilityCheck> checks) {
        String r = checks.stream().filter(ch -> !ch.met()).map(ch -> ch.reason() != null ? ch.reason()
                : ch.criterion() + ": needs " + ch.required() + ", yours " + ch.yours()).collect(Collectors.joining("; "));
        return r.isEmpty() ? "-" : r;
    }

    private static String day(LocalDate d) {
        return d == null ? "-" : d.format(DAY);
    }

    private static String daysLeft(LocalDate d, LocalDate today) {
        if (d == null) {
            return "no date";
        }
        long n = ChronoUnit.DAYS.between(today, d);
        return n < 0 ? "closed" : n == 0 ? "today" : n == 1 ? "1 day left" : n + " days left";
    }

    private static String status(ApplicationStatus s) {
        return switch (s) {
            case APPLIED -> "applied";
            case IN_PROCESS -> "in the rounds";
            case SELECTED -> "selected";
            case REJECTED -> "not selected";
            case WITHDRAWN -> "withdrawn";
        };
    }

    // the required skills that are not in the student's skills
    static List<String> missing(List<String> required, StudentDto s) {
        Set<String> mine = Set.copyOf(SkillCatalog.parse(s.skills()));
        return required.stream().filter(r -> !mine.contains(r)).toList();
    }

    // "6.7 LPA" for an average that may be missing
    private record OptionalDoubleText(java.util.OptionalDouble value) {
        @Override
        public String toString() {
            return value.isPresent() ? trim(Math.round(value.getAsDouble() * 10) / 10.0) + " LPA" : "-";
        }
    }
}
