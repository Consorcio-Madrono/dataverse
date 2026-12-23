/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.harvard.iq.dataverse.pidproviders.doi.datacite;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.commons.text.StringEscapeUtils;

import edu.harvard.iq.dataverse.DataFile;
import edu.harvard.iq.dataverse.Dataset;
import edu.harvard.iq.dataverse.DatasetField;
import edu.harvard.iq.dataverse.DvObject;
import edu.harvard.iq.dataverse.branding.BrandingUtil;
import edu.harvard.iq.dataverse.pidproviders.AbstractPidProvider;
import edu.harvard.iq.dataverse.pidproviders.doi.DoiMetadata;
import edu.harvard.iq.dataverse.pidproviders.doi.XmlMetadataTemplate;

import org.xmlunit.builder.DiffBuilder;
import org.xmlunit.builder.Input;
import org.xmlunit.builder.Input.Builder;
import org.xmlunit.diff.Diff;
import org.xmlunit.diff.Difference;

/**
 *
 * @author luopc
 */
public class DOIDataCiteRegisterService {

    // MADROÑO BEGIN. Send language to DataCite
    private static final String languageCodes= "aa,Afar#ab,Abkhazian#ae,Avestan#af,Afrikaans#ak,Akan#am,Amharic#an,Aragonese#ar,Arabic#as,Assamese#av,Avaric#ay,Aymara#az,Azerbaijani#ba,Bashkir#be,Belarusian#bg,Bulgarian#bh,Bihari languages#bi,Bislama#bm,Bambara#bn,Bengali#bo,Tibetan#br,Breton#bs,Bosnian#ca,Catalan; Valencian#ce,Chechen#ch,Chamorro#co,Corsican#cr,Cree#cs,Czech#cu,Church Slavic; Old Slavonic; Church Slavonic; Old Bulgarian; Old Church Slavonic#cv,Chuvash#cy,Welsh#da,Danish#de,German#dv,Divehi; Dhivehi; Maldivian#dz,Dzongkha#ee,Ewe#el,\"Greek, Modern (1453-)\"#en,English#eo,Esperanto#es,Spanish; Castilian#es,Spanish#et,Estonian#eu,Basque#fa,Persian#ff,Fulah#fi,Finnish#fj,Fijian#fo,Faroese#fr,French#fy,Western Frisian#ga,Irish#gd,Gaelic; Scottish Gaelic#gl,Galician#gn,Guarani#gu,Gujarati#gv,Manx#ha,Hausa#he,Hebrew#hi,Hindi#ho,Hiri Motu#hr,Croatian#ht,Haitian; Haitian Creole#hu,Hungarian#hy,Armenian#hz,Herero#ia,Interlingua (International Auxiliary Language Association)#id,Indonesian#ie,Interlingue; Occidental#ig,Igbo#ii,Sichuan Yi; Nuosu#ik,Inupiaq#io,Ido#is,Icelandic#it,Italian#iu,Inuktitut#ja,Japanese#jv,Javanese#ka,Georgian#kg,Kongo#ki,Kikuyu; Gikuyu#kj,Kuanyama; Kwanyama#kk,Kazakh#kl,Kalaallisut; Greenlandic#km,Central Khmer#kn,Kannada#ko,Korean#kr,Kanuri#ks,Kashmiri#ku,Kurdish#kv,Komi#kw,Cornish#ky,Kirghiz; Kyrgyz#la,Latin#lb,Luxembourgish; Letzeburgesch#lg,Ganda#li,Limburgan; Limburger; Limburgish#ln,Lingala#lo,Lao#lt,Lithuanian#lu,Luba-Katanga#lv,Latvian#mg,Malagasy#mh,Marshallese#mi,Maori#mk,Macedonian#ml,Malayalam#mn,Mongolian#mr,Marathi#ms,Malay#mt,Maltese#my,Burmese#na,Nauru#nb,\"Bokmål, Norwegian; Norwegian Bokmål\"#nd,\"Ndebele, North; North Ndebele\"#ne,Nepali#ng,Ndonga#nl,Dutch; Flemish#nn,\"Norwegian Nynorsk; Nynorsk, Norwegian\"#no,Norwegian#nr,\"Ndebele, South; South Ndebele\"#nv,Navajo; Navaho#ny,Chichewa; Chewa; Nyanja#oc,Occitan (post 1500)#oj,Ojibwa#om,Oromo#or,Oriya#os,Ossetian; Ossetic#pa,Panjabi; Punjabi#pi,Pali#pl,Polish#ps,Pushto; Pashto#pt,Portuguese#qu,Quechua#rm,Romansh#rn,Rundi#ro,Romanian; Moldavian; Moldovan#ru,Russian#rw,Kinyarwanda#sa,Sanskrit#sc,Sardinian#sd,Sindhi#se,Northern Sami#sg,Sango#si,Sinhala; Sinhalese#sk,Slovak#sl,Slovenian#sm,Samoan#sn,Shona#so,Somali#sq,Albanian#sr,Serbian#ss,Swati#st,\"Sotho, Southern\"#su,Sundanese#sv,Swedish#sw,Swahili#ta,Tamil#te,Telugu#tg,Tajik#th,Thai#ti,Tigrinya#tk,Turkmen#tl,Tagalog#tn,Tswana#to,Tonga (Tonga Islands)#tr,Turkish#ts,Tsonga#tt,Tatar#tw,Twi#ty,Tahitian#ug,Uighur; Uyghur#uk,Ukrainian#ur,Urdu#uz,Uzbek#ve,Venda#vi,Vietnamese#vo,Volapük#wa,Walloon#wo,Wolof#xh,Xhosa#yi,Yiddish#yo,Yoruba#za,Zhuang; Chuang#zh,Chinese#zu,Zulu";
    public static HashMap <String,String> languageCodesMap;
    public static String getLanguageCode (String langName) {
        if (languageCodesMap== null) {
            languageCodesMap= new HashMap<>();
            String languagesArray[]= languageCodes.split("#");
            for (String languageSet: languagesArray) {
                String languagePartsArray[]= languageSet.split(",");
                languageCodesMap.put(languagePartsArray[1], languagePartsArray[0]);
            }
        }
        return languageCodesMap.get (langName);
    }

