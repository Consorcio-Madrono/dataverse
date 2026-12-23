
package edu.harvard.iq.dataverse.util;

import edu.harvard.iq.dataverse.DatasetFieldServiceBean;
import edu.harvard.iq.dataverse.ExternalIdentifier;
import edu.harvard.iq.dataverse.RorAffiliationDetails;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 *
 * @author stephenkraffmiller
 */
public class AffiliationResolverUtil {

    /**
     * MADROÑO. Department vocabulary feature: affiliations can be stored as
     * "https://ror.org/&lt;id&gt; deptMadrono:&lt;deptId&gt;". Only the ROR
     * identifies the organisation, so drop everything after it; the
     * department must never be sent in exported metadata. Plain-text
     * affiliations (and a bare ROR) are returned unchanged.
     */
    public static String normalizeAffiliation(String rawAffiliation) {
        if (rawAffiliation != null && rawAffiliation.startsWith("https://ror.org")) {
            int spaceIndex = rawAffiliation.indexOf(' ');
            if (spaceIndex != -1) {
                return rawAffiliation.substring(0, spaceIndex);
            }
        }
        return rawAffiliation;
    }

    /**
     * Resolves ROR details from an affiliation string and external vocabulary
     * lookup function.
     *
     * @param rawAffiliation
     * @param vocabularyLookup
     * @return
     */
    public static RorAffiliationDetails resolveRorDetails(
            String rawAffiliation) {

        Map<String, String> attributeMap = new HashMap<>();
        // MADROÑO: strip any deptMadrono department suffix before resolving.
        String affiliation = normalizeAffiliation(rawAffiliation);
        String orgName = affiliation;

        if (affiliation != null && ExternalIdentifier.ROR.isValidIdentifier(affiliation)) {
            JsonObject jo = getExternalVocabularyValue(affiliation);
            if (jo != null && jo.containsKey("termName")) {
                JsonValue termName = jo.get("termName");
                if (termName.getValueType() == JsonValue.ValueType.STRING) {
                    orgName = ((JsonString) termName).getString();
                }
            }

            attributeMap.put("schemeURI", "https://ror.org");
            attributeMap.put("affiliationIdentifierScheme", "ROR");
            attributeMap.put("affiliationIdentifier", affiliation);
        }

        return new RorAffiliationDetails(orgName, attributeMap);
    }
    
    private static JsonObject getExternalVocabularyValue(String id) {
        return CDI.current()
                .select(DatasetFieldServiceBean.class)
                .get()
                .getExternalVocabularyValue(id);
    }
}
