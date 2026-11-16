package fr.coriolis.checker.core;


import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.colorado.cires.argonaut.xml.filecheck.FileCheckResults;
import java.io.IOException;
import java.io.Reader;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.text.NumberFormat;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class ArgoFileCheckExecutorTest {

	// This routine consists of a subset of tests that are run when building the project
	// if they fail, the jar is not produced.
	// N.B.: More thorough tests are performed using the ./mvnw verify, defined within the 
	// classes of file_checker_exec\src\test\java\fr\coriolis\checker\e2etests
	private static final Path outputDir = Paths.get("target"+File.separator+"test-output");
	private static final Path testFiles = Paths.get("src"+File.separator+"test"+File.separator+"netcdf-test-files");


  @BeforeEach
  public void setup() throws Exception {
    FileUtils.deleteQuietly(outputDir.toFile());
    Files.createDirectories(outputDir);
  }

  @AfterEach
  public void tearDown() throws IOException {
    FileUtils.deleteQuietly(outputDir.toFile());
  }

  private static final List<Runnable> RUNNERS = Arrays.asList(
      () -> new ArgoFileCheckExecutor(TestContext.builder()
          .withDacName("aoml")
          .withInDir(testFiles.resolve("TEST_ALL_0003"))
          .withDoNameCheck(false)
          .build())
          .validateFiles(Arrays.asList(
              "BD4900476_032_DOXY2.nc",
              "BD4900476_032_DOXY_2.nc"
          )),
      () -> new ArgoFileCheckExecutor(TestContext.builder()
          .withDacName("coriolis")
          .withInDir(testFiles.resolve("TEST_ALL_0001"))
          .withDoFormatOnly(true)
          .build())
          .validateFiles(Arrays.asList(
              "6903283_badName.nc",
              "6903283_tech.nc")),
      () -> new ArgoFileCheckExecutor(TestContext.builder()
          .withDacName("aoml")
          .withInDir(testFiles.resolve("TEST_ALL_0002"))
          .withDoNameCheck(false)
          .build())
          .validateFiles(Arrays.asList(
              "D4900757_024_CNDC_with_ADJUSTED.nc",
              "D4900757_024_CNDC_without_ADJUSTED.nc"
          )),
      () -> new ArgoFileCheckExecutor(TestContext.builder()
          .withDacName("coriolis")
          .withInDir(testFiles.resolve("TEST_ALL_0006"))
          .withDoNameCheck(false)
          .build())
          .validateFiles(Arrays.asList(
              "5907141_meta_Bad_PIName.nc"
          )),
      () -> new ArgoFileCheckExecutor(TestContext.builder()
          .withDacName("bodc")
          .withInDir(testFiles.resolve("TEST_ALL_0005"))
          .withDoNameCheck(false)
          .build())
          .validateFiles(Arrays.asList(
              "D4900757_024_CNDC_without_ADJUSTED_version-3.0_DMode-A.nc",
              "D4900757_024_CNDC_with_ADJUSTED_version-3.0_DMode-A.nc"
          ))
  );

  @Test
  public void testSingleThread() throws Exception {
    RUNNERS.forEach(Runnable::run);
    assertSavedFiles();
  }

  @Test
  public void testMultiThread() throws Exception {
    ExecutorService pool = Executors.newFixedThreadPool(RUNNERS.size());
    List<Future<?>> futures = new ArrayList<>();
    for (Runnable runner : RUNNERS) {
      futures.add(pool.submit(runner));
    }
    for (Future<?> future : futures) {
      future.get(10, TimeUnit.SECONDS);
    }
    assertSavedFiles();
  }




  private static void assertSavedFiles() throws JAXBException, IOException {
    assertEqualsBD4900476_032_DOXY2();
    assertEqualsBD4900476_032_DOXY_2();
    assertEquals6903283_badName();
    assertEquals6903283_tech();
    assertEqualsD4900757_024_CNDC_with_ADJUSTED();
    assertEqualsD4900757_024_CNDC_without_ADJUSTED();
    assertEquals5907141_meta_Bad_PIName();
    assertEqualsD4900757_024_CNDC_with_ADJUSTED_version_3();
    assertEqualsD4900757_024_CNDC_without_ADJUSTED_version_3();
  }


  private static void assertEqualsBD4900476_032_DOXY2() throws JAXBException, IOException {
    FileCheckResults saved = readFile(outputDir.resolve("BD4900476_032_DOXY2.nc.filecheck"));
    assertEquals("FILE-REJECTED", saved.getStatus());
    assertEquals(18, saved.getErrors().getNumber());
    assertEquals(Arrays.asList(
        "variable: PROFILE_TEMP_DOXY2_QC: not defined in specification 'b_profile:v3.1'",
        "variable: PROFILE_BPHASE_DOXY2_QC: not defined in specification 'b_profile:v3.1'",
        "variable: PROFILE_DOXY2_QC: not defined in specification 'b_profile:v3.1'",
        "variable: TEMP_DOXY2: not defined in specification 'b_profile:v3.1'",
        "variable: TEMP_DOXY2_QC: not defined in specification 'b_profile:v3.1'",
        "variable: TEMP_DOXY2_ADJUSTED: not defined in specification 'b_profile:v3.1'",
        "variable: TEMP_DOXY2_ADJUSTED_QC: not defined in specification 'b_profile:v3.1'",
        "variable: TEMP_DOXY2_ADJUSTED_ERROR: not defined in specification 'b_profile:v3.1'",
        "variable: BPHASE_DOXY2: not defined in specification 'b_profile:v3.1'",
        "variable: BPHASE_DOXY2_QC: not defined in specification 'b_profile:v3.1'",
        "variable: BPHASE_DOXY2_ADJUSTED: not defined in specification 'b_profile:v3.1'",
        "variable: BPHASE_DOXY2_ADJUSTED_QC: not defined in specification 'b_profile:v3.1'",
        "variable: BPHASE_DOXY2_ADJUSTED_ERROR: not defined in specification 'b_profile:v3.1'",
        "variable: DOXY2: not defined in specification 'b_profile:v3.1'",
        "variable: DOXY2_QC: not defined in specification 'b_profile:v3.1'",
        "variable: DOXY2_ADJUSTED: not defined in specification 'b_profile:v3.1'",
        "variable: DOXY2_ADJUSTED_QC: not defined in specification 'b_profile:v3.1'",
        "variable: DOXY2_ADJUSTED_ERROR: not defined in specification 'b_profile:v3.1'"
    ), saved.getErrors().getErrors());
    assertEquals(0, saved.getWarnings().getNumber());
    assertEquals(Collections.emptyList(), saved.getWarnings().getWarnings());
  }

  private static void assertEqualsBD4900476_032_DOXY_2() throws JAXBException, IOException {
    FileCheckResults saved = readFile(outputDir.resolve("BD4900476_032_DOXY_2.nc.filecheck"));
    assertEquals("FILE-ACCEPTED", saved.getStatus());
    assertEquals(0, saved.getErrors().getNumber());
    assertEquals(Collections.emptyList(), saved.getErrors().getErrors());
    assertEquals(0, saved.getWarnings().getNumber());
    assertEquals(Collections.emptyList(), saved.getWarnings().getWarnings());
  }

  private static void assertEquals6903283_badName() throws JAXBException, IOException {
    FileCheckResults saved = readFile(outputDir.resolve("6903283_badName.nc.filecheck"));
    assertEquals("FILE-REJECTED", saved.getStatus());
    assertEquals(1, saved.getErrors().getNumber());
    assertEquals(Collections.singletonList("Inconsistent file name\n"
            + "\tDAC file name       '6903283_badName.nc'\n"
            + "\tExpected file name according to file type, DIRECTION, DATA_MODE, CYCLE_NUMBER and PLATFORM_NUMBER : '6903283_tech.nc'"),
        saved.getErrors().getErrors());
  }

  private static void assertEquals6903283_tech() throws JAXBException, IOException {
    FileCheckResults saved = readFile(outputDir.resolve("6903283_tech.nc.filecheck"));
    assertEquals("FILE-ACCEPTED", saved.getStatus());
    assertEquals(0, saved.getErrors().getNumber());
    assertEquals(Collections.emptyList(), saved.getErrors().getErrors());
    assertEquals(0, saved.getWarnings().getNumber());
    assertEquals(Collections.emptyList(), saved.getWarnings().getWarnings());
  }

  private static void assertEqualsD4900757_024_CNDC_with_ADJUSTED() throws JAXBException, IOException {
    FileCheckResults saved = readFile(outputDir.resolve("D4900757_024_CNDC_with_ADJUSTED.nc.filecheck"));
    assertEquals("FILE-ACCEPTED", saved.getStatus());
    assertEquals(0, saved.getErrors().getNumber());
    assertEquals(Collections.emptyList(), saved.getErrors().getErrors());
    assertEquals(1, saved.getWarnings().getNumber());
    assertEquals(Collections.singletonList(
            "VERTICAL_SAMPLING_SCHEME[1]: Invalid: 'Primary sampling: averaged [data averaged with equal weights into irregular pressure bins'   *** WILL BECOME AN ERROR ***"),
        saved.getWarnings().getWarnings());
  }

  private static void assertEqualsD4900757_024_CNDC_without_ADJUSTED() throws JAXBException, IOException {
    FileCheckResults saved = readFile(outputDir.resolve("D4900757_024_CNDC_without_ADJUSTED.nc.filecheck"));
    assertEquals("FILE-ACCEPTED", saved.getStatus());
    assertEquals(0, saved.getErrors().getNumber());
    assertEquals(Collections.emptyList(), saved.getErrors().getErrors());
    assertEquals(1, saved.getWarnings().getNumber());
    assertEquals(Collections.singletonList(
            "VERTICAL_SAMPLING_SCHEME[1]: Invalid: 'Primary sampling: averaged [data averaged with equal weights into irregular pressure bins'   *** WILL BECOME AN ERROR ***"),
        saved.getWarnings().getWarnings());
  }

  private static void assertEquals5907141_meta_Bad_PIName() throws JAXBException, IOException {
    FileCheckResults saved = readFile(outputDir.resolve("5907141_meta_Bad_PIName.nc.filecheck"));
    assertEquals("FILE-ACCEPTED", saved.getStatus());
    assertEquals(0, saved.getErrors().getNumber());
    assertEquals(Collections.emptyList(), saved.getErrors().getErrors());
    assertEquals(1, saved.getWarnings().getNumber());
    assertEquals(Collections.singletonList("PI_NAME : 'BAD' Status: Invalid (not in NVS R40 table)"), saved.getWarnings().getWarnings());
  }

  private static void assertEqualsD4900757_024_CNDC_with_ADJUSTED_version_3() throws JAXBException, IOException {
    FileCheckResults saved = readFile(outputDir.resolve("D4900757_024_CNDC_with_ADJUSTED_version-3.0_DMode-A.nc.filecheck"));
    assertEquals("FILE-ACCEPTED", saved.getStatus());
    assertEquals(0, saved.getErrors().getNumber());
    assertEquals(Collections.emptyList(), saved.getErrors().getErrors());
    assertEquals(0, saved.getWarnings().getNumber());
    assertEquals(Collections.emptyList(), saved.getWarnings().getWarnings());
  }

  private static void assertEqualsD4900757_024_CNDC_without_ADJUSTED_version_3() throws JAXBException, IOException {
    FileCheckResults saved = readFile(outputDir.resolve("D4900757_024_CNDC_without_ADJUSTED_version-3.0_DMode-A.nc.filecheck"));
    assertEquals("FILE-REJECTED", saved.getStatus());
    assertEquals(1, saved.getErrors().getNumber());
    assertEquals(Collections.singletonList("Parameter group CNDC: Variables are missing for this group\n"
        + "\tRequired variables: 'CNDC_ADJUSTED' 'CNDC' 'CNDC_ADJUSTED_ERROR' 'PROFILE_CNDC_QC' 'CNDC_QC' 'CNDC_ADJUSTED_QC' \n"
        + "\tMissing variables:  'CNDC_ADJUSTED' 'CNDC_ADJUSTED_ERROR' 'CNDC_ADJUSTED_QC' "), saved.getErrors().getErrors());
    assertEquals(0, saved.getWarnings().getNumber());
    assertEquals(Collections.emptyList(), saved.getWarnings().getWarnings());
  }

  private static FileCheckResults readFile(Path path) throws IOException, JAXBException {
    try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
      return (FileCheckResults) JAXBContext.newInstance(FileCheckResults.class).createUnmarshaller().unmarshal(reader);
    }
  }

  private static class TestContextBuilder {


    private String dacName;
    private boolean doNulls = false;
    private boolean doFormatOnly = false;
    private boolean doNameCheck = true;
    private boolean doPsalStats = false;
    private boolean doFormatOnlyPre31 = true;
    private Path inDir;

    public TestContextBuilder withDacName(String dacName) {
      this.dacName = dacName;
      return this;
    }

    public TestContextBuilder withDoNulls(boolean doNulls) {
      this.doNulls = doNulls;
      return this;
    }

    public TestContextBuilder withDoFormatOnly(boolean doFormatOnly) {
      this.doFormatOnly = doFormatOnly;
      return this;
    }

    public TestContextBuilder withDoNameCheck(boolean doNameCheck) {
      this.doNameCheck = doNameCheck;
      return this;
    }

    public TestContextBuilder withDoPsalStats(boolean doPsalStats) {
      this.doPsalStats = doPsalStats;
      return this;
    }

    public TestContextBuilder withDoFormatOnlyPre31(boolean doFormatOnlyPre31) {
      this.doFormatOnlyPre31 = doFormatOnlyPre31;
      return this;
    }

    public TestContextBuilder withInDir(Path inDir) {
      this.inDir = inDir;
      return this;
    }

    public TestContext build() {
      return new TestContext(dacName, doNulls, doFormatOnly, doNameCheck, doPsalStats, doFormatOnlyPre31, inDir);
    }
  }

  private static class TestContext implements ArgoFileCheckExecutorContext {

    public static TestContextBuilder builder() {
      return new TestContextBuilder();
    }

    private final String dacName;
    private final boolean doNulls;
    private final boolean doFormatOnly;
    private final boolean doNameCheck;
    private final boolean doPsalStats;
    private final boolean doFormatOnlyPre31;
    private final Path inDir;


    private TestContext(String dacName, boolean doNulls, boolean doFormatOnly, boolean doNameCheck, boolean doPsalStats, boolean doFormatOnlyPre31,
        Path inDir) {
      this.dacName = dacName;
      this.doNulls = doNulls;
      this.doFormatOnly = doFormatOnly;
      this.doNameCheck = doNameCheck;
      this.doPsalStats = doPsalStats;
      this.doFormatOnlyPre31 = doFormatOnlyPre31;
      this.inDir = inDir;
    }


    @Override
    public String getDacName() {
      return dacName;
    }

    @Override
    public boolean isUseOnlineNVS() {
      return false;
    }

    @Override
    public Path getSpecDirName() {
      return Paths.get(".."+File.separator+"file_checker_spec");
    }

    @Override
    public boolean isDoNulls() {
      return doNulls;
    }

    @Override
    public boolean isDoFormatOnly() {
      return doFormatOnly;
    }

    @Override
    public boolean isDoNameCheck() {
      return doNameCheck;
    }

    @Override
    public boolean isDoPsalStats() {
      return doPsalStats;
    }

    @Override
    public boolean isDoFormatOnlyPre31() {
      return doFormatOnlyPre31;
    }

    @Override
    public Path getInDir() {
      return inDir;
    }

    @Override
    public Path getOutDir() {
      return outputDir;
    }

    @Override
    public boolean isDoXml() {
      return true;
    }

    @Override
    public boolean isUseInternalSpecs() {
      return false;
    }

    @Override
    public ApplicationProperties getApplicationProperties() {
      return new ApplicationProperties() {
        @Override
        public String getFcVersion() {
          return "1.1.1";
        }

        @Override
        public String getNvsBaseUrl() {
          return ApplicationProperties.NVS_DEFAULT_BASE_URL;
        }
      };
    }

    @Override
    public VersionInfoProperties getVersionInfoProperties() {
      return new VersionInfoProperties() {

        @Override
        public String getSpVersion() {
          return "2.2.2";
        }
      };
    }
  }

}