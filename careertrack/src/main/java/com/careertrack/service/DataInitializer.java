package com.careertrack.service;

import com.careertrack.entity.*;
import com.careertrack.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.util.Arrays;

@Component
@Profile("!prod")
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository profileRepository;

    @Autowired
    private JobApplicationRepository applicationRepository;

    @Autowired
    private InterviewRepository interviewRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private CertificationRepository certRepository;

    @Autowired
    private PreparationSessionRepository sessionRepository;

    @Autowired
    private AptitudeQuestionRepository questionRepository;

    @Autowired
    private CampusDriveRepository driveRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 1. Seed Admin
        if (!userRepository.findByEmail("admin@careertrack.com").isPresent()) {
            User admin = new User("Placement Administrator", "admin@careertrack.com", passwordEncoder.encode("admin123"), "ROLE_ADMIN");
            userRepository.save(admin);
        }

        // 2. Seed Demo Student
        User student;
        if (!userRepository.findByEmail("student@careertrack.com").isPresent()) {
            student = new User("Alex Morgan", "student@careertrack.com", passwordEncoder.encode("student123"), "ROLE_STUDENT");
            student = userRepository.save(student);

            StudentProfile profile = new StudentProfile(student, "21CS084", "+91 9000000000", "Computer Science & Engineering", 2025, 8.85);
            profile.setBio("Passionate Full-Stack Developer and algorithmic problem solver aspiring to build scalable software applications. Active Open-Source contributor.");
            profile.setLinkedinUrl("https://linkedin.com/in/alex-morgan-demo");
            profile.setGithubUrl("https://github.com/alex-morgan-demo");
            profileRepository.save(profile);
            student.setStudentProfile(profile);

            // Seed Skills
            skillRepository.save(new Skill(student, "Java", "Programming Languages", "Expert"));
            skillRepository.save(new Skill(student, "Spring Boot", "Web Technologies", "Advanced"));
            skillRepository.save(new Skill(student, "MySQL & Hibernate", "Databases & Cloud", "Advanced"));
            skillRepository.save(new Skill(student, "Data Structures & Algorithms", "Core Computer Science", "Advanced"));
            skillRepository.save(new Skill(student, "HTML5 / CSS3 / JavaScript", "Web Technologies", "Intermediate"));
            skillRepository.save(new Skill(student, "Docker & Git", "Databases & Cloud", "Intermediate"));

            // Seed Certifications
            Certification c1 = new Certification();
            c1.setStudent(student);
            c1.setTitle("Oracle Certified Professional: Java SE 11 Developer");
            c1.setIssuingOrganization("Oracle");
            c1.setIssueDate(LocalDate.now().minusMonths(4));
            c1.setCredentialId("OCP-JAVA-88421");
            c1.setCredentialUrl("https://oracle.com/verify");
            certRepository.save(c1);

            Certification c2 = new Certification();
            c2.setStudent(student);
            c2.setTitle("AWS Certified Cloud Practitioner");
            c2.setIssuingOrganization("Amazon Web Services");
            c2.setIssueDate(LocalDate.now().minusMonths(2));
            c2.setCredentialId("AWS-CCP-99120");
            c2.setCredentialUrl("https://aws.amazon.com/verification");
            certRepository.save(c2);

            // Seed Job Applications
            JobApplication app1 = new JobApplication();
            app1.setStudent(student);
            app1.setCompanyName("Google India");
            app1.setJobTitle("Software Engineer - University Graduate");
            app1.setJobDescription("Full-stack systems development, distributed computing, algorithms, and microservices architecture.");
            app1.setJobLocation("Bengaluru / Hyderabad");
            app1.setSalaryPackage("32 LPA");
            app1.setJobType("Full-time");
            app1.setStatus("Interview");
            app1.setAppliedDate(LocalDate.now().minusDays(18));
            app1.setDeadline(LocalDate.now().plusDays(10));
            app1.setNotes("Completed online coding challenge with 100% test cases passed. Technical round 1 scheduled.");
            applicationRepository.save(app1);

            JobApplication app2 = new JobApplication();
            app2.setStudent(student);
            app2.setCompanyName("Microsoft");
            app2.setJobTitle("Software Development Engineer (SDE-1)");
            app2.setJobDescription("Cloud infrastructure and developer productivity tools team.");
            app2.setJobLocation("Hyderabad");
            app2.setSalaryPackage("28 LPA");
            app2.setJobType("Full-time");
            app2.setStatus("Online Assessment");
            app2.setAppliedDate(LocalDate.now().minusDays(10));
            app2.setDeadline(LocalDate.now().plusDays(5));
            app2.setNotes("OA scheduled on Codility for 90 minutes covering Arrays, DP, and Graph Algorithms.");
            applicationRepository.save(app2);

            JobApplication app3 = new JobApplication();
            app3.setStudent(student);
            app3.setCompanyName("Amazon AWS");
            app3.setJobTitle("Software Development Engineer Intern");
            app3.setJobDescription("Scalable distributed cloud computing solutions.");
            app3.setJobLocation("Bengaluru");
            app3.setSalaryPackage("â‚¹80,000/month");
            app3.setJobType("Internship");
            app3.setStatus("Offer Received");
            app3.setAppliedDate(LocalDate.now().minusDays(45));
            app3.setDeadline(LocalDate.now().minusDays(15));
            app3.setNotes("Received formal offer letter! Final date to accept: end of month.");
            applicationRepository.save(app3);

            JobApplication app4 = new JobApplication();
            app4.setStudent(student);
            app4.setCompanyName("Atlassian");
            app4.setJobTitle("Associate Software Engineer");
            app4.setJobDescription("Collaboration software tools for modern agile teams.");
            app4.setJobLocation("Bengaluru");
            app4.setSalaryPackage("26 LPA");
            app4.setJobType("Full-time");
            app4.setStatus("Applied");
            app4.setAppliedDate(LocalDate.now().minusDays(5));
            app4.setNotes("Resume shortlisted for review by recruitment panel.");
            applicationRepository.save(app4);

            // Seed Interviews
            Interview int1 = new Interview();
            int1.setStudent(student);
            int1.setJobApplication(app1);
            int1.setCompanyName("Google India");
            int1.setJobPosition("Software Engineer");
            int1.setInterviewDate(LocalDate.now().plusDays(2));
            int1.setInterviewTime("02:30 PM");
            int1.setInterviewRound("Technical Round 1");
            int1.setInterviewMode("Online - Google Meet");
            int1.setMeetingLink("https://meet.google.com/abc-careertrack-demo");
            int1.setNotes("Focus on Binary Trees, Dynamic Programming, and Graph Traversals.");
            int1.setStatus("Scheduled");
            interviewRepository.save(int1);

            Interview int2 = new Interview();
            int2.setStudent(student);
            int2.setJobApplication(app3);
            int2.setCompanyName("Amazon AWS");
            int2.setJobPosition("SDE Intern");
            int2.setInterviewDate(LocalDate.now().minusDays(12));
            int2.setInterviewTime("11:00 AM");
            int2.setInterviewRound("Managerial & Behavioral Round");
            int2.setInterviewMode("Online - Amazon Chime");
            int2.setStatus("Passed");
            int2.setNotes("Leadership principles and past project architecture deep dive.");
            int2.setFeedback("Excellent command of system architecture and behavioral STAR method.");
            interviewRepository.save(int2);

            // Seed Preparation Sessions
            PreparationSession p1 = new PreparationSession();
            p1.setStudent(student);
            p1.setTopic("Dynamic Programming - 0/1 Knapsack & LCS variants");
            p1.setCategory("Data Structures & Algorithms");
            p1.setStudyMinutes(120);
            p1.setSessionDate(LocalDate.now().minusDays(1));
            p1.setNotes("Solved 5 LeetCode Medium/Hard DP problems.");
            sessionRepository.save(p1);

            PreparationSession p2 = new PreparationSession();
            p2.setStudent(student);
            p2.setTopic("Quantitative Aptitude - Time & Work, Speed Distance Time");
            p2.setCategory("Quantitative Aptitude");
            p2.setStudyMinutes(90);
            p2.setSessionDate(LocalDate.now().minusDays(3));
            p2.setNotes("Practiced 25 aptitude questions with shortcut tricks.");
            sessionRepository.save(p2);

            // Seed Notifications
            notificationRepository.save(new Notification(student, "Upcoming Interview in 2 Days", "Your Google Technical Round 1 is on " + LocalDate.now().plusDays(2) + " at 02:30 PM.", "INTERVIEW", "/student/interviews"));
            notificationRepository.save(new Notification(student, "New Campus Placement Drive", "Microsoft has posted an on-campus drive for 2025 graduates. Check eligibility and apply before deadline.", "DRIVE", "/student/drives"));
            notificationRepository.save(new Notification(student, "Application Update", "Your application status for Amazon AWS is updated to Offer Received!", "APPLICATION", "/student/applications"));
        }

        // 3. Seed Campus Placement Drives
        if (driveRepository.count() == 0) {
            CampusDrive d1 = new CampusDrive();
            d1.setCompanyName("Cisco Systems");
            d1.setJobRole("Software Consulting Engineer");
            d1.setJobLocation("Bengaluru");
            d1.setSalaryPackage("18.5 LPA");
            d1.setMinCgpa(7.5);
            d1.setEligibleDepartments("CSE, IT, ECE");
            d1.setApplicationDeadline(LocalDate.now().plusDays(14));
            d1.setDriveDate(LocalDate.now().plusDays(21));
            d1.setDescription("Campus recruitment for Network & Software engineering roles. Rounds include Online Assessment, Technical Round, and Executive HR interview.");
            d1.setApplicationLink("https://jobs.cisco.com/campus");
            d1.setActive(true);
            driveRepository.save(d1);

            CampusDrive d2 = new CampusDrive();
            d2.setCompanyName("Oracle Cloud Infrastructure");
            d2.setJobRole("Cloud Applications Developer");
            d2.setJobLocation("Hyderabad / Bengaluru");
            d2.setSalaryPackage("19.2 LPA");
            d2.setMinCgpa(8.0);
            d2.setEligibleDepartments("CSE, IT");
            d2.setApplicationDeadline(LocalDate.now().plusDays(7));
            d2.setDriveDate(LocalDate.now().plusDays(15));
            d2.setDescription("Hiring cloud backend engineers proficient in Java, Microservices, and Relational Database systems.");
            d2.setApplicationLink("https://oracle.com/careers/campus");
            d2.setActive(true);
            driveRepository.save(d2);

            CampusDrive d3 = new CampusDrive();
            d3.setCompanyName("Deloitte USI");
            d3.setJobRole("Associate Analyst - Technology");
            d3.setJobLocation("Pan India");
            d3.setSalaryPackage("9.0 LPA");
            d3.setMinCgpa(6.5);
            d3.setEligibleDepartments("All Engineering Branches");
            d3.setApplicationDeadline(LocalDate.now().plusDays(20));
            d3.setDriveDate(LocalDate.now().plusDays(28));
            d3.setDescription("Annual mass drive for technology consulting, cloud enablement, and cybersecurity divisions.");
            d3.setApplicationLink("https://deloitte.com/careers");
            d3.setActive(true);
            driveRepository.save(d3);
        }

        // 4. Seed Campus Announcements
        if (announcementRepository.count() == 0) {
            announcementRepository.save(new Announcement(
                "Placement Season 2025-2026 Orientation & Guidelines",
                "All final year students are requested to ensure their primary resume and academic details are updated on CareerTrack before November 15. The first phase of tier-1 recruiters starts next Monday.",
                "HIGH",
                "Prof. R. Sharma (Head, Placement Cell)"
            ));
            announcementRepository.save(new Announcement(
                "Mock Technical Interview & Aptitude Boot Camp",
                "CareerTrack Mock Aptitude tests are now live! We advise all students to maintain a readiness score above 75 to be shortlisted for priority campus interviews.",
                "MEDIUM",
                "Training & Placement Coordinator"
            ));
        }

        // 5. Seed Real Aptitude Questions (24 Questions across 4 categories)
        if (questionRepository.count() == 0) {
            // Quantitative Aptitude
            questionRepository.save(new AptitudeQuestion(
                "QUANTITATIVE",
                "A can complete a piece of work in 12 days and B in 16 days. They work together for 4 days and then A leaves. How many more days will B take to finish the remaining work?",
                "6 days", "6â…” days", "7 days", "8 days", "B",
                "A's 1 day work = 1/12, B's 1 day work = 1/16. Together in 1 day = 1/12 + 1/16 = 7/48. In 4 days they complete 4 * (7/48) = 7/12. Remaining work = 1 - 7/12 = 5/12. Time taken by B = (5/12) / (1/16) = (5/12) * 16 = 20/3 = 6â…” days.",
                "Medium"
            ));
            questionRepository.save(new AptitudeQuestion(
                "QUANTITATIVE",
                "A train running at 54 km/hr crosses a platform 180 meters long in 20 seconds. What is the length of the train?",
                "100 meters", "120 meters", "140 meters", "150 meters", "B",
                "Speed in m/s = 54 * (5/18) = 15 m/s. Total distance in 20 sec = 15 * 20 = 300 meters. Length of train = Total distance - Platform length = 300 - 180 = 120 meters.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "QUANTITATIVE",
                "A shopkeeper marks his goods at 25% above cost price and allows a discount of 10% on the marked price. Find his overall profit percentage.",
                "12.5%", "15%", "17.5%", "10%", "A",
                "Let CP = 100. MP = 125. SP = 125 - (10% of 125) = 125 - 12.5 = 112.5. Profit = 112.5 - 100 = 12.5%.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "QUANTITATIVE",
                "Two dice are rolled simultaneously. What is the probability of getting a sum that is a prime number?",
                "5/12", "7/18", "1/2", "13/36", "A",
                "Total outcomes = 36. Prime sums possible: 2, 3, 5, 7, 11. Outcomes: 2: (1,1)[1]; 3: (1,2),(2,1)[2]; 5: (1,4),(2,3),(3,2),(4,1)[4]; 7: (1,6),(2,5),(3,4),(4,3),(5,2),(6,1)[6]; 11: (5,6),(6,5)[2]. Total favorable = 1+2+4+6+2 = 15. Probability = 15/36 = 5/12.",
                "Medium"
            ));
            questionRepository.save(new AptitudeQuestion(
                "QUANTITATIVE",
                "In how many different ways can the letters of the word 'CAMPUS' be arranged such that the vowels always come together?",
                "120", "240", "360", "720", "B",
                "Vowels in CAMPUS: A, U (2 vowels). Consonants: C, M, P, S (4 consonants). Treat (AU) as 1 unit. Units to arrange = 4 + 1 = 5 units in 5! ways = 120. The 2 vowels can arrange among themselves in 2! = 2 ways. Total = 120 * 2 = 240 ways.",
                "Medium"
            ));
            questionRepository.save(new AptitudeQuestion(
                "QUANTITATIVE",
                "The average age of 24 students and their teacher is 15 years. If the teacher's age is excluded, the average age decreases by 1 year. What is the teacher's age?",
                "37 years", "38 years", "39 years", "40 years", "C",
                "Total age of 25 persons = 25 * 15 = 375. Total age of 24 students = 24 * 14 = 336. Teacher's age = 375 - 336 = 39 years.",
                "Easy"
            ));

            // Logical Reasoning
            questionRepository.save(new AptitudeQuestion(
                "LOGICAL",
                "Find the missing number in the series: 4, 9, 25, 49, 121, ?",
                "144", "169", "196", "225", "B",
                "The series consists of squares of consecutive prime numbers: 2^2=4, 3^2=9, 5^2=25, 7^2=49, 11^2=121. The next prime number is 13, and 13^2 = 169.",
                "Medium"
            ));
            questionRepository.save(new AptitudeQuestion(
                "LOGICAL",
                "Pointing to a photograph, Rohit said, 'She is the daughter of my grandfather's only son.' How is the girl in the photograph related to Rohit?",
                "Mother", "Sister", "Cousin", "Aunt", "B",
                "Rohit's grandfather's only son is Rohit's father. The daughter of Rohit's father is Rohit's sister.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "LOGICAL",
                "Statements: All engineers are innovators. Some innovators are designers.\nConclusions:\nI. Some designers are engineers.\nII. Some innovators are engineers.",
                "Only I follows", "Only II follows", "Both I and II follow", "Neither follows", "B",
                "Since All engineers are innovators, by conversion Some innovators are engineers (Conclusion II holds). There is no definitive relationship established between designers and engineers, so I does not necessarily follow.",
                "Medium"
            ));
            questionRepository.save(new AptitudeQuestion(
                "LOGICAL",
                "In a certain code language, 'GLOBAL' is coded as 'HMPCBN'. How is 'FUTURE' coded in that same language?",
                "GVUVSE", "GVUTSF", "GVTVSF", "GVTUSD", "C",
                "Each letter is shifted forward by +1: F->G, U->V, T->U(wait, F(+1)=G, U(+1)=V, T(+1)=U, U(+1)=V, R(+1)=S, E(+1)=F) -> GVUVSF.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "LOGICAL",
                "A man walks 6 km North, turns right and walks 8 km. How far and in which direction is he now from his starting point?",
                "10 km North-East", "14 km North-East", "10 km South-West", "12 km East", "A",
                "Distance = sqrt(6^2 + 8^2) = sqrt(36 + 64) = sqrt(100) = 10 km. Direction is North-East.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "LOGICAL",
                "Five friends P, Q, R, S, T are sitting in a row facing North. R is sitting immediate left of T. P is sitting immediate right of Q. S is between P and R. Who is in the middle?",
                "P", "Q", "R", "S", "D",
                "Order from left to right: Q - P - S - R - T. The person sitting exactly in the middle is S.",
                "Medium"
            ));

            // Verbal Ability
            questionRepository.save(new AptitudeQuestion(
                "VERBAL",
                "Choose the word that is most nearly OPPOSITE in meaning to 'METICULOUS':",
                "Careful", "Painstaking", "Careless", "Methodical", "C",
                "Meticulous means showing great attention to detail; very careful and precise. The opposite is careless.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "VERBAL",
                "Identify the error in the sentence: 'Neither of the candidates (A) / have submitted their (B) / official certificates yet (C) / No error (D)'",
                "Part A", "Part B", "Part C", "Part D", "B",
                "'Neither of' is singular and requires a singular verb: 'has submitted his or her' instead of 'have submitted their'.",
                "Medium"
            ));
            questionRepository.save(new AptitudeQuestion(
                "VERBAL",
                "Select the appropriate idiom to fill in the blank: 'The new software engineering project was tough, but our team managed to ______ and deliver before the release deadline.'",
                "break the ice", "bite the bullet", "cut corners", "burn the candle at both ends", "B",
                "'Bite the bullet' means to face a difficult situation with courage and fortitude.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "VERBAL",
                "Choose the synonym for 'PRAGMATIC':",
                "Idealistic", "Theoretical", "Practical", "Romantic", "C",
                "Pragmatic means dealing with things sensibly and realistically in a way that is based on practical rather than theoretical considerations.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "VERBAL",
                "Choose the correctly spelled word:",
                "Acquaintence", "Acquaintance", "Acquantance", "Aqueintance", "B",
                "The correct spelling is 'Acquaintance'.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "VERBAL",
                "Fill in the blank with the correct preposition: 'The student was completely absorbed ______ her coding project.'",
                "at", "with", "in", "on", "C",
                "The verb 'absorbed' is followed by the preposition 'in' when referring to being engrossed in an activity.",
                "Easy"
            ));

            // Technical DSA & Core CS
            questionRepository.save(new AptitudeQuestion(
                "TECHNICAL_DSA",
                "What is the worst-case time complexity of searching for an element in a Balanced Binary Search Tree (such as AVL or Red-Black Tree)?",
                "O(1)", "O(log n)", "O(n)", "O(n log n)", "B",
                "In a self-balancing binary search tree, the height is guaranteed to be O(log n), so search, insertion, and deletion are always O(log n) in the worst case.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "TECHNICAL_DSA",
                "Which data structure is primarily used to implement Breadth First Search (BFS) in a Graph?",
                "Stack", "Queue", "Priority Queue", "Binary Search Tree", "B",
                "BFS explores vertices level by level using a First-In-First-Out (FIFO) Queue data structure.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "TECHNICAL_DSA",
                "Floyd's Cycle Finding Algorithm (Slow and Fast pointer approach) detects a cycle in a linked list in which time and space complexity?",
                "O(n) time, O(n) space", "O(n) time, O(1) space", "O(n^2) time, O(1) space", "O(log n) time, O(1) space", "B",
                "Floyd's algorithm traverses the list using two pointers (slow moving 1 step, fast moving 2 steps). It runs in O(n) time and requires only O(1) auxiliary space.",
                "Medium"
            ));
            questionRepository.save(new AptitudeQuestion(
                "TECHNICAL_DSA",
                "In Relational Databases, which type of JOIN returns all records from the left table and matched records from the right table, filling nulls if no match?",
                "INNER JOIN", "RIGHT OUTER JOIN", "LEFT OUTER JOIN", "CROSS JOIN", "C",
                "A LEFT OUTER JOIN returns all rows from the left table, along with matching rows from the right table, or NULL values if there are no matches.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "TECHNICAL_DSA",
                "Which OOP principle is demonstrated when a subclass provides a specific implementation of a method that is already defined in its parent class?",
                "Method Overloading", "Method Overriding (Runtime Polymorphism)", "Encapsulation", "Abstraction", "B",
                "Method Overriding occurs when a child class provides its own specific implementation of a method already declared in its superclass, resolved at runtime.",
                "Easy"
            ));
            questionRepository.save(new AptitudeQuestion(
                "TECHNICAL_DSA",
                "What is the average time complexity of QuickSort on an array of size n?",
                "O(n)", "O(n log n)", "O(n^2)", "O(log n)", "B",
                "QuickSort partitions the array on a pivot and on average divides the problem in half, yielding an average time complexity of O(n log n).",
                "Easy"
            ));
        }
    }
}