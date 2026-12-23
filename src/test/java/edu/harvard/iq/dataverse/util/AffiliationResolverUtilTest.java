package edu.harvard.iq.dataverse.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.harvard.iq.dataverse.DatasetFieldServiceBean;
import edu.harvard.iq.dataverse.RorAffiliationDetails;
import edu.harvard.iq.dataverse.util.json.JsonUtil;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.json.JsonObject;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * MADROÑO: a "https://ror.org/&lt;id&gt; deptMadrono:&lt;deptId&gt;"
 * affiliation must export only the institution and its ROR, never the
 * department. Plain-text affiliations are unchanged.
 */
public class AffiliationResolverUtilTest {

    private static final String ROR = "https://ror.org/03ths8210";
    private static final String ROR_WITH_DEPARTMENT = ROR + " deptMadrono:uc3m0002";
    private static final String ORG_NAME = "Universidad Carlos III de Madrid";

    @Test
    public void testNormalizeAffiliation() {
        assertEquals(ROR, AffiliationResolverUtil.normalizeAffiliation(ROR_WITH_DEPARTMENT));
        assertEquals(ROR, AffiliationResolverUtil.normalizeAffiliation(ROR));
        assertEquals("Universidad Carlos III de Madrid",
                AffiliationResolverUtil.normalizeAffiliation("Universidad Carlos III de Madrid"));
        assertEquals("", AffiliationResolverUtil.normalizeAffiliation(""));
    }

    @Test
    public void testResolveRorWithDepartment() {
        try (MockedStatic<CDI> cdiMock = mockCdiVocabularyLookup()) {
            RorAffiliationDetails details = AffiliationResolverUtil.resolveRorDetails(ROR_WITH_DEPARTMENT);

            assertEquals(ORG_NAME, details.getOrgName());
            assertEquals(ROR, details.getAttributes().get("affiliationIdentifier"));
            assertEquals("ROR", details.getAttributes().get("affiliationIdentifierScheme"));
            assertEquals("https://ror.org", details.getAttributes().get("schemeURI"));
            assertFalse(details.getOrgName().contains("deptMadrono"));
            assertFalse(details.getAttributes().values().toString().contains("deptMadrono"));
        }
    }

    @Test
    public void testResolvePlainAffiliationUnchanged() {
        // No CDI mock needed: plain text never triggers a vocabulary lookup.
        RorAffiliationDetails details = AffiliationResolverUtil.resolveRorDetails("Some Institute of Technology");

        assertEquals("Some Institute of Technology", details.getOrgName());
        assertTrue(details.getAttributes().isEmpty());
    }

    private MockedStatic<CDI> mockCdiVocabularyLookup() {
        DatasetFieldServiceBean mockService = Mockito.mock(DatasetFieldServiceBean.class);
        JsonObject term = JsonUtil.createObjectBuilder().add("termName", ORG_NAME).build();
        Mockito.when(mockService.getExternalVocabularyValue(ROR)).thenReturn(term);

        CDI<Object> mockCdi = Mockito.mock(CDI.class);
        Instance<Object> mockInstance = Mockito.mock(Instance.class);
        Mockito.when(mockCdi.select(Mockito.any(Class.class))).thenReturn(mockInstance);
        Mockito.when(mockCdi.select(Mockito.any(Class.class), Mockito.any(java.lang.annotation.Annotation[].class)))
                .thenReturn(mockInstance);
        Mockito.when(mockInstance.get()).thenReturn(mockService);

        MockedStatic<CDI> cdiMock = Mockito.mockStatic(CDI.class);
        cdiMock.when(CDI::current).thenReturn(mockCdi);
        return cdiMock;
    }
}
