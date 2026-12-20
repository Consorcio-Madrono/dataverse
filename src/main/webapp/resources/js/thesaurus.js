/* http://www.apache.org/licenses/LICENSE-2.0
 * Controlled vocabulary for keywords metadata with OntoPortal ontologies
 * version 1.0
 */

jQuery(document).ready(function ($) {

    const translations = {
        en: {
            selectTitle: "Open in new tab to view Term page",
            placeholder: "Type one or more words",
            searching: "Searching...",
            freeTextPrefix: "Free text: ",
            expandFields: "Expand all fields",
            shrinkFields: "Shrink all fields",
        },
        es: {
            selectTitle: "Abra la página de la plabra clave en una nueva pestaña",
            placeholder: "Términos del vocabulario UNESCO. Seleccione \"Texto libre\" para no usarlo",
            searching: "Buscando...",
            freeTextPrefix: "Texto libre: ",
            expandFields: "Expandir todos los campos",
            shrinkFields: "Contraer todos los campos",
        },
    };
    const language = document.getElementsByTagName("html")[0].getAttribute("lang") === "en" ? "en" : "es";

    const parentFieldName = "keyword";
    const displaySelector = "span[data-cvoc-protocol='thesaurus']";
    const inputSelector = "input[data-cvoc-protocol='thesaurus']";
    const freeTextSelector = "span[data-cvoc-metadata-name='keywordValue'][data-cvoc-index].hidden";
    const cacheIsFieldsExpanded = "fieldsExpanded";
    const emptyOption = "<option></option>";
    const onlyOneAddButton = true;

    expand();

    // Verify if the thesaurus input exists on the page
    if ($(inputSelector).length) {
        let cvocUrl = $(inputSelector).first().data("cvoc-service-url").trim();
        let cvocHeaders = $(inputSelector).first().data("cvoc-headers") || {};
        cvocHeaders["Accept"] = "application/json";

        if (cvocUrl && cvocUrl.search(/http[s]?:\/\//) == 0) {
            // No need for a separate ontology pre-fetch call; update inputs directly
            updateInputs();
        }
    }

    function getLocalizedText(key) {
        if (translations[language] && translations[language][key]) {
            return translations[language][key];
        } else {
            return key;
        }
    }

    function convertTextToLinkIfUrl(text) {
        if (text.startsWith("http")) {
            text = `<a href="${text}" target="_blank" rel="noopener">${text}</a>`;
        }
        return text;
    }

    function isFieldsExpanded() {
        return sessionStorage.getItem(cacheIsFieldsExpanded) === "true";
    }

    function getExpandFieldsButtonText() {
        return isFieldsExpanded() ? getLocalizedText("shrinkFields") : getLocalizedText("expandFields");
    }

    function expand() {
        // Find all unique keyword index groups on the page view
        let processedIndexes = new Set();

        // Process each unique display element or grouped index
        $(displaySelector).each(function () {
            let displayElement = this;
            let index = $(displayElement).data("cvoc-index");

            if (index !== undefined && !processedIndexes.has(index)) {
                processedIndexes.add(index);

                // Find all elements (both hidden and visible) sharing this cvoc-index
                let $groupElements =$(`[data-cvoc-index="${index}"]`);
                
                let termName = "";
                let termUri = "";
                let vocabName = "";
                let $targetElement = null;

                $groupElements.each(function () {
                    let $el =$(this);
                    let metadataName = $el.data("cvoc-metadata-name");
                    let textVal = $el.text().trim();

                    if (metadataName === "keywordValue") {
                        termName = textVal;
                    } else if (metadataName === "keywordVocabulary") {
                        vocabName = textVal;
                    } else if (!$el.data("cvoc-metadata-name") && $el.is(displaySelector)) {
                        // This is the main visible element containing the term URI
                        termUri = textVal;
                        $targetElement =$el;
                    }
                });

                // If we found a term name, build the custom formatted output string
                if (termName && $targetElement &&$targetElement.length) {
                    let prefixPart = vocabName ? `${vocabName}: ` : "";
                    let linkHtml = termUri ? ` (<a href="${termUri}" target="_blank" rel="noopener">${termUri}</a>)` : "";
                    
                    let combinedHtml = `<span>${prefixPart}${termName}${linkHtml}</span>`;

                    // Replace the main element with our combined HTML and remove the other hidden siblings for this index
                    $targetElement.replaceWith(combinedHtml);$groupElements.filter(".hidden").remove();
                }
            }
        });

        // Special case allow-free-text
        $(freeTextSelector).each(function () {
            if ($(`${displaySelector}[data-cvoc-index="${$(this).data("cvoc-index")}"]`).length == 0) {
                $(this).removeClass("hidden").removeAttr("hidden");
            }
        });
    }

    function updateInputs() {
        $(inputSelector).each(function () {
            let input = this;
            if (!input.hasAttribute("data-thesaurus")) {
                let num = Math.floor(Math.random() * 100000000000);
                let cvocUrl = $(input).data("cvoc-service-url");
                let vocabs = $(input).data("cvoc-vocabs");
                let cvocHeaders = $(input).data("cvoc-headers") || {};
                cvocHeaders["Accept"] = "application/json";
                
                let managedFields = $(input).data("cvoc-managedfields");
                let allowFreeText = $(input).data("cvoc-allowfreetext");
                let parentField = $(input).data("cvoc-parent");
                let parentFieldDataSelector = `[data-cvoc-parentfield="${parentField}"]`;
                let vocabNameSelector = `input[data-cvoc-managed-field="${managedFields["vocabularyName"]}"]`;
                let vocabUriSelector = `input[data-cvoc-managed-field="${managedFields["vocabularyUri"]}"]`;
 
                let termSelector = `input[data-cvoc-managed-field="${managedFields["termName"]}"]`;
                let uriSelector = `input[data-cvoc-managed-field="${managedFields["termUri"]}"]`;

                let placeholder = input.hasAttribute("data-cvoc-placeholder") ? $(input).attr("data-cvoc-placeholder") : getLocalizedText("placeholder");
                let selectId = "thesaurusAddSelect_" + num;

                $(input).attr("data-thesaurus", num);
                
                let anchorSib = input;
                if ($(parentFieldDataSelector).length > 0) {
                    anchorSib = $(input).parentsUntil(parentFieldDataSelector).last();
                }
                
                let cvocFieldsGroup = $(anchorSib).parent().children();
                cvocFieldsGroup.toggle(isFieldsExpanded());
                cvocFieldsGroup.addClass("thesaurus-child-fields");

                let timer = null;
                cvocFieldsGroup.find("input").on("input", function() {
                    let childInput = this;
                    clearTimeout(timer);
                    timer = setTimeout(function() {
                        let termName = $(childInput).closest("[data-cvoc-parentfield]").find(termSelector).val();
                        let termUri = $(childInput).closest("[data-cvoc-parentfield]").find(uriSelector).val();
                        let newOption = new Option(termName, termName, true, true);
                        $(childInput).closest(".thesaurus-child-fields").siblings("select").html(newOption).trigger("change");
                    }, 500);
                });

                $(input).parents('.form-group[role="group"]').find(".help-block").hide();
                $(anchorSib).after(`<select id=${selectId} class="form-control add-resource select2" tabindex="-1" aria-hidden="true">${emptyOption}</select>`);

                $(`#${selectId}`).select2({
                    theme: "classic",
                    tags: allowFreeText,
                    createTag: function (params) {
                        let term = $.trim(params.term);
                        if (term === "") {
                            return null;
                        }
                        return {
                            id: term,
                            text: `${getLocalizedText("freeTextPrefix")}${term}`,
                            newTag: true
                        }
                    },
                    insertTag: function (data, tag) {
                        data.push(tag);
                    },
                    templateResult: function (item) {
                        if (item.loading) {
                            return item.text;
                        }
                        let term = "";
                        if (typeof (query) !== "undefined") {
                            term = query.term;
                        }
                        return markMatch(item.text, term);
                    },
                    templateSelection: function (item) {
                        if (item.uiUrl) {
                            return $("<span></span>").append(`<a href="${item.uiUrl}" target="_blank" rel="noopener">${item.text}</a>`);
                        }
                        let pos = item.text.search(/http[s]?:\/\//);
                        if (pos >= 0) {
                            let termUri = item.text.substr(pos);
                            let term = item.text.substr(0, pos);
                            return $("<span></span>").append(`<a href="${termUri}" target="_blank" rel="noopener">${term}</a>`);
                        }
                        return item.text;
                    },
                    language: {
                        searching: function () {
                            return getLocalizedText("searching");
                        },
                        inputTooShort: function() {
                            return '';
                        },
                    },
                    placeholder: placeholder,
                    minimumInputLength: 3,
                    allowClear: true,
                    ajax: {
                        url: function () {
                            return cvocUrl; // e.g. https://eciencia.consorciomadrono.es/thesaurus
                        },
                        dataType: "json",
                        headers: cvocHeaders,
                        data: function (params) {
                            // Only pass the 'q' parameter as requested
                            return {
                                q: params.term
                            };
                        },
                        delay: 500,
                        processResults: function (data) {
                            // The endpoint returns an array of matches, e.g.:
                            // [{"predicate":"...","object_type":"Literal","subject":"...","object":"Fitoterapia"}]
                            let resultsArray = Array.isArray(data) ? data : (data.results || data.collection || []);
                            
                            return {
                                results: resultsArray.map(function (x) {
                                    let label = x.object || "Term";
                                    let subjectUri = x.subject || x.id || "";
                                    
                                    return {
					text: `${label} (${subjectUri})`,
                                        name: label,
                                        id: subjectUri,
                                        uiUrl: subjectUri,
                                        title: getLocalizedText("selectTitle")
                                    };
                                })
                            };
                        },
                        error: function (jqXHR, textStatus, errorThrown) {
                            console.error(`${textStatus}: ${errorThrown}`);
                        }
                    }
                });

                let id = $(input).val();
                let termName = cvocFieldsGroup.find(termSelector).val();
                let termUri = cvocFieldsGroup.find(uriSelector).val();
                let voc = cvocFieldsGroup.find(vocabNameSelector).val();
                let newOption;
                
                if (termName && voc) {
		    newOption = new Option(voc + ": " + termName, id, true, true);
                } else if (termName) {
                    newOption = new Option(termName, termName, true, true);
                }
                if (newOption) {
                    $(`#${selectId}`).append(newOption).trigger("change");
                }

                $(`#${selectId}`).on("select2:select", function (e) {
                    let data = e.params.data;
                    if ($(parentFieldDataSelector).length > 0) {
                        let parent = $(`input[data-thesaurus="${num}"]`).closest(parentFieldDataSelector);
                        if (data.newTag) {
                            $(parent).children().each(function () {$(this).find("input").val("");
                            });
                            $(parent).find(termSelector).val(data.id);
                        } else {
                            $(`input[data-thesaurus="${num}"]`).val(data.id);
                            for (let key in managedFields) {
                                if (key == "termName") {
                                    $(parent).find(termSelector).val(data.name);
                                } else if (key == "termUri") {
                                    $(parent).find(uriSelector).val(data.id);
                                } else if (key == "vocabularyUri") {
                                    $(parent).find(vocabUriSelector).val("https://vocabularies.unesco.org/unesco/");
                                } else if (key == "vocabularyName") {
                                    $(parent).find(vocabNameSelector).val("UNESCO");
                                }
                            }
                        }
                    }
                });

                $(`#${selectId}`).on("select2:clear", function () {
                    $(`#${selectId}`).html(emptyOption);
                    $(`#${selectId}`).val(null).trigger("change");
                    if ($(parentFieldDataSelector).length > 0) {
                        let parent = $(`input[data-thesaurus="${num}"]`).closest(parentFieldDataSelector);
                        $(parent).children().each(function () {$(this).find("input").val("");
                        });
                    }
                });

                $(`#${selectId}`).on("select2:open", () => {
                    document.querySelector(".select2-container--open .select2-search__field").focus();
                });
            }
        });

        if ($("#expandFieldsButton").length == 0) {
            let buttonToExpandAllFields = `<button id="expandFieldsButton" class="ui-button ui-widget ui-state-default ui-corner-all ui-button-text-only btn btn-default" style="margin-bottom: 12px; display: block;" type="button" role="button" aria-disabled="false"><span class="ui-button-text ui-c">${getExpandFieldsButtonText()}</span></button>`;

            $(inputSelector).parents(".dataset-field-values").prepend(buttonToExpandAllFields);

            $("#expandFieldsButton").on("click", function() {
                let isFieldsExpandedNewState = !isFieldsExpanded();
                sessionStorage.setItem(cacheIsFieldsExpanded, JSON.stringify(isFieldsExpandedNewState));
                $(".thesaurus-child-fields").toggle(isFieldsExpandedNewState);
                $(`[data-cvoc-parentfield=${parentFieldName}] .selection`).toggle(!isFieldsExpandedNewState);
                this.firstChild.textContent = getExpandFieldsButtonText();
            });
        }
        $(`[data-cvoc-parentfield=${parentFieldName}] .selection`).toggle(!isFieldsExpanded());
// Target all Select2 rendered containers on the page
document.querySelectorAll('.select2-selection__rendered').forEach(container => {
  container.style.setProperty('max-width', '85%', 'important');
});
    }

    function markMatch(text, term) {
        var match = text.toUpperCase().indexOf(term.toUpperCase());
        var $result =$("<span></span>");
        if (match < 0) {
            return $result.text(text);
        }

        $result.text(text.substring(0, match));
        var $match =$('<span class="select2-rendered__match"></span>');
        $match.text(text.substring(match, match + term.length));$result.append($match);$result.append(text.substring(match + term.length));

        return $result;
    }

    if (onlyOneAddButton) {
        $("#metadata_keyword").closest(".form-group").find(".field-add-delete:gt(0)").each(function() {
            if ($(this).children().length > 1) {$(this).children().first().remove();
            }
        });
    }

    $("div.tooltip").remove();
});
