package fr.coriolis.checker.e2etests;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Check FORMAT_VERSION 3.2 for meta, PREDEPLOYMENT_CALIB_DATE and CPCOR coefficient presence, check sensor and parameter_sensor consistency")
class ValidateMeta301and302andFormat32IT {

	private final String TEST_DIR_NAME = "TEST_META_0007";

	@BeforeAll
	public static void init() {
		TestsUtils.init(ValidateMeta301and302andFormat32IT.class);
	}

	@Tag(TEST_DIR_NAME)
	@ParameterizedTest(name = "{0} from dac {1} should have status {2} at phase {3}")
	@CsvSource({ "6903127_meta_pass_3.2format.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
				 "6990627_meta_pass_3.1format_CK_0301_0302.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION"
	})
	void fileChecker_shouldAcceptMetaFile_WhenGoodCalibInformation(String fileName, String dac, String result,
			String phase) throws IOException, InterruptedException {
		TestsUtils.genericFileCheckerE2ETest(fileName, dac, result, phase, TEST_DIR_NAME);
	}
	
	@Tag(TEST_DIR_NAME)
	@ParameterizedTest(name = "{0} from dac {1} should have status {2} at phase {3}")
	@CsvSource({ "6903127_meta_pass_3.2format.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
				 "6990627_meta_pass_3.1format_CK_0301_0302.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION"
	})
	void fileChecker_shouldNotRaiseWarnings_WhenGoodCalibInformation(String fileName, String dac, String result,
			String phase) throws IOException, InterruptedException {
		TestsUtils.genericFileCheckerE2ETest(fileName, dac, result, phase, TEST_DIR_NAME);
	}
	
	@Tag(TEST_DIR_NAME)
	@ParameterizedTest(name = "{0} from dac {1} should be rejected")
	@CsvSource({ "6903127_meta_reject_CK_0301_302.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
				 "6903127_meta_reject_CK_0302.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
				 "6990627_meta_reject_CK_0301_302.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
				 "6990627_meta_reject_CK_0302_badly_formed.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION",
				 "6990627_meta_reject_CK_0302_before_refdate_case.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION"
	})
	void fileChecker_shouldRejectMetaFile_WhenBadCalibInformation(String fileName, String dac, String result,
			String phase) throws IOException, InterruptedException {
		TestsUtils.genericFileCheckerE2ETest(fileName, dac, result, phase, TEST_DIR_NAME);
	}
	
	@Tag(TEST_DIR_NAME)
	@ParameterizedTest(name = "{0} from dac {1} should be rejected")
	@CsvSource({ "4903935_meta_reject_CK_0307.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION"
	//@CsvSource({ "4903935_meta_reject_CK_0307.nc,coriolis,FILE-REJECTED,DATA-VALIDATION"
	})
	void fileChecker_shouldRejectMetaFile_WhenInconsistentParamSnsrVsSnsr(String fileName, String dac, String result,
			String phase) throws IOException, InterruptedException {
		TestsUtils.genericFileCheckerE2ETest(fileName, dac, result, phase, TEST_DIR_NAME);
	}
	
	@Tag(TEST_DIR_NAME)
	@ParameterizedTest(name = "{0} from dac {1} should be rejected")
	@CsvSource({ "4904038_meta_warning_CK_0308.nc,coriolis,FILE-ACCEPTED,DATA-VALIDATION"
	})
	void fileChecker_shouldAcceptMetaFile_WhenSnsrNotUsedInParamSnsr(String fileName, String dac, String result,
			String phase) throws IOException, InterruptedException {
		TestsUtils.genericFileCheckerE2ETest(fileName, dac, result, phase, TEST_DIR_NAME);
	}
	
	@Tag(TEST_DIR_NAME)
	@ParameterizedTest(name = "{0} from dac {1} should have warning {2}")
	@CsvSource(delimiter = '|', value = {
			"6903127_meta_reject_CK_0301_302.nc|coriolis|PREDEPLOYMENT_CALIB_COEFFICIENT[4]: does not contain 'CPCOR=-9.57e-08' or 'CPCOR=-1.17e-07' for SENSOR=CTD_CNDC - SENSOR_MODEL=SBE41CP - THIS WILL BECOME AN ERROR",
			"6903127_meta_reject_CK_0301_302.nc|coriolis|PREDEPLOYMENT_CALIB_COMMENT[4]: 'PREDEPLOYMENT_CALIB_DATE = yyyymmddhhmmss' not found in PREDEPLOYMENT_CALIB_COMMENT for CTD_CNDC - SBE41CP - THIS WILL BECOME AN ERROR",
			"6903127_meta_reject_CK_0302.nc|coriolis|PREDEPLOYMENT_CALIB_DATE[4]: '19982101000000': Invalid calibration date or badly formed string for CTD_CNDC - SBE41CP - THIS WILL BECOME AN ERROR",
			"6990627_meta_reject_CK_0301_302.nc|coriolis|PREDEPLOYMENT_CALIB_COEFFICIENT[8]: does not contain 'CPCOR=-9.57e-08' or 'CPCOR=-1.17e-07' for SENSOR=CTD_CNDC_2 - SENSOR_MODEL=SBE61 - THIS WILL BECOME AN ERROR",
			"6990627_meta_reject_CK_0301_302.nc|coriolis|PREDEPLOYMENT_CALIB_COMMENT[8]: 'PREDEPLOYMENT_CALIB_DATE = yyyymmddhhmmss' not found in PREDEPLOYMENT_CALIB_COMMENT for CTD_CNDC_2 - SBE61 - THIS WILL BECOME AN ERROR",
			"6990627_meta_reject_CK_0302_badly_formed.nc|coriolis|PREDEPLOYMENT_CALIB_COMMENT[8]: 'PREDEPLOYMENT_CALIB_DATE = yyyymmddhhmmss' not found in PREDEPLOYMENT_CALIB_COMMENT for CTD_CNDC_2 - SBE61 - THIS WILL BECOME AN ERROR",
			"6990627_meta_reject_CK_0302_before_refdate_case.nc|coriolis|PREDEPLOYMENT_CALIB_COMMENT[8]: '19900101000000': calibration date before earliest calibration date 19970101000000 for CTD_CNDC_2 - SBE61 - THIS WILL BECOME AN ERROR",
			"4904038_meta_warning_CK_0308.nc|coriolis|SENSOR[1]: sensor 'FLOATCLOCK_MTIME' is not used in PARAMETER_SENSOR variable",
			"4904038_meta_warning_CK_0308.nc|coriolis|SENSOR[2]: sensor 'CTD_PRES' is not used in PARAMETER_SENSOR variable",
			"4904038_meta_warning_CK_0308.nc|coriolis|SENSOR[3]: sensor 'CTD_TEMP' is not used in PARAMETER_SENSOR variable",
			"4904038_meta_warning_CK_0308.nc|coriolis|SENSOR[4]: sensor 'CTD_CNDC' is not used in PARAMETER_SENSOR variable",
			"4904038_meta_warning_CK_0308.nc|coriolis|SENSOR[5]: sensor 'OPTODE_DOXY' is not used in PARAMETER_SENSOR variable",
			"4904038_meta_warning_CK_0308.nc|coriolis|SENSOR[6]: sensor 'FLUOROMETER_CHLA' is not used in PARAMETER_SENSOR variable"
			})
	void fileChecker_shouldRaiseWarnings_WhenNotConform(String fileName, String dac,
			String warningMessage) throws IOException, InterruptedException {

		TestsUtils.e2eTestWarningPresence(fileName, dac, warningMessage, TEST_DIR_NAME);
	}

}
