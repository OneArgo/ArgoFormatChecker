package fr.coriolis.checker.e2etests;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Check PARAM_ONBOARD_CORRECTION")
class ValidateProfTrajPositionIT {

	private final String TEST_DIR_NAME = "TEST_POSITION_0001";

	@BeforeAll
	public static void init() {
		TestsUtils.init(ValidateProfTrajPositionIT.class);
	}

	@Tag(TEST_DIR_NAME)
	@ParameterizedTest(name = "{0} from dac {1} should have status {2} at phase {3}")
	@CsvSource({ "3901185_Rtraj_warning_pos_outOfDomain.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
			"D3901185_248_warning_pos_outOfDomain.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION" })
	void fileChecker_shouldAcceptFile_WhenPositionNotInDomain(String fileName, String dac, String result,
			String phase) throws IOException, InterruptedException {
		TestsUtils.genericFileCheckerE2ETest(fileName, dac, result, phase, TEST_DIR_NAME);
	}
	
	@Tag(TEST_DIR_NAME)
	@ParameterizedTest(name = "{0} from dac {1} should have warning {2}")
	@CsvSource(delimiter = '|', value = {
			"3901185_Rtraj_warning_pos_outOfDomain.nc|coriolis|Latitude in not within [-90, 90] but with QC in 1,2,5,8 for i_measurement = 10",
			"3901185_Rtraj_warning_pos_outOfDomain.nc|coriolis|Longitude in not within [-180, 180] but with QC in 1,2,5,8 for i_measurement = 10",
			"3901185_Rtraj_warning_pos_outOfDomain.nc|coriolis|Latitude in not within [-90, 90] but with QC in 1,2,5,8 for i_measurement = 63",
			"3901185_Rtraj_warning_pos_outOfDomain.nc|coriolis|Longitude in not within [-180, 180] but with QC in 1,2,5,8 for i_measurement = 63",
			"3901185_Rtraj_warning_pos_outOfDomain.nc|coriolis|Latitude in not within [-90, 90] but with QC in 1,2,5,8 for 2 measurement(s)",
			"3901185_Rtraj_warning_pos_outOfDomain.nc|coriolis|Longitude in not within [-180, 180] but with QC in 1,2,5,8 for 2 measurement(s)",
			"D3901185_248_warning_pos_outOfDomain.nc|coriolis|LATITUDE[1]: not within [-90, 90] but with QC in 1,2,5,8",
			"D3901185_248_warning_pos_outOfDomain.nc|coriolis|LONGITUDE[1]: not within [-180, 180] but with QC in 1,2,5,8"
			})
	
	void fileChecker_ShouldRaiseWarning_WhenPositionNotInDomain(String fileName, String dac, String warningMessage)
			throws IOException, InterruptedException {
		TestsUtils.e2eTestWarningPresence(fileName, dac, warningMessage, TEST_DIR_NAME);
	}

}
