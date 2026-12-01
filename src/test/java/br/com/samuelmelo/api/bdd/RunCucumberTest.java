package br.com.samuelmelo.api.bdd;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

/**
 * Ponto de entrada do Cucumber dentro do JUnit 5.
 * Os .feature ficam em src/test/resources/features e os steps neste pacote.
 * Rodar só o BDD: mvn test -Dtest=RunCucumberTest
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "br.com.samuelmelo.api.bdd.steps")
public class RunCucumberTest {
}
