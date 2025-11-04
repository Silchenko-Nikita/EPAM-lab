package com.epam.bdd;

import org.junit.platform.suite.api.*;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = "cucumber.glue", value = "com.epam.bdd.steps,com.epam.bdd.component")
@ConfigurationParameter(key = "cucumber.plugin", value = "pretty, summary, html:target/cucumber/component-report.html")
@ConfigurationParameter(key = "cucumber.filter.tags", value = "@component and not @it")
public class ComponentSuiteCT {}
