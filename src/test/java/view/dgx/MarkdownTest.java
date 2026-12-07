package view.dgx;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MarkdownTest {
    @Test
    void paragraphsAndInlineStyles() {
        assertEquals("<p>This is <b>limited</b> enrolment.</p><p><i>Special Requirement</i></p>",
                Markdown.toHtml("This is **limited** enrolment.\n\n_Special Requirement_"));
    }

    @Test
    void bulletAndNumberedLists() {
        assertEquals("<p>Courses:</p><ul><li>CSC148H1</li><li>CSC165H1/ CSC240H1</li></ul>"
                        + "<ol><li>First period only.</li><li>Plan ahead.</li></ol><p>End</p>",
                Markdown.toHtml("Courses:\n- CSC148H1\n  - CSC165H1/ CSC240H1\n1. First period only.\n2. Plan ahead.\n"
                        + "End"));
    }

    @Test
    void escapesHtmlAndLeavesSnakeCaseAlone() {
        assertEquals("<p>a &lt; b &amp; c, min_grade_x</p>", Markdown.toHtml("a < b & c, min_grade_x"));
    }

    @Test
    void closesAListAtTheEnd() {
        assertEquals("<ul><li>**not bold</li></ul>", Markdown.toHtml("* **not bold"));
    }
}
