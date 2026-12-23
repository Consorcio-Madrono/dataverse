package edu.harvard.iq.dataverse.util;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MADROÑO (Marisa's request): DOI extraction from free-text relatedDatasets
 * values.
 */
public class RelatedDatasetDoiUtilTest {

    @Test
    public void testEachDoiForm() {
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("https://doi.org/10.21950/ABCDEF"));
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("http://dx.doi.org/10.21950/ABCDEF"));
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("https://dx.doi.org/10.21950/ABCDEF"));
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("doi.org/10.21950/ABCDEF"));
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("doi://10.21950/ABCDEF"));
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("doi:10.21950/ABCDEF"));
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("DOI: 10.21950/ABCDEF"));
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("10.21950/ABCDEF"));
    }

    @Test
    public void testDoiInsideCitationSentence() {
        assertEquals(List.of("10.7910/DVN/TJCLKP"),
                RelatedDatasetDoiUtil.extractDois(
                        "Smith, Jane (2024). Related data. Harvard Dataverse. "
                        + "https://doi.org/10.7910/DVN/TJCLKP"));
        assertEquals(List.of("10.21950/UNECIG"),
                RelatedDatasetDoiUtil.extractDois(
                        "See also the earlier dataset (doi:10.21950/UNECIG) for details."));
    }

    @Test
    public void testTrailingPunctuationTrimmed() {
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("Related: 10.21950/ABCDEF."));
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("Related: 10.21950/ABCDEF, and more text"));
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("(https://doi.org/10.21950/ABCDEF)."));
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("[doi:10.21950/ABCDEF];"));
        assertEquals(List.of("10.21950/ABCDEF"),
                RelatedDatasetDoiUtil.extractDois("\"10.21950/ABCDEF\""));
    }

    @Test
    public void testDoiInternalPunctuationKept() {
        // Balanced parentheses and an internal semicolon can be part of a DOI.
        assertEquals(List.of("10.1002/(SICI)1097-0134(1999)"),
                RelatedDatasetDoiUtil.extractDois("doi:10.1002/(SICI)1097-0134(1999)"));
        assertEquals(List.of("10.1002/1097-0134;1"),
                RelatedDatasetDoiUtil.extractDois("See 10.1002/1097-0134;1 for the data."));
    }

    @Test
    public void testNoDoi() {
        assertTrue(RelatedDatasetDoiUtil.extractDois(null).isEmpty());
        assertTrue(RelatedDatasetDoiUtil.extractDois("").isEmpty());
        assertTrue(RelatedDatasetDoiUtil.extractDois("RelatedDatasets1").isEmpty());
        assertTrue(RelatedDatasetDoiUtil.extractDois(
                "Smith, Jane (2024). Related data. https://example.org/dataset/123").isEmpty());
        assertTrue(RelatedDatasetDoiUtil.extractDois("hdl:1902.1/111012").isEmpty());
    }

    @Test
    public void testMultipleDoisInOneValueAndDedupe() {
        assertEquals(List.of("10.21950/ABCDEF", "10.7910/DVN/TJCLKP"),
                RelatedDatasetDoiUtil.extractDois(
                        "First https://doi.org/10.21950/ABCDEF and then "
                        + "doi:10.7910/DVN/TJCLKP, plus 10.21950/abcdef again."));
    }
}
