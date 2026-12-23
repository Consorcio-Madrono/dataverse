package edu.harvard.iq.dataverse.pidproviders.doi.datacite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/**
 * MADROÑO: ISO 639-1 conversion for the DataCite primary language.
 */
public class DOIDataCiteRegisterServiceTest {

    @Test
    public void testIso6391FromIdentifier() {
        assertEquals("es", DOIDataCiteRegisterService.getIso6391LanguageCode("spa"));
        assertEquals("en", DOIDataCiteRegisterService.getIso6391LanguageCode("eng"));
        assertEquals("ca", DOIDataCiteRegisterService.getIso6391LanguageCode("cat"));
        assertEquals("eu", DOIDataCiteRegisterService.getIso6391LanguageCode("eus"));
        assertEquals("gl", DOIDataCiteRegisterService.getIso6391LanguageCode("glg"));
        assertEquals("es", DOIDataCiteRegisterService.getIso6391LanguageCode("es"));
    }

    @Test
    public void testIso6391FromEnglishName() {
        assertEquals("es", DOIDataCiteRegisterService.getIso6391LanguageCode("Spanish, Castilian"));
        assertEquals("es", DOIDataCiteRegisterService.getIso6391LanguageCode("Castilian, Spanish"));
        assertEquals("es", DOIDataCiteRegisterService.getIso6391LanguageCode("Spanish"));
        assertEquals("ca", DOIDataCiteRegisterService.getIso6391LanguageCode("Catalan, Valencian"));
        assertEquals("en", DOIDataCiteRegisterService.getIso6391LanguageCode("English"));
    }

    @Test
    public void testIso6391NoMapping() {
        // Asturian has no ISO 639-1 code; "Not applicable" is not a language.
        assertNull(DOIDataCiteRegisterService.getIso6391LanguageCode("ast"));
        assertNull(DOIDataCiteRegisterService.getIso6391LanguageCode("Asturian"));
        assertNull(DOIDataCiteRegisterService.getIso6391LanguageCode("Not applicable"));
        assertNull(DOIDataCiteRegisterService.getIso6391LanguageCode(null));
        assertNull(DOIDataCiteRegisterService.getIso6391LanguageCode(""));
        assertNull(DOIDataCiteRegisterService.getIso6391LanguageCode("null"));
    }
}
