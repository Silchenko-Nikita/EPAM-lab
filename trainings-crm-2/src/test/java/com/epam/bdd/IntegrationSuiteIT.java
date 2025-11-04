package com.epam.bdd;

import org.junit.platform.suite.api.*;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key="cucumber.glue", value="com.epam.bdd.steps,com.epam.bdd.it")
@ConfigurationParameter(key="cucumber.filter.tags", value="@it and not @component")
public class IntegrationSuiteIT {}

