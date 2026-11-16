package fr.coriolis.checker.e2etests;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Check PARAM_ONBOARD_CORRECTION")
class ValidateProfOnBoardCorrectionIT {

	private final String TEST_DIR_NAME = "TEST_PROFILE_0007";

	@BeforeAll
	public static void init() {
		TestsUtils.init(ValidateProfOnBoardCorrectionIT.class);
	}

	@Tag(TEST_DIR_NAME)
	@ParameterizedTest(name = "{0} from dac {1} should have status {2} at phase {3}")
	@CsvSource({ "D6903127_001_reject.nc,coriolis,FILE-REJECTED,DATA-VALIDATION",
			"D6903127_001_pass.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION" })
	void fileChecker_shouldRejectFile_WhenDataModeIsRAndAjustedNotFillValue(String fileName, String dac, String result,
			String phase) throws IOException, InterruptedException {
		TestsUtils.genericFileCheckerE2ETest(fileName, dac, result, phase, TEST_DIR_NAME);
	}

}