    /**
     * MADROÑO. Convert a citation language to the ISO 639-1 code DataCite
     * expects as the primary language. Accepts the controlled vocabulary
     * identifier (ISO 639-3, e.g. "spa"), an ISO 639-1 code already (e.g.
     * "es"), or the English language name as stored in the citation block
     * (e.g. "Spanish, Castilian"). Returns null when there is no ISO 639-1
     * code for the language (e.g. Asturian, "Not applicable"), so callers
     * skip the language element instead of writing an empty or "null" value.
     */
    public static String getIso6391LanguageCode(String language) {
        if (language == null) {
            return null;
        }
        String value = language.trim();
        if (value.isEmpty() || "null".equalsIgnoreCase(value)) {
            return null;
        }
        String lower = value.toLowerCase(Locale.ROOT);
        if (lower.matches("[a-z]{2}")) {
            return lower;
        }
        if (lower.matches("[a-z]{3}")) {
            for (String iso1 : Locale.getISOLanguages()) {
                if (lower.equals(new Locale(iso1).getISO3Language())) {
                    return iso1;
                }
            }
            return null;
        }
        String code = getLanguageCode(value);
        if (code == null) {
            // Citation values use commas ("Spanish, Castilian") where the
            // code table above uses semicolons ("Spanish; Castilian").
            code = getLanguageCode(value.replace(", ", "; "));
        }
        if (code == null) {
            // Fall back to each part of a compound name, e.g.
            // "Castilian, Spanish" -> "Spanish".
            for (String part : value.split("[,;]")) {
                code = getLanguageCode(part.trim());
                if (code != null) {
                    break;
                }
            }
        }
        return code != null && code.matches("[a-z]{2}") ? code : null;
    }
    // MADROÑO END. Send language to DataCite

    private static final Logger logger = Logger.getLogger(DOIDataCiteRegisterService.class.getCanonicalName());
    
        
    //A singleton since it, and the httpClient in it can be reused.
    private DataCiteRESTfullClient client=null;

    public DOIDataCiteRegisterService(String url, String restApiUrl, String username, String password) {
            client = new DataCiteRESTfullClient(url, restApiUrl, username, password);
    }

    /**
     * This "reserveIdentifier" method is heavily based on the
     * "registerIdentifier" method below but doesn't, this one doesn't doesn't
     * register a URL, which causes the "state" of DOI to transition from
     * "draft" to "findable". Here are some DataCite docs on the matter:
     *
     * "DOIs can exist in three states: draft, registered, and findable. DOIs
     * are in the draft state when metadata have been registered, and will
     * transition to the findable state when registering a URL." --
     * https://support.datacite.org/docs/mds-api-guide#doi-states
     */
    public String reserveIdentifier(String identifier, Map<String, String> metadata, DvObject dvObject) throws IOException {
        String retString = "";
        String xmlMetadata = getMetadataFromDvObject(identifier, metadata, dvObject);

        retString = client.postMetadata(xmlMetadata);
        
        return retString;
    }

