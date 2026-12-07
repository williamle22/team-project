package use_case.check_graduation;

import entity.catalog.BreadthCategory;
import entity.requirement.AndReq;
import entity.requirement.AverageReq;
import entity.requirement.ChooseReq;
import entity.requirement.CourseFilter;
import entity.requirement.CourseReq;
import entity.requirement.CreditsReq;
import entity.requirement.GpaReq;
import entity.requirement.NotReq;
import entity.requirement.OrReq;
import entity.requirement.ProfileReq;
import entity.requirement.ProgramReq;
import entity.requirement.Requirement;
import entity.requirement.RequirementVisitor;
import entity.requirement.RowRefReq;
import entity.requirement.TextKind;
import entity.requirement.TextReq;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Prints a requirement tree as one line of plain text, close to the calendar's wording, such as
 * {@code "CSC263H1/CSC265H1"} or {@code "4 of Requirements 6-10"}. It leaves out permission fallbacks inside an OR, and
 * prints {@code X or not X} as {@code "X (optional)"}.
 */
public final class PlainRequirementPrinter implements RequirementVisitor<String> {
    /**
     * Returns the text for {@code r}, followed by {@code " (may be taken concurrently)"} if {@code r} may be taken
     * concurrently.
     */
    public String print(Requirement r) {
        return r.accept(this) + (r.isConcurrent() ? " (may be taken concurrently)" : "");
    }

    @Override
    public String visitAnd(AndReq node) {
        List<Requirement> items = flatten(node.getItems(), AndReq.class);
        List<String> parts = items.stream().filter(i -> !isRow(i)).map(this::print).collect(Collectors.toList());
        List<Integer> rows = rowsOf(items);
        if (!rows.isEmpty()) {
            parts.add(rows(rows, " and "));
        }
        boolean nested = parts.stream().anyMatch(p -> p.contains(", ") || p.contains(" or "));
        return String.join(nested ? "; " : ", ", parts);
    }

    @Override
    public String visitOr(OrReq node) {
        List<Requirement> items = withoutPermission(flatten(node.getItems(), OrReq.class));
        if (items.size() == 1) {
            return print(items.get(0));
        }
        if (items.size() == 2 && items.get(1).equals(new NotReq(items.get(0), false))) {
            return print(items.get(0)) + " (optional)";
        }
        if (allRows(items)) {
            return rows(rowsOf(items), " or ");
        }
        String separator = items.stream().allMatch(PlainRequirementPrinter::isPlainCourse) ? "/" : " or ";
        return items.stream().map(i -> group(print(i))).collect(Collectors.joining(separator));
    }

    @Override
    public String visitChoose(ChooseReq node) {
        List<Requirement> items = node.getItems();
        if (allRows(items)) {
            return node.getCount() + " of " + rows(rowsOf(items), ", ");
        }
        return node.getCount() + " of: " + items.stream().map(i -> group(print(i))).collect(Collectors.joining(", "));
    }

    @Override
    public String visitNot(NotReq node) {
        String item = group(print(node.getItem()));
        return (node.getItem() instanceof CourseReq ? "without " : "not ") + item;
    }

    @Override
    public String visitCourse(CourseReq node) {
        return node.getCode() + node.getMinGrade().map(g -> " (min. " + g + "%)").orElse("");
    }

    @Override
    public String visitCredits(CreditsReq node) {
        if (node.getMaxAmount().isPresent() && node.getAmount() == 0) {
            return "at most " + credits(node.getMaxAmount().get()) + describe(node.getFilter());
        }
        return credits(node.getAmount()) + describe(node.getFilter());
    }

    @Override
    public String visitAverage(AverageReq node) {
        return "an average of at least " + node.getMinGrade() + "%" + describe(node.getFilter())
                + node.getAmount().map(a -> " over " + credits(a)).orElse("");
    }

    @Override
    public String visitGpa(GpaReq node) {
        return "a GPA of at least " + String.format("%.2f", node.getMinGpa())
                + node.getScope().map(s -> " (" + s + ")").orElse("");
    }

    @Override
    public String visitProgram(ProgramReq node) {
        return node.getText();
    }

    @Override
    public String visitRowRef(RowRefReq node) {
        return rows(node.getRows(), " or ");
    }

    @Override
    public String visitProfile(ProfileReq node) {
        return node.getText();
    }

    @Override
    public String visitText(TextReq node) {
        return node.getText();
    }

