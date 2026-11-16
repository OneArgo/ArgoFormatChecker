package fr.coriolis.checker.validators;

import fr.coriolis.checker.tables.ArgoNVSReferenceTable;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import fr.coriolis.checker.core.ArgoDataFile;
import fr.coriolis.checker.specs.ArgoConfigTechParam;
import fr.coriolis.checker.specs.ArgoReferenceTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implements all of the features required to validate ArgoTechnicalFiles
 *
 * @version $HeadURL:
 *          https://inversion.nrlmry.navy.mil/svn/godae/trunk/argo/bin/java/usgdac/ArgoTechnicalFile.java
 *          $
 * @version $Id: ArgoTechnicalFile.java 1263 2021-06-14 17:59:56Z ignaszewski $
 */

public class ArgoTechnicalFileValidator extends BaseArgoFileValidator {

	// .........................................
	// VARIABLES
	// .........................................

	// ..class variables
	// ..standard i/o shortcuts
	private static final Logger log = LoggerFactory.getLogger("ArgoTechnicalFileValidator");

	// .......................................
	// CONSTRUCTORS
	// .......................................

	public ArgoTechnicalFileValidator(ArgoDataFile arFile, ArgoNVSReferenceTable argoNVSReferenceTable) {
		super(arFile, argoNVSReferenceTable);
	}


	// ..........................................
	// METHODS
	// ..........................................


  /**
	 * Validates the data in the technical file. This is a driver routine that
	 * performs all types of validations (see other validate* routines).
	 * 
	 * <p>
	 * Upon completion <i>obj</i>.nFormatErrors(), <i>obj</i>.nFormatWarnings,
	 * <i>obj</i>.formatErrors(), and <i>obj</i>.formatWarnings will return results.
	 *
	 * @param dacName name of the DAC for this file
	 * @cknulls true = check for 'null' characters in the String values
	 * @return success indicator. true - validation was performed. false -
	 *         validation could not be performed (getMessage() will return the
	 *         reason).
	 * @throws IOException If an I/O error occurs
	 */
  @Override
	public boolean validateData(String dacName, boolean ckNulls) throws IOException {
		boolean basicsChecks = basicDataValidation(ckNulls);
		if (!basicsChecks) {
			return false;
		}

		// Validate tech meta data
		validateMetaData(arFile.getValidatedDac());

		validateDates();

		if (arFile.fileVersion().startsWith("2.4") || arFile.fileVersion().startsWith("3")) {
			validateTechParams();
		}

		return true;
	}// ..end validate

	/**
	 * Validates the dates in the profile file.
	 * 
	 * Date Checks
	 * <ul>
	 * <li>DATE_CREATION: After start of Argo era. Before now.
	 * <li>DATE_UPDATE: After DATE_CREATION. Before now.
	 * </ul>
	 * <p>
	 * Upon completion <i>obj</i>.nFormatErrors(), <i>obj</i>.nFormatWarnings,
	 * <i>obj</i>.formatErrors(), and <i>obj</i>.formatWarnings will return results.
	 *
	 *
	 */
	private void validateDates() {
		log.debug(".....validateDates.....");
		Date fileTime = new Date(arFile.getFile().lastModified());
		// ...........creation and update dates checks:.............
		validateCreationUpdateDates(fileTime);
	}// ..end validateDates

	/**
	 * Validates the meta-data in the technical file.
	 * 
	 * Meta-data checks PLATFORM_NUMBER: Valid (5 or 7 numeric digits) DATA_CENTRE:
	 * Valid value - Ref table 4
	 * 
	 * <p>
	 * Upon completion <i>obj</i>.nFormatErrors(), <i>obj</i>.nFormatWarnings,
	 * <i>obj</i>.formatErrors(), and <i>obj</i>.formatWarnings will return results.
	 *
	 * @param dac the ArgoReferenceTable.DACS dac indicator. If <i>null</i> the
	 *            DATA_CENTRE will not be checked
	 *
	 */
	private void validateMetaData(ArgoReferenceTable.DACS dac) {
		log.debug(".....validateMetaData.....");

		// PLATFORM_NUMBER
		String str = arFile.readString("PLATFORM_NUMBER").trim();
		if (!validatePlatfomNumber(str)) {
			validationResult.addError("PLATFORM_NUMBER" + ": '" + str + "': Invalid");
		}

		// DATA_CENTRE
		validateDataCentre(dac);
	}// ..end validateMetaData

