package com.library.LibraryStatefull.cucumber.runner;

import io.cucumber.junit.platform.engine.Cucumber;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;
import static io.cucumber.junit.platform.engine.Constants.*;

/**
 * Запускатель Cucumber тестов.
 * Настраивает параметры выполнения тестов.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("cucumber/features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME,
        value = "com.library.LibraryStatefull.cucumber")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty, html:target/cucumber-reports/cucumber.html," +
                "json:target/cucumber-reports/cucumber.json," +
                "junit:target/cucumber-reports/cucumber.xml")
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME,
        value = "not @wip") // Исключаем тесты в разработке
@ConfigurationParameter(key = EXECUTION_MODE_PROPERTY_NAME,
        value = "concurrent")
@Cucumber
public class CucumberTestRunner {
    // Класс-заглушка для настройки Cucumber через аннотации
}