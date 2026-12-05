/*******************************************************************************
 * Este arquivo é parte do Biblivre5.
 * 
 * Biblivre5 é um software livre; você pode redistribuí-lo e/ou 
 * modificá-lo dentro dos termos da Licença Pública Geral GNU como 
 * publicada pela Fundação do Software Livre (FSF); na versão 3 da 
 * Licença, ou (caso queira) qualquer versão posterior.
 * 
 * Este programa é distribuído na esperança de que possa ser  útil, 
 * mas SEM NENHUMA GARANTIA; nem mesmo a garantia implícita de
 * MERCANTIBILIDADE OU ADEQUAÇÃO PARA UM FIM PARTICULAR. Veja a
 * Licença Pública Geral GNU para maiores detalhes.
 * 
 * Você deve ter recebido uma cópia da Licença Pública Geral GNU junto
 * com este programa, Se não, veja em <http://www.gnu.org/licenses/>.
 * 
 * @author Alberto Wagner <alberto@biblivre.org.br>
 * @author Danniel Willian <danniel@biblivre.org.br>
 ******************************************************************************/
package biblivre.cataloging.enums;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;

import biblivre.cataloging.AutocompleteDTO;
import biblivre.cataloging.Fields;
import biblivre.cataloging.FormTabSubfieldDTO;
import biblivre.cataloging.RecordBO;
import biblivre.core.DTOCollection;

public enum AutocompleteType {
	DISABLED,
	PREVIOUS_VALUES,
	FIXED_TABLE,
	FIXED_TABLE_WITH_PREVIOUS_VALUES,
	BIBLIO,
	AUTHORITIES,
	VOCABULARY;
	
	public static AutocompleteType fromString(String str) {
		if (StringUtils.isBlank(str)) {
			return AutocompleteType.DISABLED;
		}
		
		str = str.toLowerCase();

		for (AutocompleteType type : AutocompleteType.values()) {
			if (str.equals(type.name().toLowerCase())) {
				return type;
			}
		}

		return AutocompleteType.DISABLED;
	}
	
	@Override
	public String toString() {
		return this.name().toLowerCase();
	}

	public String getString() {
		return this.toString();
	}

	private static final List<String> SUBDIVISION_DATAFIELDS = Arrays.asList("180", "181", "182", "185");
	private static final List<String> SUBDIVISION_SUBFIELDS = Arrays.asList("x", "y", "z", "v");
	private static final List<String> UNIFORM_TITLE_HEADINGS = Arrays.asList("130", "430");

	/**
	 * No vocabulário, a sugestão para $a (termo) não mistura subdivisões (180, 181, 182, 185), e a sugestão para
	 * $x, $y, $z e $v só traz a subdivisão correspondente.
	 */
	private boolean servesSubfield(String datafield, String subfield, String targetDatafield, String targetSubfield) {
		if (this != VOCABULARY) {
			return true;
		}

		boolean isSubdivision = SUBDIVISION_DATAFIELDS.contains(datafield);

		if (!SUBDIVISION_SUBFIELDS.contains(targetSubfield)) {
			// 630 busca só títulos uniformes (130, 430); os demais campos, tudo menos subdivisões e títulos uniformes
			if (targetDatafield.equals("630")) {
				return UNIFORM_TITLE_HEADINGS.contains(datafield);
			}

			return !isSubdivision && !UNIFORM_TITLE_HEADINGS.contains(datafield);
		}

		return isSubdivision && subfield.equals(targetSubfield);
	}

	public DTOCollection<AutocompleteDTO> getAutocompletion(String schema, String query, String targetDatafield, String targetSubfield) {
		RecordType recordType = RecordType.fromString(this.toString());

		RecordBO bo = RecordBO.getInstance(schema, recordType);

		Set<AutocompleteDTO> set = new HashSet<>();

		for (FormTabSubfieldDTO formTabSubfield :
			Fields.getAutocompleteSubFields(schema, recordType)) {

			String datafield = formTabSubfield.getDatafield();

			String subfield = formTabSubfield.getSubfield();

			if (!servesSubfield(datafield, subfield, targetDatafield, targetSubfield)) {
				continue;
			}

			DTOCollection<AutocompleteDTO> additionalAutocompletions =
					bo.recordAutocomplete(datafield, subfield, query);

			set.addAll(additionalAutocompletions);
		}

		DTOCollection<AutocompleteDTO> collection = new DTOCollection<AutocompleteDTO>();

		collection.addAll(set);

		return collection;
	}
}
