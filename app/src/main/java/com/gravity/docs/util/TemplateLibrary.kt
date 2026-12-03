package com.gravity.docs.util

data class DocTemplate(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val htmlContent: String
)

object TemplateLibrary {
    val templates: List<DocTemplate> = listOf(
        DocTemplate(
            id = "resume",
            name = "Modern Resume",
            category = "Career",
            description = "Clean professional resume with headings and bullet points",
            htmlContent = """
                <h1>Your Full Name</h1>
                <p>City, Country &bull; phone@example.com &bull; +91 00000 00000</p>
                <hr>
                <h2>Summary</h2>
                <p>Write a crisp 2-3 sentence overview of your core skills, achievements, and career focus.</p>
                <h2>Experience</h2>
                <h3>Role Title &mdash; Company Name</h3>
                <p><em>Month YYYY &ndash; Present</em></p>
                <ul>
                  <li>Delivered key project milestone with measurable impact.</li>
                  <li>Collaborated across teams to streamline daily workflows.</li>
                </ul>
                <h2>Education</h2>
                <p><strong>Degree Name</strong>, University Name (YYYY)</p>
                <h2>Skills</h2>
                <p>Skill 1, Skill 2, Skill 3, Skill 4</p>
            """.trimIndent()
        ),
        DocTemplate(
            id = "meeting_notes",
            name = "Meeting Notes",
            category = "Work",
            description = "Structured agenda, attendees, discussion & action checklist",
            htmlContent = """
                <h1>Meeting Notes</h1>
                <p><strong>Date:</strong> DD/MM/YYYY &nbsp;|&nbsp; <strong>Attendees:</strong> Add names</p>
                <hr>
                <h2>Agenda</h2>
                <ol>
                  <li>Review progress on current milestones</li>
                  <li>Discuss blockers and key decisions</li>
                  <li>Assign next steps</li>
                </ol>
                <h2>Notes</h2>
                <p>Capture key points discussed during the meeting here...</p>
                <h2>Action Items</h2>
                <ul class="gravity-checklist">
                  <li><input type="checkbox"> Follow up on open deliverables</li>
                  <li><input type="checkbox"> Share updated timeline</li>
                </ul>
            """.trimIndent()
        ),
        DocTemplate(
            id = "letter",
            name = "Formal Letter",
            category = "Letters",
            description = "Standard business or application letter format",
            htmlContent = """
                <p><strong>Your Name</strong><br>Your Address<br>Date: DD/MM/YYYY</p>
                <p><br></p>
                <p><strong>Recipient Name</strong><br>Organization Name<br>Recipient Address</p>
                <p><br></p>
                <p><strong>Subject:</strong> Clear and concise subject line</p>
                <p>Dear Recipient,</p>
                <p>Write the opening paragraph stating the purpose of your letter clearly.</p>
                <p>Add supporting details in the second paragraph.</p>
                <p>Thank you for your time and consideration.</p>
                <p>Sincerely,<br><strong>Your Name</strong></p>
            """.trimIndent()
        ),
        DocTemplate(
            id = "study_notes",
            name = "Class / Study Notes",
            category = "Education",
            description = "Topic headings, key definitions, and revision table",
            htmlContent = """
                <h1>Subject &mdash; Chapter Title</h1>
                <p><em>Date &bull; Topic Overview</em></p>
                <hr>
                <h2>Key Concepts</h2>
                <ul>
                  <li><strong>Concept 1:</strong> Short explanation in your own words.</li>
                  <li><strong>Concept 2:</strong> Important formula or definition.</li>
                </ul>
                <h2>Quick Comparison Table</h2>
                <table>
                  <tr><th>Term</th><th>Meaning</th><th>Example</th></tr>
                  <tr><td>Item A</td><td>Description</td><td>Example A</td></tr>
                  <tr><td>Item B</td><td>Description</td><td>Example B</td></tr>
                </table>
                <h2>Revision Checklist</h2>
                <ul class="gravity-checklist">
                  <li><input type="checkbox"> Revise highlighted definitions</li>
                  <li><input type="checkbox"> Practice 5 sample questions</li>
                </ul>
            """.trimIndent()
        ),
        DocTemplate(
            id = "project_proposal",
            name = "Project Proposal",
            category = "Work",
            description = "Goals, scope, timeline table, and budget outline",
            htmlContent = """
                <h1>Project Proposal</h1>
                <p><strong>Prepared by:</strong> Your Name</p>
                <hr>
                <h2>1. Objective</h2>
                <p>Describe the problem you are solving and the expected outcome.</p>
                <h2>2. Deliverables &amp; Timeline</h2>
                <table>
                  <tr><th>Phase</th><th>Deliverable</th><th>Target Date</th></tr>
                  <tr><td>Phase 1</td><td>Research &amp; Plan</td><td>Week 1</td></tr>
                  <tr><td>Phase 2</td><td>Execution</td><td>Week 2&ndash;3</td></tr>
                  <tr><td>Phase 3</td><td>Review &amp; Launch</td><td>Week 4</td></tr>
                </table>
                <h2>3. Next Steps</h2>
                <p>Outline immediate actions required to kick off the project.</p>
            """.trimIndent()
        ),
        DocTemplate(
            id = "todo_list",
            name = "Daily To-Do Checklist",
            category = "Personal",
            description = "Interactive morning, work, and evening checklists",
            htmlContent = """
                <h1>Daily To-Do List</h1>
                <p><em>Focus on the top 3 priorities today.</em></p>
                <h2>Top Priorities</h2>
                <ul class="gravity-checklist">
                  <li><input type="checkbox"> Priority task #1</li>
                  <li><input type="checkbox"> Priority task #2</li>
                  <li><input type="checkbox"> Priority task #3</li>
                </ul>
                <h2>Quick Notes</h2>
                <p>Jot down ideas or reminders here...</p>
            """.trimIndent()
        )
    )
}
