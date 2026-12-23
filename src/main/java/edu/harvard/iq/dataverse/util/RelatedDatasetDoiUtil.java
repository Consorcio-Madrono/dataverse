package edu.harvard.iq.dataverse.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * MADROÑO (Marisa's request): the citation {@code relatedDatasets} field is
 * free text (a citation, a URL, or just an identifier), unlike the compound
 * related-publication field, so a related dataset's DOI cannot be read from
 * a separate identifier subfield. This helper searches each free-text value
 * for DOIs so the DataCite and OpenAIRE exports can send them as
 * {@code relatedIdentifier} elements, as they already do for related
 * publications.
 */
public class RelatedDatasetDoiUtil {

    /**
     * Matches a DOI in the forms people write in free text:
     * {@code https://doi.org/10.xxxx/...}, {@code http://dx.doi.org/...},
     * {@code doi.org/...}, {@code doi://10.xxxx/...}, {@code doi:10.xxxx/...}
     * and the bare {@code 10.xxxx/...}. The capturing group is the bare DOI.
     * The suffix runs to the next whitespace or quote/angle bracket; trailing
     * sentence punctuation is trimmed afterwards by {@link #trimDoi(String)}.
     */
    private static final Pattern DOI_PATTERN = Pattern.compile(
            "(?i)(?<![A-Za-z0-9/])(?:(?:https?://)?(?:dx\\.)?doi\\.org/|doi://|doi:\\s*)?"
            + "(10\\.\\d{4,9}(?:\\.\\d+)*/[^\\s<>\"']+)");

    private RelatedDatasetDoiUtil() {
    }

    /**
     * Extract every DOI from one free-text related-dataset value, normalised
     * to the bare DOI (no resolver URL, no {@code doi:} prefix), in the order
     * found and without duplicates (DOIs are case-insensitive). Returns an
     * empty list when the value contains no DOI.
     */
    public static List<String> extractDois(String value) {
        List<String> dois = new ArrayList<>();
        if (value == null || value.isBlank()) {
            return dois;
        }
        Set<String> seen = new LinkedHashSet<>();
        Matcher matcher = DOI_PATTERN.matcher(value);
        while (matcher.find()) {
            String doi = trimDoi(matcher.group(1));
            if (doi != null && seen.add(doi.toLowerCase(Locale.ROOT))) {
                dois.add(doi);
            }
        }
        return dois;
    }

    /**
     * Trim punctuation that belongs to the surrounding sentence rather than
     * the DOI. Conservative on purpose: DOIs may legitimately contain
     * parentheses and semicolons, so a closing bracket is only trimmed when
     * it is unbalanced within the candidate, and a semicolon only at the very
     * end. Returns null when nothing that looks like a DOI suffix remains.
     */
    static String trimDoi(String candidate) {
        String doi = candidate;
        boolean changed = true;
        while (changed && !doi.isEmpty()) {
            changed = false;
            char last = doi.charAt(doi.length() - 1);
            if (".,;:!?".indexOf(last) >= 0) {
                doi = doi.substring(0, doi.length() - 1);
                changed = true;
            } else if (last == ')' && count(doi, ')') > count(doi, '(')) {
                doi = doi.substring(0, doi.length() - 1);
                changed = true;
            } else if (last == ']' && count(doi, ']') > count(doi, '[')) {
                doi = doi.substring(0, doi.length() - 1);
                changed = true;
            } else if (last == '}' && count(doi, '}') > count(doi, '{')) {
                doi = doi.substring(0, doi.length() - 1);
                changed = true;
            }
        }
        int slash = doi.indexOf('/');
        if (slash < 0 || slash == doi.length() - 1) {
            return null;
        }
        String suffix = doi.substring(slash + 1);
        if (suffix.chars().noneMatch(Character::isLetterOrDigit)) {
            return null;
        }
        return doi;
    }

    private static long count(String value, char c) {
        return value.chars().filter(ch -> ch == c).count();
    }
}