	/**
	 * Validates the technical parameter names and values in the technical file.
	 * 
	 * <p>
	 * Upon completion <i>obj</i>.nFormatErrors(), <i>obj</i>.nFormatWarnings,
	 * <i>obj</i>.formatErrors(), and <i>obj</i>.formatWarnings will return results.
	 *
	 *
	 *
	 */
	private void validateTechParams() {
		log.debug(".....validateTechParams.....");

		int nParam = arFile.getDimensionLength("N_TECH_PARAM");
		log.debug("n_technical_parameter: {}", nParam);

		// ..read technical parameters names

		String nName = "TECHNICAL_PARAMETER_NAME";
		
		String[] full_name = arFile.readStringArr(nName);

		// ...........loop over names/values.............

		HashSet<String> nameAlreadyChecked = new HashSet<String>(100);
		HashMap<String, Boolean> unitAlreadyChecked = new HashMap<String, Boolean>(100);

		for (int n = 0; n < nParam; n++) {
			String full = full_name[n].trim();
			int index = full.lastIndexOf('_');
			// =======
			// CK_0194
			// =======
			if (index <= 0) {
				// ..poorly formed name - only report if not already reported

				if (!nameAlreadyChecked.contains(full)) {
					validationResult.addError(nName + "[" + (n + 1) + "]: " + "Incorrectly formed name '" + full + "'");
					nameAlreadyChecked.add(full);
				}

				nameAlreadyChecked.add(full);
				log.debug("badly formed name: {}[{}] = '{}'", nName, n, full);

				continue; // ..can't do anything with this
			}

			// ..well formed named, break it apart

			String param = full.substring(0, index);
			String unit = full.substring(index + 1);

			log.debug("check {}[{}]: full '{}'; param '{}'; unit '{}'", nName, n, full, param, unit);

			// .....check name (minus unit).....

			if (!nameAlreadyChecked.contains(param)) {
				// ..this parameter name has not been checked

				ArgoConfigTechParam.ArgoConfigTechParamMatch match = arFile.getFileSpec().getConfigTech()
						.findTechParam(param);
				// =======
				// CK_0195
				// =======
				if (match == null) {
					// ..NOT an active name, NOT a deprecated name --> error
					String err = String.format("%s[%d]: Invalid name '%s'", nName, (n + 1), param);
					// validationResult.addError(err);

					// ################# TEMPORARY WARNING ################
					validationResult.addWarning(err + "   *** WILL BECOME AN ERROR ***");
					log.warn("TEMP WARNING: {}: {}: {}", arFile.getDacName(), arFile.getFileName(), err);

					log.debug("invalid param (not active or deprecated): '{}'", param);

				} else {
					// =======
					// CK_0196
					// =======
					if (match.isDeprecated()) {
						// ..IS a deprecated name --> warning
						validationResult.addWarning(nName + "[" + (n + 1) + "]: " + "Deprecated name '" + param);
						log.debug("parameter is deprecated: '{}'", param);
					}
					// =======
					// CK_0197
					// =======
					if (match.getnFailedMatchedTemplates() > 0) {
						// ..these Templates failed to match the values specified in the table
						// ..they are errors

						for (Map.Entry<String, String> entry : match.getFailedMatchedTemplates().entrySet()) {
							String tmplt = entry.getKey();
							String val = entry.getValue();

							String err = String.format("%s[%d]: Invalid template/value '%s'/'%s' in '%s'", nName,
									(n + 1), tmplt, val, param);
							// validationResult.addError(err);

							// ################# TEMPORARY WARNING ################
							validationResult.addWarning(err + "   *** WILL BECOME AN ERROR ***");
							log.warn("TEMP WARNING: {}: {}: {}", arFile.getDacName(), arFile.getFileName(), err);

							log.debug("...invalid template/value '{}'/'{}'", tmplt, val);
						}
					}
				}

				nameAlreadyChecked.add(param);
			}

			// ......check the unit......

			boolean validUnit = false;

			if (!unitAlreadyChecked.containsKey(unit)) {
				// ..this unit name has NOT been checked
				// =======
				// CK_0198
				// =======
				if (!arFile.getFileSpec().getConfigTech().isConfigTechUnit(unit)) {
					// ..NOT an active unit
					// =======
					// CK_0199
					// =======
					if (arFile.getFileSpec().getConfigTech().isDeprecatedConfigTechUnit(unit)) {
						// ..IS a deprecated unit --> warning

						validUnit = true;
						validationResult.addWarning(
								nName + "[" + (n + 1) + "]: " + "Deprecated unit '" + unit + "' in '" + full + "'");
						log.warn("'{}': unit is deprecated", unit);

					} else {
						// ..NOT an active unit, NOT a deprecated unit --> error
						validUnit = false;
						validationResult.addError(
								nName + "[" + (n + 1) + "]: " + "Invalid unit '" + unit + "' in '" + full + "'");
						log.debug("unit is invalid (new or old)", unit);
					}

				} else {
					// ..IS an active unit

					validUnit = true;
				} // ..end check the unit

				unitAlreadyChecked.put(unit, validUnit);

			} else {
				// ..unit already checked --- was it valid?
				validUnit = unitAlreadyChecked.get(unit);

			} // ..end check unit

		} // ..end for nParam

	} // ..end validateTechParams

  @Override
  public boolean validateData(boolean singleCycle, String dacName, boolean ckNulls) throws IOException {
    return validateData(dacName, ckNulls);
  }

  @Override
  public boolean validateData(boolean ckNulls) throws IOException {
    return validateData(null, ckNulls);
  }

} // ..end class
