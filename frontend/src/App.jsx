
import { useState } from 'react';
import jsPDF from 'jspdf';
import './App.css';

function App() {

  const [resume, setResume] = useState(null);
  const [error, setError] = useState('');
  const [jobDescription, setJobDescription] = useState('');
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);

  // Handle file upload
  const handleFileChange = (event) => {

    const file = event.target.files[0];

    if (!file) return;

    if (file.type !== 'application/pdf') {
      setError('Please upload a PDF file only.');
      setResume(null);
      event.target.value = '';
      return;
    }

    if (file.size > 5 * 1024 * 1024) {
      setError('File size must be less than 5 MB.');
      setResume(null);
      event.target.value = '';
      return;
    }

    setResume(file);
    setError('');
    setResult(null);
  };

  // Remove resume
  const removeResume = () => {

    setResume(null);
    setError('');
    setResult(null);

    const input = document.getElementById('resumeUpload');

    if (input) {
      input.value = '';
    }
  };

  // Analyze resume
  const handleAnalyze = async () => {

    if (!resume) {
      setError('Please upload your resume first!');
      return;
    }

    if (!jobDescription.trim()) {
      setError('Please enter the job description!');
      return;
    }

    setLoading(true);
    setResult(null);
    setError('');

    const formData = new FormData();

    formData.append('resume', resume);
    formData.append('jobDescription', jobDescription);

    try {

      const response = await fetch(
        'https://resumeai-backend-4dt7.onrender.com/api/resume/analyze',
        {
          method: 'POST',
          body: formData
        }
      );

      if (!response.ok) {
        throw new Error('Resume analysis failed. Please try again.');
      }

      const data = await response.json();

      setResult(data);

    } catch (err) {

      setError(err.message);

    } finally {

      setLoading(false);

    }
  };

  // Analysis data
  const analysis = result?.analysis;

  const detectedRole =
    analysis?.detectedRole || 'Role not detected';

  const matchedSkills = analysis?.matchedSkills || [];
  const missingSkills = analysis?.missingSkills || [];

  const suggestions = analysis?.suggestions || [];

  const resumeQuality = analysis?.resumeQuality || [];

  // ATS keyword analysis
  const missingKeywords = analysis?.missingKeywords || [];

  const keywordSuggestions =
    analysis?.keywordSuggestions || [];

  // Resume Strength Analysis
  const strengths = analysis?.strengths || [];

  const weaknesses = analysis?.weaknesses || [];

  const strengthSuggestions =
    analysis?.strengthSuggestions || [];

  // Smart Resume Recommendations
  const relevantSkillsToHighlight =
    analysis?.relevantSkillsToHighlight || [];

  const professionalSummarySuggestions =
    analysis?.professionalSummarySuggestions || [];

  const projectRecommendations =
    analysis?.projectRecommendations || [];

  const roleSpecificTips =
    analysis?.roleSpecificTips || [];

  const totalSkills =
    analysis?.totalSkills ??
    (matchedSkills.length + missingSkills.length);

  const matchScore = Math.min(
    100,
    Math.max(0, Number(analysis?.matchScore) || 0)
  );

  // Download PDF Report
  const handleDownloadReport = () => {

    if (!analysis) return;

    const doc = new jsPDF();

    const pageWidth = doc.internal.pageSize.getWidth();
    const pageHeight = doc.internal.pageSize.getHeight();

    let y = 20;

    // Add text with automatic page handling
    const addText = (text, fontSize = 11, spacing = 8) => {

      doc.setFontSize(fontSize);

      const lines = doc.splitTextToSize(
        String(text),
        pageWidth - 40
      );

      if (y + lines.length * spacing > pageHeight - 20) {
        doc.addPage();
        y = 20;
      }

      doc.text(lines, 20, y);

      y += lines.length * spacing + 4;
    };

    // Report title
    doc.setFont('helvetica', 'bold');
    addText('RESUME ANALYSIS REPORT', 20, 10);

    doc.setFont('helvetica', 'normal');

    addText(`Generated on: ${new Date().toLocaleDateString()}`, 10);

    addText(`Resume Name: ${resume?.name || 'Uploaded Resume'}`, 10);

    // Detected Role
    doc.setFont('helvetica', 'bold');
    addText('DETECTED JOB ROLE', 14);

    doc.setFont('helvetica', 'normal');
    addText(detectedRole, 12);

    // Match Score
    doc.setFont('helvetica', 'bold');
    addText('RESUME MATCH SCORE', 14);

    doc.setFont('helvetica', 'normal');
    addText(`${matchScore.toFixed(2)}%`, 22, 12);

    // Summary
    doc.setFont('helvetica', 'bold');
    addText('ANALYSIS SUMMARY', 14);

    doc.setFont('helvetica', 'normal');

    addText(`Total Skills Evaluated: ${totalSkills}`);
    addText(`Matched Skills: ${matchedSkills.length}`);
    addText(`Missing Skills: ${missingSkills.length}`);

    // Matched Skills
    doc.setFont('helvetica', 'bold');
    addText('MATCHED SKILLS', 14);

    doc.setFont('helvetica', 'normal');

    if (matchedSkills.length > 0) {
      matchedSkills.forEach((skill, index) => {
        addText(`${index + 1}. ${skill}`);
      });
    } else {
      addText('No matching skills found.');
    }

    // Missing Skills
    doc.setFont('helvetica', 'bold');
    addText('MISSING SKILLS', 14);

    doc.setFont('helvetica', 'normal');

    if (missingSkills.length > 0) {
      missingSkills.forEach((skill, index) => {
        addText(`${index + 1}. ${skill}`);
      });
    } else {
      addText('No missing skills found.');
    }

    // Personalized Improvement Suggestions
    doc.setFont('helvetica', 'bold');
    addText('PERSONALIZED IMPROVEMENT SUGGESTIONS', 14);

    doc.setFont('helvetica', 'normal');

    if (suggestions.length > 0) {
      suggestions.forEach((suggestion, index) => {
        addText(`${index + 1}. ${suggestion}`);
      });
    } else {
      addText('No improvement suggestions available.');
    }

    // Resume Quality Analysis
    doc.setFont('helvetica', 'bold');
    addText('RESUME QUALITY ANALYSIS', 14);

    doc.setFont('helvetica', 'normal');

    if (resumeQuality.length > 0) {
      resumeQuality.forEach((item, index) => {
        addText(`${index + 1}. ${item}`);
      });
    } else {
      addText('Resume quality analysis is not available.');
    }

    // ATS Missing Keywords
    doc.setFont('helvetica', 'bold');
    addText('MISSING ATS KEYWORDS', 14);

    doc.setFont('helvetica', 'normal');

    if (missingKeywords.length > 0) {
      missingKeywords.forEach((keyword, index) => {
        addText(`${index + 1}. ${keyword}`);
      });
    } else {
      addText('No missing keywords found in the supported keyword list.');
    }

    // Keyword Optimization Suggestions
    doc.setFont('helvetica', 'bold');
    addText('ATS KEYWORD OPTIMIZATION SUGGESTIONS', 14);

    doc.setFont('helvetica', 'normal');

    if (keywordSuggestions.length > 0) {
      keywordSuggestions.forEach((suggestion, index) => {
        addText(`${index + 1}. ${suggestion}`);
      });
    } else {
      addText('No keyword suggestions available.');
    }

    // Resume Strengths
    doc.setFont('helvetica', 'bold');
    addText('RESUME STRENGTHS', 14);

    doc.setFont('helvetica', 'normal');

    if (strengths.length > 0) {
      strengths.forEach((strength, index) => {
        addText(`${index + 1}. ${strength}`);
      });
    } else {
      addText('No resume strengths identified.');
    }

    // Areas to Improve
    doc.setFont('helvetica', 'bold');
    addText('AREAS TO IMPROVE', 14);

    doc.setFont('helvetica', 'normal');

    if (weaknesses.length > 0) {
      weaknesses.forEach((weakness, index) => {
        addText(`${index + 1}. ${weakness}`);
      });
    } else {
      addText('No major weaknesses identified.');
    }

    // Strength Improvement Actions
    doc.setFont('helvetica', 'bold');
    addText('STRENGTH IMPROVEMENT ACTIONS', 14);

    doc.setFont('helvetica', 'normal');

    if (strengthSuggestions.length > 0) {
      strengthSuggestions.forEach((suggestion, index) => {
        addText(`${index + 1}. ${suggestion}`);
      });
    } else {
      addText('No additional improvement actions available.');
    }

    // Smart Recommendation: Relevant Skills
    doc.setFont('helvetica', 'bold');
    addText('RELEVANT SKILLS TO HIGHLIGHT', 14);

    doc.setFont('helvetica', 'normal');

    if (relevantSkillsToHighlight.length > 0) {
      relevantSkillsToHighlight.forEach((skill, index) => {
        addText(`${index + 1}. ${skill}`);
      });
    } else {
      addText('No additional skill recommendations available.');
    }

    // Smart Recommendation: Professional Summary
    doc.setFont('helvetica', 'bold');
    addText('PROFESSIONAL SUMMARY SUGGESTIONS', 14);

    doc.setFont('helvetica', 'normal');

    if (professionalSummarySuggestions.length > 0) {
      professionalSummarySuggestions.forEach((suggestion, index) => {
        addText(`${index + 1}. ${suggestion}`);
      });
    } else {
      addText('No professional summary suggestions available.');
    }

    // Smart Recommendation: Projects
    doc.setFont('helvetica', 'bold');
    addText('RECOMMENDED PROJECT IDEAS', 14);

    doc.setFont('helvetica', 'normal');

    if (projectRecommendations.length > 0) {
      projectRecommendations.forEach((project, index) => {
        addText(`${index + 1}. ${project}`);
      });
    } else {
      addText('No project recommendations available.');
    }

    // Smart Recommendation: Role-specific Tips
    doc.setFont('helvetica', 'bold');
    addText('ROLE-SPECIFIC CAREER TIPS', 14);

    doc.setFont('helvetica', 'normal');

    if (roleSpecificTips.length > 0) {
      roleSpecificTips.forEach((tip, index) => {
        addText(`${index + 1}. ${tip}`);
      });
    } else {
      addText('No role-specific tips available.');
    }

    // Disclaimer
    y += 5;

    doc.setFont('helvetica', 'italic');

    addText(
      'Note: This report uses keyword-based skill matching and rule-based job role detection. Resume quality and ATS keyword checks use predefined keywords and section checks. Recommendations are rule-based suggestions. This is not an official ATS score or a guarantee of job selection. Add skills and experience to your resume only when they genuinely reflect your abilities.',
      9,
      6
    );

    // Download PDF
    doc.save('ResumeAI_Analysis_Report.pdf');
  };

  return (

    <div className="app">

      {/* Navigation */}
      <nav className="navbar">

        <h2 className="logo">ResumeAI<span>.</span></h2>

        <div className="nav-links">
          <a href="#home">Home</a>
          <a href="#features">Features</a>
          <a href="#about">About</a>
        </div>

      </nav>

      {/* Hero Section */}
      <section className="hero" id="home">

        <div className="hero-content">

          <span className="hero-badge">
            ✨ Smart Resume Analyzer
          </span>

          <h1>
            Build a Resume That
            <span> Gets You Hired</span>
          </h1>

          <p>
            Analyze your resume, discover skill gaps,
            and improve your chances of getting your dream job.
          </p>

        </div>

        {/* Upload Section */}
        <div className="upload-box">

          <h2>Analyze Your Resume</h2>

          <p>
            Upload your PDF resume and enter your target job description.
          </p>

          <div className="upload-area">

            <div className="upload-icon">📄</div>

            <label htmlFor="resumeUpload">
              Choose Your Resume
            </label>

            <input
              id="resumeUpload"
              type="file"
              accept=".pdf,application/pdf"
              onChange={handleFileChange}
            />

            <small>PDF format only · Maximum 5 MB</small>

          </div>

          {error && (
            <p className="error-message">{error}</p>
          )}

          {resume && (

            <div className="file-info">

              <span>✅ {resume.name}</span>

              <button onClick={removeResume}>
                Remove
              </button>

            </div>

          )}

          <label className="input-label">
            Job Description
          </label>

          <textarea
            placeholder="Paste the job description here..."
            rows="6"
            value={jobDescription}
            onChange={(e) => setJobDescription(e.target.value)}
          />

          <button
            className="analyze-btn"
            onClick={handleAnalyze}
            disabled={loading}
          >
            {loading ? 'Analyzing Your Resume...' : 'Analyze Resume →'}
          </button>

        </div>

      </section>

      {/* Analysis Dashboard */}
      {analysis && (

        <section className="dashboard">

          <div className="dashboard-heading">

            <span>ANALYSIS REPORT</span>

            <h2>Your Resume Insights</h2>

            <p>
              Here's how your resume matches the job requirements.
            </p>

          </div>

          {/* Detected Job Role */}
          <div className="detected-role-card">

            <div className="role-icon">💼</div>

            <div>
              <span>DETECTED JOB ROLE</span>

              <h2>{detectedRole}</h2>

              <p>Identified from the job description</p>
            </div>

          </div>

          {/* Score Section */}
          <div className="score-container">

            <div
              className="score-circle"
              style={{
                background: `conic-gradient(#635bff ${matchScore}%, #e9eaf0 ${matchScore}%)`
              }}
            >

              <div className="score-inner">

                <h1>{matchScore.toFixed(0)}%</h1>

                <span>Match Score</span>

              </div>

            </div>

            <div className="score-description">

              <h3>
                {matchScore >= 80
                  ? 'Excellent Match! 🎉'
                  : matchScore >= 50
                  ? 'Good Progress! 👍'
                  : 'Room for Improvement 💡'}
              </h3>

              <p>
                Your resume matches {matchedSkills.length} out of
                {` ${totalSkills}`} identified job skills.
              </p>

              <span className="score-note">
                Keyword-based analysis
              </span>

            </div>

          </div>

          {/* Summary Cards */}
          <div className="dashboard-cards">

            <div className="dashboard-card total-card">
              <span>📊</span>
              <p>Total Skills</p>
              <h2>{totalSkills}</h2>
            </div>

            <div className="dashboard-card matched-card">
              <span>✅</span>
              <p>Matched Skills</p>
              <h2>{matchedSkills.length}</h2>
            </div>

            <div className="dashboard-card missing-card">
              <span>⚠️</span>
              <p>Missing Skills</p>
              <h2>{missingSkills.length}</h2>
            </div>

          </div>

          {/* Skills Analysis */}
          <div className="skills-dashboard">

            <div className="skills-section">

              <h3>✅ Matching Skills</h3>

              <p>Skills found in your resume.</p>

              <div className="skill-list">

                {matchedSkills.length > 0 ? (

                  matchedSkills.map((skill, index) => (
                    <span className="skill-tag" key={index}>
                      {skill}
                    </span>
                  ))

                ) : (

                  <p>No matching skills found.</p>

                )}

              </div>

            </div>

            <div className="skills-section">

              <h3>❌ Missing Skills</h3>

              <p>Skills required by the job description.</p>

              <div className="skill-list">

                {missingSkills.length > 0 ? (

                  missingSkills.map((skill, index) => (
                    <span className="missing-tag" key={index}>
                      {skill}
                    </span>
                  ))

                ) : (

                  <p>No missing skills found.</p>

                )}

              </div>

            </div>

          </div>

          {/* Personalized Improvement Suggestions */}
          <div className="suggestions-section">

            <h3>💡 Personalized Resume Improvement Suggestions</h3>

            <p>
              Recommendations based on your detected job role
              and missing skills.
            </p>

            {suggestions.length > 0 ? (

              <ul>
                {suggestions.map((suggestion, index) => (
                  <li key={index}>{suggestion}</li>
                ))}
              </ul>

            ) : (

              <p>No suggestions available.</p>

            )}

          </div>

          {/* Resume Quality Analysis */}
          <div className="suggestions-section">

            <h3>📋 Resume Quality Analysis</h3>

            <p>
              Check whether your resume contains important sections
              and measurable achievements.
            </p>

            {resumeQuality.length > 0 ? (

              <ul>
                {resumeQuality.map((item, index) => {

                  const isPresent =
                    item.includes('Present') ||
                    item.includes('Found');

                  return (
                    <li key={index}>
                      {isPresent ? '✅ ' : '⚠️ '}
                      {item}
                    </li>
                  );

                })}
              </ul>

            ) : (

              <p>Resume quality analysis is not available.</p>

            )}

          </div>

          {/* ATS Keyword Optimization */}
          <div className="suggestions-section">

            <h3>🎯 ATS Keyword Optimization</h3>

            <p>
              Important job description keywords that were not
              found in your resume.
            </p>

            {missingKeywords.length > 0 ? (

              <div className="skill-list">

                {missingKeywords.map((keyword, index) => (
                  <span className="missing-tag" key={index}>
                    {keyword}
                  </span>
                ))}

              </div>

            ) : (

              <p>
                No missing keywords found in the supported keyword list. 🎉
              </p>

            )}

            <h3 style={{ marginTop: '25px' }}>
              💡 Keyword Optimization Suggestions
            </h3>

            {keywordSuggestions.length > 0 ? (

              <ul>
                {keywordSuggestions.map((suggestion, index) => (
                  <li key={index}>{suggestion}</li>
                ))}
              </ul>

            ) : (

              <p>No keyword suggestions available.</p>

            )}

          </div>

          {/* Resume Strength Analysis */}
          <div className="suggestions-section">

            <h3>💪 Resume Strength Analysis</h3>

            <p>
              Understand your resume's strengths, identify areas
              that need improvement, and discover actionable steps.
            </p>

            <h3 style={{ marginTop: '25px' }}>
              ✅ Resume Strengths
            </h3>

            {strengths.length > 0 ? (

              <ul>
                {strengths.map((strength, index) => (
                  <li key={index}>✅ {strength}</li>
                ))}
              </ul>

            ) : (

              <p>No resume strengths identified.</p>

            )}

            <h3 style={{ marginTop: '25px' }}>
              ⚠️ Areas to Improve
            </h3>

            {weaknesses.length > 0 ? (

              <ul>
                {weaknesses.map((weakness, index) => (
                  <li key={index}>⚠️ {weakness}</li>
                ))}
              </ul>

            ) : (

              <p>No major weaknesses identified.</p>

            )}

            <h3 style={{ marginTop: '25px' }}>
              🚀 Improvement Actions
            </h3>

            {strengthSuggestions.length > 0 ? (

              <ul>
                {strengthSuggestions.map((suggestion, index) => (
                  <li key={index}>
                    {index + 1}. {suggestion}
                  </li>
                ))}
              </ul>

            ) : (

              <p>No additional improvement actions available.</p>

            )}

          </div>

          {/* Smart Resume Recommendations */}
          <div className="suggestions-section">

            <h3>🚀 Smart Resume Recommendations</h3>

            <p>
              Additional recommendations based on your detected
              job role and the skills identified in your resume.
            </p>

            {/* Relevant Skills */}
            <h3 style={{ marginTop: '25px' }}>
              ⭐ Relevant Skills to Highlight
            </h3>

            {relevantSkillsToHighlight.length > 0 ? (

              <div className="skill-list">

                {relevantSkillsToHighlight.map((skill, index) => (
                  <span className="skill-tag" key={index}>
                    {skill}
                  </span>
                ))}

              </div>

            ) : (

              <p>No additional skill recommendations available.</p>

            )}

            {/* Professional Summary */}
            <h3 style={{ marginTop: '25px' }}>
              📝 Professional Summary Suggestions
            </h3>

            {professionalSummarySuggestions.length > 0 ? (

              <ul>

                {professionalSummarySuggestions.map((suggestion, index) => (
                  <li key={index}>
                    {suggestion}
                  </li>
                ))}

              </ul>

            ) : (

              <p>No professional summary suggestions available.</p>

            )}

            {/* Project Recommendations */}
            <h3 style={{ marginTop: '25px' }}>
              💻 Recommended Projects
            </h3>

            {projectRecommendations.length > 0 ? (

              <ul>

                {projectRecommendations.map((project, index) => (
                  <li key={index}>
                    {project}
                  </li>
                ))}

              </ul>

            ) : (

              <p>No project recommendations available.</p>

            )}

            {/* Role-specific Tips */}
            <h3 style={{ marginTop: '25px' }}>
              🎯 Role-Specific Career Tips
            </h3>

            {roleSpecificTips.length > 0 ? (

              <ul>

                {roleSpecificTips.map((tip, index) => (
                  <li key={index}>
                    {tip}
                  </li>
                ))}

              </ul>

            ) : (

              <p>No role-specific tips available.</p>

            )}

            <p style={{ marginTop: '20px', fontSize: '13px' }}>
              Note: These are rule-based recommendations. Project ideas
              are suggestions to build, not completed project claims.
              Include only skills and experience that genuinely reflect
              your abilities.
            </p>

          </div>

          {/* Download Report Button */}
          <div className="download-section">

            <h3>📥 Download Your Analysis</h3>

            <p>Save your resume analysis as a PDF report.</p>

            <button
              className="download-btn"
              onClick={handleDownloadReport}
            >
              ⬇ Download PDF Report
            </button>

          </div>

          {/* Extracted Resume */}
          <details className="resume-details">

            <summary>📄 View Extracted Resume Text</summary>

            <pre>{result.resumeText}</pre>

          </details>

        </section>

      )}

      {/* Features */}
      <section className="features" id="features">

        <h2>Why Choose ResumeAI?</h2>

        <div className="feature-cards">

          <div className="card">
            <h3>📊 Resume Analysis</h3>
            <p>Understand how your resume matches job requirements.</p>
          </div>

          <div className="card">
            <h3>🎯 Skill Analysis</h3>
            <p>Discover your matching and missing skills.</p>
          </div>

          <div className="card">
            <h3>🤖 Improvement Tips</h3>
            <p>Identify opportunities to improve your resume.</p>
          </div>

        </div>

      </section>

      {/* Footer */}
      <footer id="about">

        <h3>ResumeAI.</h3>

        <p>Build better resumes. Discover better opportunities.</p>

        <p>© 2026 ResumeAI. Built with React and Java.</p>

      </footer>

    </div>

  );
}

export default App;
