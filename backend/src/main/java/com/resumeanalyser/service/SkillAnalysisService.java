
package com.resumeanalyser.service;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class SkillAnalysisService {

    // 1. Detect job role
    private String detectRole(String jobDescription) {

        String job = jobDescription.toLowerCase();

        Map<String, List<String>> roles = new LinkedHashMap<>();

        roles.put("Java Full Stack Developer",
                Arrays.asList("java", "spring boot", "react",
                        "angular", "full stack"));

        roles.put("Java Backend Developer",
                Arrays.asList("java", "spring boot", "hibernate",
                        "spring framework", "rest api"));

        roles.put("Python Developer",
                Arrays.asList("python", "django", "flask",
                        "pandas", "fastapi"));

        roles.put("Frontend Developer",
                Arrays.asList("html", "css", "javascript",
                        "react", "angular", "frontend"));

        roles.put("Backend Developer",
                Arrays.asList("backend", "node.js", "express",
                        "rest api", "server-side"));

        roles.put("Web Developer",
                Arrays.asList("html", "css", "javascript",
                        "web development"));

        roles.put("Technical Support",
                Arrays.asList("technical support", "troubleshooting",
                        "technical issues", "software support"));

        roles.put("Customer Support",
                Arrays.asList("customer support", "customer service",
                        "communication", "customer queries"));

        roles.put("HR Executive",
                Arrays.asList("human resources", "recruitment",
                        "talent acquisition", "employee engagement",
                        "hr executive"));

        roles.put("Process Associate",
                Arrays.asList("process associate", "data processing",
                        "back office", "operations"));

        roles.put("Sales Executive",
                Arrays.asList("sales", "client management",
                        "lead generation", "business development"));

        roles.put("Data Entry Executive",
                Arrays.asList("data entry", "data management",
                        "typing", "data processing"));

        String detectedRole = "General / Unknown Role";
        int highestScore = 0;

        for (Map.Entry<String, List<String>> entry : roles.entrySet()) {

            int score = 0;

            for (String keyword : entry.getValue()) {
                if (job.contains(keyword)) {
                    score++;
                }
            }

            if (score > highestScore) {
                highestScore = score;
                detectedRole = entry.getKey();
            }
        }

        return detectedRole;
    }

    // 2. Generate personalized suggestions
    private List<String> generateSuggestions(
            String role, List<String> missingSkills) {

        List<String> suggestions = new ArrayList<>();

        switch (role) {

            case "Java Full Stack Developer":
                suggestions.add("Strengthen your Java, Spring Boot and database knowledge.");
                suggestions.add("Build a full-stack project using React or Angular with Java.");
                suggestions.add("Practice REST API development and integration.");
                break;

            case "Java Backend Developer":
                suggestions.add("Improve your Core Java and Object-Oriented Programming concepts.");
                suggestions.add("Practice Spring Boot, Hibernate and REST API development.");
                suggestions.add("Build backend projects using MySQL.");
                break;

            case "Python Developer":
                suggestions.add("Improve your Python programming and problem-solving skills.");
                suggestions.add("Practice Django, Flask or FastAPI.");
                suggestions.add("Build practical Python projects.");
                break;

            case "Frontend Developer":
                suggestions.add("Strengthen your HTML, CSS and JavaScript fundamentals.");
                suggestions.add("Build responsive web pages using React or Angular.");
                suggestions.add("Practice frontend development and API integration.");
                break;

            case "Backend Developer":
                suggestions.add("Improve your server-side programming knowledge.");
                suggestions.add("Practice REST API development and database integration.");
                suggestions.add("Build backend applications and understand authentication.");
                break;

            case "Web Developer":
                suggestions.add("Strengthen your HTML, CSS and JavaScript skills.");
                suggestions.add("Create responsive and user-friendly websites.");
                suggestions.add("Practice integrating frontend applications with APIs.");
                break;

            case "Technical Support":
                suggestions.add("Improve your technical troubleshooting skills.");
                suggestions.add("Learn operating system and basic networking concepts.");
                suggestions.add("Practice explaining technical solutions clearly.");
                break;

            case "Customer Support":
                suggestions.add("Improve your verbal and written communication skills.");
                suggestions.add("Practice handling customer queries and complaints.");
                suggestions.add("Develop active listening and problem-solving skills.");
                break;

            case "HR Executive":
                suggestions.add("Learn recruitment and candidate screening processes.");
                suggestions.add("Improve your knowledge of HR operations and employee engagement.");
                suggestions.add("Practice communication and interview coordination.");
                break;

            case "Process Associate":
                suggestions.add("Improve your data processing and documentation skills.");
                suggestions.add("Practice MS Excel and basic computer operations.");
                suggestions.add("Develop accuracy and time management skills.");
                break;

            case "Sales Executive":
                suggestions.add("Improve your communication and negotiation skills.");
                suggestions.add("Learn lead generation and client relationship management.");
                suggestions.add("Practice sales presentations and product explanations.");
                break;

            case "Data Entry Executive":
                suggestions.add("Improve your typing speed and accuracy.");
                suggestions.add("Practice MS Excel and data management.");
                suggestions.add("Focus on attention to detail and error-free data entry.");
                break;

            default:
                suggestions.add("Improve the skills mentioned in the job description.");
                suggestions.add("Add relevant projects and practical experience to your resume.");
                suggestions.add("Use clear descriptions of your achievements and responsibilities.");
        }

        for (String skill : missingSkills) {
            suggestions.add(
                    "Improve your knowledge of " + skill
                    + " and include relevant experience in your resume, if applicable."
            );
        }

        return suggestions;
    }

    // 3. Analyze resume quality
    private List<String> analyzeResumeQuality(String resumeText) {

        List<String> qualityResults = new ArrayList<>();

        String resume = resumeText.toLowerCase();

        boolean hasSummary =
                resume.contains("professional summary")
                || resume.contains("career objective")
                || resume.contains("summary")
                || resume.contains("objective");

        if (hasSummary) {
            qualityResults.add("Professional Summary: Present");
        } else {
            qualityResults.add("Professional Summary: Missing - Add a short professional summary.");
        }

        boolean hasExperience =
                resume.contains("experience")
                || resume.contains("employment")
                || resume.contains("work history")
                || resume.contains("internship");

        if (hasExperience) {
            qualityResults.add("Work Experience: Present");
        } else {
            qualityResults.add("Work Experience: Missing - Add relevant work experience or internship details, if applicable.");
        }

        boolean hasProjects =
                resume.contains("projects")
                || resume.contains("project");

        if (hasProjects) {
            qualityResults.add("Projects: Present");
        } else {
            qualityResults.add("Projects: Missing - Include relevant academic or personal projects, if applicable.");
        }

        boolean hasAchievements =
                Pattern.compile("\\b\\d+\\s*%|\\b\\d+\\s*(users|clients|customers|projects|months|years)\\b")
                        .matcher(resume).find();

        if (hasAchievements) {
            qualityResults.add("Measurable Achievements: Found");
        } else {
            qualityResults.add("Measurable Achievements: Not Found - Add numbers or measurable results where accurate.");
        }

        return qualityResults;
    }

    // 4. Analyze missing ATS keywords
    private List<String> analyzeMissingKeywords(
            String resumeText, String jobDescription) {

        List<String> importantKeywords = Arrays.asList(
                "Java", "Spring Boot", "Hibernate", "MySQL",
                "Python", "JavaScript", "React", "Angular",
                "HTML", "CSS", "Node.js", "REST API", "Git",
                "Customer Support", "Customer Service",
                "Technical Support", "Troubleshooting",
                "Communication", "Problem Solving",
                "MS Office", "Active Listening",
                "Recruitment", "Talent Acquisition",
                "Employee Engagement", "HR Management",
                "Sales", "Data Entry", "Invoice Processing",
                "Client Management", "Email Support",
                "Team Collaboration", "Time Management",
                "Escalation Handling"
        );

        List<String> missingKeywords = new ArrayList<>();

        String resume = resumeText.toLowerCase();
        String job = jobDescription.toLowerCase();

        for (String keyword : importantKeywords) {

            String word = keyword.toLowerCase();

            if (job.contains(word) && !resume.contains(word)) {
                missingKeywords.add(keyword);
            }
        }

        return missingKeywords;
    }

    // 5. Generate keyword optimization suggestions
    private List<String> generateKeywordSuggestions(
            List<String> missingKeywords) {

        List<String> keywordSuggestions = new ArrayList<>();

        if (missingKeywords.isEmpty()) {

            keywordSuggestions.add(
                    "All recognized keywords from the supported keyword list were found in your resume."
            );

        } else {

            keywordSuggestions.add(
                    "Review the following missing keywords and include only those that accurately reflect your skills and experience."
            );

            for (String keyword : missingKeywords) {

                keywordSuggestions.add(
                        "Consider including " + keyword
                        + " in your skills, project or experience section where relevant."
                );
            }
        }

        keywordSuggestions.add(
                "Use clear section headings such as Skills, Projects, Education and Experience."
        );

        keywordSuggestions.add(
                "Use simple, readable formatting and avoid unnecessary graphics or tables."
        );

        keywordSuggestions.add(
                "Use measurable achievements wherever accurate."
        );

        return keywordSuggestions;
    }

    // 6. Analyze resume strengths
    private List<String> analyzeStrengths(
            List<String> matchedSkills,
            List<String> resumeQuality) {

        List<String> strengths = new ArrayList<>();

        if (!matchedSkills.isEmpty()) {
            strengths.add(
                    "Your resume contains " + matchedSkills.size()
                    + " skills relevant to the target job."
            );
        }

        for (String item : resumeQuality) {

            if (item.contains("Present") || item.contains("Found")) {
                strengths.add(item);
            }
        }

        if (strengths.isEmpty()) {
            strengths.add(
                    "Keep building relevant skills and adding practical experience."
            );
        }

        return strengths;
    }

    // 7. Analyze resume weaknesses
    private List<String> analyzeWeaknesses(
            List<String> missingSkills,
            List<String> resumeQuality,
            List<String> missingKeywords) {

        List<String> weaknesses = new ArrayList<>();

        if (!missingSkills.isEmpty()) {
            weaknesses.add(
                    "Your resume is missing "
                    + missingSkills.size()
                    + " skills mentioned in the job description."
            );
        }

        for (String item : resumeQuality) {

            if (item.contains("Missing") || item.contains("Not Found")) {
                weaknesses.add(item);
            }
        }

        if (!missingKeywords.isEmpty()) {
            weaknesses.add(
                    "Your resume does not contain "
                    + missingKeywords.size()
                    + " recognized keywords from the job description."
            );
        }

        if (weaknesses.isEmpty()) {
            weaknesses.add(
                    "No major weaknesses were identified by the current rule-based checks."
            );
        }

        return weaknesses;
    }

    // 8. Generate resume improvement actions
    private List<String> generateStrengthSuggestions(
            List<String> weaknesses) {

        List<String> actions = new ArrayList<>();

        for (String weakness : weaknesses) {

            if (weakness.contains("skills")) {
                actions.add(
                        "Learn and practice the missing job-related skills."
                );
            }

            if (weakness.contains("Professional Summary")) {
                actions.add(
                        "Add a short professional summary highlighting your career goals and relevant skills."
                );
            }

            if (weakness.contains("Work Experience")) {
                actions.add(
                        "Include relevant internship, training or work experience, if applicable."
                );
            }

            if (weakness.contains("Projects")) {
                actions.add(
                        "Add practical academic or personal projects with technologies used."
                );
            }

            if (weakness.contains("Achievements")) {
                actions.add(
                        "Include measurable achievements wherever accurate."
                );
            }

            if (weakness.contains("keywords")) {
                actions.add(
                        "Review missing job description keywords and include only those that genuinely represent your experience."
                );
            }
        }

        if (actions.isEmpty()) {
            actions.add(
                    "Continue improving your skills and updating your resume with relevant achievements."
            );
        }

        return actions;
    }

    // 9. Generate relevant skills to highlight
    private List<String> generateRelevantSkillsToHighlight(
            List<String> matchedSkills) {

        List<String> recommendations = new ArrayList<>();

        if (matchedSkills.isEmpty()) {

            recommendations.add(
                    "Add relevant skills from the job description only if you genuinely possess them."
            );

        } else {

            for (String skill : matchedSkills) {

                recommendations.add(
                        "Highlight " + skill
                        + " prominently in your resume wherever relevant."
                );
            }
        }

        return recommendations;
    }

    // 10. Generate professional summary suggestions
    private List<String> generateProfessionalSummarySuggestions(
            String role, List<String> matchedSkills) {

        List<String> recommendations = new ArrayList<>();

        recommendations.add(
                "Start your professional summary by clearly mentioning your target role: "
                + role + "."
        );

        if (!matchedSkills.isEmpty()) {

            recommendations.add(
                    "Highlight your relevant skills: "
                    + String.join(", ", matchedSkills) + "."
            );

        } else {

            recommendations.add(
                    "Mention your relevant qualifications, practical knowledge and career objectives."
            );
        }

        recommendations.add(
                "Keep your professional summary concise, clear and relevant to the target job."
        );

        recommendations.add(
                "Include genuine achievements or practical experience wherever applicable."
        );

        return recommendations;
    }

    // 11. Generate project recommendations
    private List<String> generateProjectRecommendations(String role) {

        List<String> projects = new ArrayList<>();

        switch (role) {

            case "Java Full Stack Developer":
                projects.add("Build an e-commerce application using Java, Spring Boot and React.");
                projects.add("Create an employee management system with MySQL.");
                projects.add("Develop a job portal with user authentication and REST APIs.");
                break;

            case "Java Backend Developer":
                projects.add("Build a REST API-based employee management system.");
                projects.add("Develop a library management application using Spring Boot and MySQL.");
                projects.add("Create a task management API with authentication.");
                break;

            case "Python Developer":
                projects.add("Build a Python-based expense tracker.");
                projects.add("Develop a student management system using Django.");
                projects.add("Create a data analysis project using Pandas.");
                break;

            case "Frontend Developer":
                projects.add("Build a responsive e-commerce frontend.");
                projects.add("Create a personal portfolio website.");
                projects.add("Develop a weather application using a public API.");
                break;

            case "Backend Developer":
                projects.add("Build a REST API with authentication.");
                projects.add("Create an inventory management backend.");
                projects.add("Develop a database-driven task management system.");
                break;

            case "Web Developer":
                projects.add("Create a responsive business website.");
                projects.add("Build a personal portfolio website.");
                projects.add("Develop an online shopping website.");
                break;

            case "Technical Support":
                projects.add("Create a technical troubleshooting knowledge base.");
                projects.add("Build an IT helpdesk ticket management application.");
                projects.add("Prepare a technical FAQ and issue-resolution guide.");
                break;

            case "Customer Support":
                projects.add("Create a customer support ticket management system.");
                projects.add("Develop a customer feedback analysis project.");
                projects.add("Build a frequently asked questions knowledge base.");
                break;

            case "HR Executive":
                projects.add("Create an employee management system.");
                projects.add("Build a candidate recruitment tracking application.");
                projects.add("Develop an employee attendance management system.");
                break;

            case "Process Associate":
                projects.add("Create an Excel-based data management dashboard.");
                projects.add("Build a document tracking system.");
                projects.add("Develop a workflow tracking application.");
                break;

            case "Sales Executive":
                projects.add("Create a customer relationship management dashboard.");
                projects.add("Build a sales performance tracking system.");
                projects.add("Develop a lead management application.");
                break;

            case "Data Entry Executive":
                projects.add("Create an Excel-based data entry and validation system.");
                projects.add("Build a simple inventory data management application.");
                projects.add("Develop a data cleaning and reporting project.");
                break;

            default:
                projects.add("Create a project related to your target job role.");
                projects.add("Build a practical application demonstrating relevant skills.");
                projects.add("Develop a project that solves a real-world problem.");
        }

        return projects;
    }

    // 12. Generate role-specific tips
    private List<String> generateRoleSpecificTips(String role) {

        List<String> tips = new ArrayList<>();

        switch (role) {

            case "Java Full Stack Developer":
                tips.add("Showcase both frontend and backend development knowledge.");
                tips.add("Mention Java, Spring Boot, database and API integration experience.");
                tips.add("Include deployed projects and GitHub links if available.");
                break;

            case "Java Backend Developer":
                tips.add("Highlight Core Java, OOP and Spring Boot knowledge.");
                tips.add("Demonstrate REST API and database development experience.");
                tips.add("Mention testing, debugging and Git knowledge where applicable.");
                break;

            case "Python Developer":
                tips.add("Highlight Python programming and problem-solving abilities.");
                tips.add("Mention relevant frameworks and libraries you have practiced.");
                tips.add("Include practical Python projects.");
                break;

            case "Frontend Developer":
                tips.add("Showcase responsive websites and frontend projects.");
                tips.add("Highlight JavaScript, HTML, CSS and framework knowledge.");
                tips.add("Include portfolio and GitHub links.");
                break;

            case "Backend Developer":
                tips.add("Highlight server-side programming and database knowledge.");
                tips.add("Showcase REST API development experience.");
                tips.add("Mention authentication and application security knowledge where applicable.");
                break;

            case "Web Developer":
                tips.add("Showcase responsive and user-friendly websites.");
                tips.add("Highlight your frontend and backend knowledge.");
                tips.add("Include live project links wherever available.");
                break;

            case "Technical Support":
                tips.add("Highlight troubleshooting and technical problem-solving experience.");
                tips.add("Mention operating system and networking knowledge.");
                tips.add("Demonstrate your ability to explain technical solutions clearly.");
                break;

            case "Customer Support":
                tips.add("Highlight communication and active listening skills.");
                tips.add("Mention customer query handling and complaint resolution experience.");
                tips.add("Include examples of customer satisfaction or issue resolution where accurate.");
                break;

            case "HR Executive":
                tips.add("Highlight recruitment and candidate coordination knowledge.");
                tips.add("Mention communication and interpersonal skills.");
                tips.add("Showcase knowledge of HR operations and documentation.");
                break;

            case "Process Associate":
                tips.add("Highlight accuracy and attention to detail.");
                tips.add("Mention MS Excel and documentation skills.");
                tips.add("Demonstrate time management and process knowledge.");
                break;

            case "Sales Executive":
                tips.add("Highlight communication and negotiation skills.");
                tips.add("Mention lead generation and client relationship experience.");
                tips.add("Include genuine sales achievements wherever possible.");
                break;

            case "Data Entry Executive":
                tips.add("Highlight typing accuracy and data management skills.");
                tips.add("Mention MS Excel and documentation knowledge.");
                tips.add("Demonstrate attention to detail.");
                break;

            default:
                tips.add("Customize your resume according to the target job description.");
                tips.add("Highlight relevant skills and practical experience.");
                tips.add("Use clear descriptions and measurable achievements.");
        }

        return tips;
    }

    // 13. Main skill analysis method
    public Map<String, Object> analyzeSkills(
            String resumeText, String jobDescription) {

        List<String> skills = Arrays.asList(
                "Java", "Spring Boot", "MySQL", "Python", "JavaScript",
                "React", "Angular", "HTML", "CSS", "Node.js", "REST API",
                "Git", "Customer Support", "Customer Service",
                "Technical Support", "Troubleshooting", "Escalation Handling",
                "Communication", "Problem Solving", "MS Office",
                "Team Collaboration", "Time Management", "Active Listening",
                "Recruitment", "Talent Acquisition", "Employee Engagement",
                "HR Management", "Sales", "Data Entry", "Invoice Processing",
                "Client Management", "Email Support"
        );

        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();

        String resume = resumeText.toLowerCase();
        String job = jobDescription.toLowerCase();

        for (String skill : skills) {

            String keyword = skill.toLowerCase();

            if (job.contains(keyword)) {

                if (resume.contains(keyword)) {
                    matchedSkills.add(skill);
                } else {
                    missingSkills.add(skill);
                }
            }
        }

        int totalSkills = matchedSkills.size() + missingSkills.size();

        double matchScore = totalSkills == 0
                ? 0
                : (matchedSkills.size() * 100.0) / totalSkills;

        String detectedRole = detectRole(jobDescription);

        List<String> suggestions =
                generateSuggestions(detectedRole, missingSkills);

        List<String> resumeQuality =
                analyzeResumeQuality(resumeText);

        // ATS keyword analysis
        List<String> missingKeywords =
                analyzeMissingKeywords(resumeText, jobDescription);

        List<String> keywordSuggestions =
                generateKeywordSuggestions(missingKeywords);

        // Resume Strength Analysis
        List<String> strengths =
                analyzeStrengths(matchedSkills, resumeQuality);

        List<String> weaknesses =
                analyzeWeaknesses(
                        missingSkills,
                        resumeQuality,
                        missingKeywords
                );

        List<String> strengthSuggestions =
                generateStrengthSuggestions(weaknesses);

        // Smart Resume Recommendations
        List<String> relevantSkillsToHighlight =
                generateRelevantSkillsToHighlight(matchedSkills);

        List<String> professionalSummarySuggestions =
                generateProfessionalSummarySuggestions(
                        detectedRole, matchedSkills
                );

        List<String> projectRecommendations =
                generateProjectRecommendations(detectedRole);

        List<String> roleSpecificTips =
                generateRoleSpecificTips(detectedRole);

        // Prepare response
        Map<String, Object> result = new HashMap<>();

        result.put("detectedRole", detectedRole);
        result.put("matchedSkills", matchedSkills);
        result.put("missingSkills", missingSkills);
        result.put("matchScore", matchScore);
        result.put("totalSkills", totalSkills);
        result.put("suggestions", suggestions);
        result.put("resumeQuality", resumeQuality);

        // ATS keyword response
        result.put("missingKeywords", missingKeywords);
        result.put("keywordSuggestions", keywordSuggestions);

        // Resume Strength Analysis response
        result.put("strengths", strengths);
        result.put("weaknesses", weaknesses);
        result.put("strengthSuggestions", strengthSuggestions);

        // Smart Resume Recommendations response
        result.put("relevantSkillsToHighlight", relevantSkillsToHighlight);

        result.put(
                "professionalSummarySuggestions",
                professionalSummarySuggestions
        );

        result.put("projectRecommendations", projectRecommendations);

        result.put("roleSpecificTips", roleSpecificTips);

        return result;
    }
}