    public String registerIdentifier(String identifier, Map<String, String> metadata, DvObject dvObject) throws IOException {
        String retString = "";
        String xmlMetadata = getMetadataFromDvObject(identifier, metadata, dvObject);
        String target = metadata.get("_target");
        
        retString = client.postMetadata(xmlMetadata);
        client.postUrl(identifier.substring(identifier.indexOf(":") + 1), target);

        return retString;
    }
    
    
    public String reRegisterIdentifier(String identifier, Map<String, String> metadata, DvObject dvObject) throws IOException {
        String retString = "";
        // "bare identifier" is the canonical pid with the "doi:" prefix stripped
        String bareIdentifier = identifier.substring(identifier.indexOf(":") + 1);
        String xmlMetadata = getMetadataFromDvObject(identifier, metadata, dvObject);
        String target = metadata.get("_target");
        String currentMetadata = null;
        boolean hasDifferences = false;
        try {
            currentMetadata = client.getMetadata(bareIdentifier);
            Diff myDiff = DiffBuilder.compare(xmlMetadata).withTest(currentMetadata).ignoreWhitespace().checkForSimilar()
                    .build();
            hasDifferences = myDiff.hasDifferences();
            if (hasDifferences) {
                for (Difference d : myDiff.getDifferences()) {
                    logger.fine(d.toString());
                }
            }
        } catch (RuntimeException e) {
            logger.log(Level.INFO, "DOI " + bareIdentifier + " not registered with DataCite, registering now.");
            hasDifferences = true;
        }

        if (hasDifferences) {
            retString = "metadata:\\r" + client.postMetadata(xmlMetadata) + "\\r";
        }
        String currentUrl = null;
        try {
            //May get a 204 if the DOI is still draft
            currentUrl = client.getUrl(bareIdentifier);
        } catch (RuntimeException ex) {
            logger.fine("Error getting Url for " + bareIdentifier + ": " + ex.getMessage());
        }
        if (!target.equals(currentUrl)) {
            logger.info("Updating target URL to " +  target);
            client.postUrl(bareIdentifier, target);
            retString = retString + "url:\\r" + target;

        }

        return retString;
    }


    public String deactivateIdentifier(String identifier, Map<String, String> metadata, DvObject dvObject) throws IOException {
        String retString = "";

            String metadataString = getMetadataForDeactivateIdentifier(identifier, metadata, dvObject);
            retString = client.postMetadata(metadataString);
            retString = client.inactiveDataset(identifier.substring(identifier.indexOf(":") + 1));

        return retString;
    }
    
        public static String getMetadataFromDvObject(String identifier, Map<String, String> metadata, DvObject dvObject) {

        Dataset dataset = null;

        if (dvObject instanceof Dataset) {
            dataset = (Dataset) dvObject;
        } else {
            dataset = (Dataset) dvObject.getOwner();
        }

        DoiMetadata doiMetadata = new DoiMetadata();
        doiMetadata.setIdentifier(identifier.substring(identifier.indexOf(':') + 1));
        doiMetadata.setCreators(Arrays.asList(metadata.get("datacite.creator").split("; ")));
        doiMetadata.setAuthors(dataset.getLatestVersion().getDatasetAuthors());
        // MADROÑO BEGIN. Send language to DataCite
        doiMetadata.setLanguages(dataset.getLatestVersion().getOrigLanguages());
        // MADROÑO END. Send language to DataCite
        
        if (dvObject.isInstanceofDataset()) {
            //While getDescriptionPlainText strips < and > from HTML, it leaves '&' (at least so we need to xml escape as well
            String description = StringEscapeUtils.escapeXml10(dataset.getLatestVersion().getDescriptionPlainText());
            if (description.isEmpty() || description.equals(DatasetField.NA_VALUE)) {
                description = AbstractPidProvider.UNAVAILABLE;
            }
            doiMetadata.setDescription(description);
        }
        if (dvObject.isInstanceofDataFile()) {
            DataFile df = (DataFile) dvObject;
            //Note: File metadata is not escaped like dataset metadata is, so adding an xml escape here.
            //This could/should be removed if the datafile methods add escaping
            String fileDescription = StringEscapeUtils.escapeXml10(df.getDescription());
            doiMetadata.setDescription(fileDescription == null ? AbstractPidProvider.UNAVAILABLE : fileDescription);
        }

        doiMetadata.setContacts(dataset.getLatestVersion().getDatasetContacts());
        doiMetadata.setProducers(dataset.getLatestVersion().getDatasetProducers());
        String title = dvObject.getCurrentName();
        if(dvObject.isInstanceofDataFile()) {
            //Note file title is not currently escaped the way the dataset title is, so adding it here.
            title = StringEscapeUtils.escapeXml10(title);
        }
        
        if (title.isEmpty() || title.equals(DatasetField.NA_VALUE)) {
            title = AbstractPidProvider.UNAVAILABLE;
        }
        
        doiMetadata.setTitle(title);
        String producerString = BrandingUtil.getInstallationBrandName();
        if (producerString.isEmpty() || producerString.equals(DatasetField.NA_VALUE)) {
            producerString = AbstractPidProvider.UNAVAILABLE;
        }
        doiMetadata.setPublisher(producerString);
        doiMetadata.setPublisherYear(metadata.get("datacite.publicationyear"));

        String xmlMetadata = new XmlMetadataTemplate(doiMetadata).generateXML(dvObject);
        logger.log(Level.FINE, "XML to send to DataCite: {0}", xmlMetadata);
        return xmlMetadata;
    }

