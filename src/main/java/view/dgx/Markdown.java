package view.dgx;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts calendar Markdown to HTML. It handles paragraphs, bulleted and numbered lists, {@code **bold**}, and
 * {@code _italic_}, and escapes other HTML.
 */
final class Markdown {
    private static final Pattern BULLET = Pattern.compile("^\\s*[-*]\\s+(.*)$");
    private static final Pattern NUMBERED = Pattern.compile("^\\s*\\d+\\.\\s+(.*)$");

    private Markdown() {}

    static String toHtml(String markdown) {
        StringBuilder html = new StringBuilder();
        String list = null;
        for (String line : markdown.split("\n")) {
            Matcher bullet = BULLET.matcher(line);
            Matcher numbered = NUMBERED.matcher(line);
            String kind = bullet.matches() ? "ul" : numbered.matches() ? "ol" : null;
            if (!Objects.equals(kind, list)) {
                html.append(list == null ? "" : "</" + list + ">").append(kind == null ? "" : "<" + kind + ">");
                list = kind;
            }
            if (kind != null) {
                html.append("<li>").append(inline((bullet.matches() ? bullet : numbered).group(1))).append("</li>");
            } else if (!line.isBlank()) {
                html.append("<p>").append(inline(line.strip())).append("</p>");
            }
        }
        return html.append(list == null ? "" : "</" + list + ">").toString();
    }

    private static String inline(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>")
                   .replaceAll("(?<!\\w)_(.+?)_(?!\\w)", "<i>$1</i>");
    }
}
