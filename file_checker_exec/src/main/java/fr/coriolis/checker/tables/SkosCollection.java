package fr.coriolis.checker.tables;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import ioinformarics.oss.jackson.module.jsonld.annotation.JsonldId;
import ioinformarics.oss.jackson.module.jsonld.annotation.JsonldProperty;
import ioinformarics.oss.jackson.module.jsonld.annotation.JsonldType;

@JsonldType("skos:Collection")
public class SkosCollection {

	@JsonldId
	private String id;
	@JsonldProperty("skos:altLabel")
	private String altLabel;
	@JsonldProperty("dc:title")
	private String title;
	@JsonldProperty("skos:member")
	private Set<SkosConceptId> membersIds;

	// private Map<String, SkosConcept> conceptMembersByIdsMap = new HashMap<>();
	private Map<String, SkosConcept> conceptMembersByAltLabelMap = new HashMap<>();
	private Map<String, SkosConcept> conceptMembersByPrefLabelMap = new HashMap<>();
	// ..single-character altLabel entries (e.g. QC flags '0'-'9','A','D','R',' '),
	// ..indexed by Character instead of String so that per-level/per-measurement
	// ..lookups in validator hot loops don't need to allocate a new String via
	// ..String.valueOf(char) on every call. Character.valueOf(char) is cached by
	// ..the JVM for the ASCII range used here, so these lookups are allocation-free.
	private Map<Character, SkosConcept> conceptMembersByAltLabelCharMap = new HashMap<>();

	// ===================
	// GETTERS and SETTERS
	// ===================
	public String getId() {
		return id;
	}

	public String getAltLabel() {
		return altLabel;
	}

	public String getTitle() {
		return title;
	}

	public Set<SkosConceptId> getMembersIds() {
		return membersIds;
	}

//	public Map<String, SkosConcept> getConceptMembersByIdsMap() {
//		return conceptMembersByIdsMap;
//	}

	public Map<String, SkosConcept> getConceptMembersByAltLabelMap() {
		return conceptMembersByAltLabelMap;
	}

	public Map<String, SkosConcept> getConceptMembersByPrefLabelMap() {
		return conceptMembersByPrefLabelMap;
	}

	/**
	 * Lookup map for single-character altLabel entries (QC flags, status codes,
	 * etc.), keyed by {@code Character} rather than {@code String}. Use this
	 * instead of {@code getConceptMembersByAltLabelMap().get(String.valueOf(ch))}
	 * in any per-measurement/per-level validation loop to avoid allocating a new
	 * String on every lookup.
	 */
	public Map<Character, SkosConcept> getConceptMembersByAltLabelCharMap() {
		return conceptMembersByAltLabelCharMap;
	}

}