    public static String getMetadataForDeactivateIdentifier(String identifier, Map<String, String> metadata, DvObject dvObject) {

        DoiMetadata doiMetadata = new DoiMetadata();
        
        doiMetadata.setIdentifier(identifier.substring(identifier.indexOf(':') + 1));
        doiMetadata.setCreators(Arrays.asList(metadata.get("datacite.creator").split("; ")));

        doiMetadata.setDescription(AbstractPidProvider.UNAVAILABLE);

        String title =metadata.get("datacite.title");
        
        System.out.print("Map metadata title: "+ metadata.get("datacite.title"));
        
        doiMetadata.setAuthors(null);
        
        doiMetadata.setTitle(title);
        String producerString = AbstractPidProvider.UNAVAILABLE;

        doiMetadata.setPublisher(producerString);
        doiMetadata.setPublisherYear(metadata.get("datacite.publicationyear"));

        String xmlMetadata = new XmlMetadataTemplate(doiMetadata).generateXML(dvObject);
        logger.log(Level.FINE, "XML to send to DataCite: {0}", xmlMetadata);
        return xmlMetadata;
    }

    public String modifyIdentifier(String identifier, Map<String, String> metadata, DvObject dvObject)
            throws IOException {

        String xmlMetadata = getMetadataFromDvObject(identifier, metadata, dvObject);

        logger.fine("XML to send to DataCite: " + xmlMetadata);

        String status = metadata.get("_status").trim();
        String target = metadata.get("_target");
        String retString = "";
        switch (status) {
        case DataCiteDOIProvider.DRAFT:
            // draft DOIs aren't currently being updated after every edit - ToDo - should
            // this be changed or made optional?
            retString = "success to reserved " + identifier;
            break;
        case DataCiteDOIProvider.FINDABLE:
            try {
                retString = client.postMetadata(xmlMetadata);
                client.postUrl(identifier.substring(identifier.indexOf(":") + 1), target);
            } catch (UnsupportedEncodingException ex) {
                logger.log(Level.SEVERE, null, ex);
            } catch (RuntimeException rte) {
                logger.log(Level.SEVERE, "Error creating DOI at DataCite: {0}", rte.getMessage());
                logger.log(Level.SEVERE, "Exception", rte);
            }
            break;
        case DataCiteDOIProvider.REGISTERED:
            retString = client.inactiveDataset(identifier.substring(identifier.indexOf(":") + 1));
            break;
        }
        return retString;
    }

    public boolean testDOIExists(String identifier) {
        boolean doiExists;
        try {
            doiExists = client.testDOIExists(identifier.substring(identifier.indexOf(":") + 1));
        } catch (Exception e) {
            logger.log(Level.INFO, identifier, e);
            return false;
        }
        return doiExists;
    }

    Map<String, String> getMetadata(String identifier) throws IOException {
        Map<String, String> metadata = new HashMap<>();
        try {
            String xmlMetadata = client.getMetadata(identifier.substring(identifier.indexOf(":") + 1));
            DoiMetadata doiMetadata = new DoiMetadata();
            doiMetadata.parseDataCiteXML(xmlMetadata);
            metadata.put("datacite.creator", String.join("; ", doiMetadata.getCreators()));
            if (doiMetadata.getLanguage()!= null && !doiMetadata.getLanguage().isEmpty())  // MADROÑO Send Language to DataCite
                metadata.put ("datacite.language", doiMetadata.getLanguage().get(0));
            metadata.put("datacite.title", doiMetadata.getTitle());
            metadata.put("datacite.publisher", doiMetadata.getPublisher());
            metadata.put("datacite.publicationyear", doiMetadata.getPublisherYear());
        } catch (RuntimeException e) {
            logger.log(Level.INFO, identifier, e);
        }
        return metadata;
    }
}
