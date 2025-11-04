package com.epam.bdd;

import org.junit.platform.suite.api.*;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = "cucumber.plugin", value = "pretty, summary," +
        " html:target/cucumber/report.html, json:target/cucumber/report.json")
@ConfigurationParameter(key = "cucumber.glue", value = "com.epam.bdd")
@ConfigurationParameter(key = "cucumber.execution.parallel.enabled", value = "false")
@ConfigurationParameter(key = "cucumber.filter.tags", value = "@component")
public class ComponentSuiteCT {
}
