package fr.coriolis.checker.e2etests;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ValidateTechTimeseriesIT {
	private final String TEST_DIR_NAME = "TEST_TECH_0001";

	@BeforeAll
	public static void init() {
		TestsUtils.init(ValidateTechTimeseriesIT.class);

	}

	@Tag(TEST_DIR_NAME)
	@ParameterizedTest(name = "{0} from dac {1} should have status {2} at phase {3}")
	@CsvSource({ "3901682_tech_No-JULD.nc,coriolis,FILE-REJECTED,FORMAT-VERIFICATION",
			"3901682_tech_variable_name_with_bad_short_sensor_name.nc,coriolis,FILE-REJECTED,FORMAT-VERIFICATION",
			"6903283_tech_No-Timeseries.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
			"6990728_tech_unitsNotInR14ButInUnitsList.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
			"6990728_tech_BadUnits.nc,coriolis,FILE-REJECTED,FORMAT-VERIFICATION",
			"7900994_tech_with_duplicate_name.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION"})
	void fileChecker_shouldAcceptTechTimeseries_WhenConformToSpec(String fileName, String dac, String result,
			String phase) throws IOException, InterruptedException {

		TestsUtils.genericFileCheckerE2ETest(fileName, dac, result, phase, TEST_DIR_NAME);

	}

	// TO DO : WHEN UM 3.45 USE THIS TEST AS IT SHOULD REJECT FILE WITH BAD long_name
	// EDIT 2026/11/06: finally a warning level would be better.
//	@Tag(TEST_DIR_NAME)
//	@ParameterizedTest(name = "{0} from dac {1} should have status {2} at phase {3}")
//	@CsvSource({ "3901682_tech_long_name_with_bad_short_sensor_name.nc,coriolis,FILE-REJECTED,FORMAT-VERIFICATION",
//			"3901682_tech_bad_long_name.nc,coriolis,FILE-REJECTED,FORMAT-VERIFICATION",
//			"3901682_tech_inconsistent_unit_in_long_name.nc,coriolis,FILE-REJECTED,FORMAT-VERIFICATION", })
//	void fileChecker_shouldAcceptTechTimeseries_WhenLongNameWellFormated(String fileName, String dac, String result,
//			String phase) throws IOException, InterruptedException {
//
//		TestsUtils.genericFileCheckerE2ETest(fileName, dac, result, phase, TEST_DIR_NAME);
//
//	}
	// TO DO : WHEN UM 4.5 DELETE THIS TEST AS IT SHOULD REJECT FILE WITH BAD
	// long_name
	@Tag(TEST_DIR_NAME)
	@ParameterizedTest(name = "{0} from dac {1} should have status {2} at phase {3}")
	@CsvSource({ "3901682_tech_good_long_name.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
			"3901682_tech_good_long_name_with_short_sensor_name.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
			"3901682_tech_long_name_with_bad_short_sensor_name.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
			"3901682_tech_bad_long_name.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
			"3901682_tech_inconsistent_unit_in_long_name.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION"
			})
	void fileChecker_shouldAcceptTechTimeseries_WhenLongNameWellFormated(String fileName, String dac, String result,
			String phase) throws IOException, InterruptedException {
		TestsUtils.genericFileCheckerE2ETest(fileName, dac, result, phase, TEST_DIR_NAME);
	}
	
	// maybe to comment back, depending on ??
	@Tag(TEST_DIR_NAME)
	@ParameterizedTest(name = "{0} from dac {1} should have warning {2}")
	@CsvSource(delimiter = '|', value = {
			"3901682_tech_bad_long_name.nc|coriolis|PRESSURE_AirBladder invalid long_name attribute: 'PRESSURE_AirBladder_COUNT' expected but 'BAD LONG NAME' found",
			"3901682_tech_bad_long_name.nc|coriolis|VOLTAGE_Battery invalid long_name attribute: 'VOLTAGE_Battery_volts' expected but 'battery voltage when battery capacity is unknown' found",
			"3901682_tech_long_name_with_bad_short_sensor_name.nc|coriolis|NUMBER_CtdAscentIridiumPackets invalid long_name attribute: 'NUMBER_CtdAscentIridiumPackets_COUNT' expected but 'NUMBER_BADAscentIridiumPackets_COUNT' found",
			"3901682_tech_inconsistent_unit_in_long_name.nc|coriolis|VOLTAGE_Battery invalid long_name attribute: 'VOLTAGE_Battery_COUNT' expected but 'VOLTAGE_Battery_volts' found",
			"7900994_tech_with_duplicate_name.nc|coriolis|PRESSURE_AirBladder invalid long_name attribute: 'PRESSURE_AirBladder_dbar' expected but 'measured in COUNT - approx 148 COUNT' found",
			"7900994_tech_with_duplicate_name.nc|coriolis|VOLTAGE_Battery invalid long_name attribute: 'VOLTAGE_Battery_volts' expected but 'battery voltage when battery capacity is unknown' found",
			"7900994_tech_with_duplicate_name.nc|coriolis|PRESSURE_InternalVacuum invalid long_name attribute: 'PRESSURE_InternalVacuum_dbar' expected but 'units might be (mbar) or (COUNT) or (inHg)' found",
			"7900994_tech_with_duplicate_name.nc|coriolis|PRESSURE_InternalVacuum_2 invalid long_name attribute: 'PRESSURE_InternalVacuum_dbar' expected but 'units might be (mbar) or (COUNT) or (inHg)' found"
			})
	
	void fileChecker_ShouldRaiseWarning_WhenBadPiName(String fileName, String dac, String warningMessage)
			throws IOException, InterruptedException {
		TestsUtils.e2eTestWarningPresence(fileName, dac, warningMessage, TEST_DIR_NAME);
	}

}