    private static List<Requirement> flatten(List<Requirement> items, Class<? extends Requirement> type) {
        List<Requirement> flat = new ArrayList<>();
        for (Requirement item : items) {
            if (type.isInstance(item) && !item.isConcurrent()) {
                flat.addAll(flatten(children(item), type));
            } else {
                flat.add(item);
            }
        }
        return flat;
    }

    private static List<Requirement> children(Requirement r) {
        return r instanceof AndReq ? ((AndReq) r).getItems() : ((OrReq) r).getItems();
    }

    private static boolean allRows(List<Requirement> items) {
        return !items.isEmpty() && items.stream().allMatch(PlainRequirementPrinter::isRow);
    }

    private static List<Integer> rowsOf(List<Requirement> items) {
        List<Integer> rows = new ArrayList<>();
        items.stream().filter(PlainRequirementPrinter::isRow).forEach(i -> rows.addAll(((RowRefReq) i).getRows()));
        return rows;
    }

    private static List<Requirement> withoutPermission(List<Requirement> items) {
        List<Requirement> kept = items.stream()
                .filter(i -> !(i instanceof TextReq && ((TextReq) i).getKind() == TextKind.PERMISSION))
                .collect(Collectors.toList());
        return kept.isEmpty() ? items : kept;
    }

    private static boolean isPlainCourse(Requirement r) {
        return r instanceof CourseReq && ((CourseReq) r).getMinGrade().isEmpty() && !r.isConcurrent();
    }

    private static boolean isRow(Requirement r) {
        return r instanceof RowRefReq && ((RowRefReq) r).getRows().size() == 1 && !r.isConcurrent();
    }

    private static String group(String text) {
        boolean list = text.contains(", ") || text.contains("; ") || text.contains(" or ");
        return list ? "(" + text + ")" : text;
    }

    private static String rows(List<Integer> rows, String last) {
        List<String> parts = new ArrayList<>();
        int start = 0;
        for (int i = 1; i <= rows.size(); i++) {
            if (i == rows.size() || rows.get(i) != rows.get(i - 1) + 1) {
                if (i - start >= 3) {
                    parts.add(rows.get(start) + "-" + rows.get(i - 1));
                } else {
                    rows.subList(start, i).forEach(r -> parts.add(String.valueOf(r)));
                }
                start = i;
            }
        }
        return (rows.size() == 1 ? "Requirement " : "Requirements ") + joinLast(parts, last);
    }

    private static String joinLast(List<?> values, String last) {
        List<String> strings = values.stream().map(String::valueOf).collect(Collectors.toList());
        int n = strings.size();
        return n == 1 ? strings.get(0) : String.join(", ", strings.subList(0, n - 1)) + last + strings.get(n - 1);
    }

    private static String credits(double amount) {
        return String.format("%.1f", amount) + (amount <= 1.0 ? " credit" : " credits");
    }

    private static String describe(CourseFilter f) {
        StringBuilder sb = new StringBuilder();
        if (!f.getCourses().isEmpty()) {
            sb.append(" from ").append(joinLast(f.getCourses(), ", "));
        }
        if (!f.getDesignators().isEmpty()) {
            sb.append(" in ").append(slashes(f.getDesignators()));
        }
        if (!f.getLevels().isEmpty()) {
            sb.append(" at the ").append(slashes(f.getLevels())).append(" level");
        }
        if (f.getBreadth().size() == 1) {
            int number = f.getBreadth().get(0);
            sb.append(" in breadth ").append(number)
                    .append(" (").append(BreadthCategory.fromInt(number).getDisplayName()).append(")");
        } else if (!f.getBreadth().isEmpty()) {
            sb.append(" in breadth ").append(slashes(f.getBreadth()));
        }
        if (!f.getLists().isEmpty()) {
            sb.append(" from ").append(joinLast(f.getLists(), " or "));
        }
        if (!f.getExclude().isEmpty()) {
            sb.append(" excluding ").append(joinLast(f.getExclude(), ", "));
        }
        if (!f.getExcludeDesignators().isEmpty()) {
            sb.append(" outside ").append(slashes(f.getExcludeDesignators()));
        }
        if (f.isTransfer()) {
            sb.append(" from transfer credits");
        }
        if (f.isPerDesignator()) {
            sb.append(" with the same designator");
        }
        f.getMinGrade().ifPresent(g -> sb.append(" with at least ").append(g).append("%"));
        return sb.toString();
    }

    private static String slashes(List<?> values) {
        return values.stream().map(String::valueOf).collect(Collectors.joining("/"));
    }
}
