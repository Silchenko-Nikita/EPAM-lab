package com.epam.bdd.it;

import com.epam.it.support.AggregatorMsJarRunner;
import com.epam.it.support.ArtemisTc;
import com.epam.it.support.MongoTc;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.spring.CucumberContextConfiguration;
import org.junit.jupiter.api.Assumptions;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("it")
public class SpringCucumberConfigIt {

    static final String JAR_PATH       = System.getProperty("aggregator-ms.jar.path", "it-bin/aggregator-ms.jar");
    static final int    MS2_PORT       = Integer.getInteger("aggregator-ms.port", 8083);
    static final String JWT_SECRET_B64 = System.getProperty("it.jwt.secret",   "mYB3V1S1gOvYx4cHUKh1KJfO+X5W0PaUdD3ez1Fuxro=");
    static final String JWT_ISSUER     = System.getProperty("it.jwt.issuer",   "trainings-crm");
    static final String JWT_AUDIENCE   = System.getProperty("it.jwt.audience", "trainings-crm-aggregator");

    private static volatile MongoTc MONGO;
    private static volatile ArtemisTc ARTEMIS;
    private static volatile boolean   BOOTED = false;

    private static MongoTc mongo() {
        if (MONGO == null) {
            synchronized (SpringCucumberConfigIt.class) {
                if (MONGO == null) MONGO = new MongoTc();
            }
        }
        return MONGO;
    }

    @Before(value = "@it", order = 0)
    public synchronized void bootMs2Once() throws Exception {
        Assumptions.assumeTrue(dockerAvailable(), "Skip: Docker is not available for @it");
        if (BOOTED) return;

        var a = artemis();
        var mongoUri = mongo().uri();

        AggregatorMsJarRunner.startOrSkip(
                JAR_PATH, a.host(), a.port(),
                JWT_SECRET_B64, JWT_ISSUER, JWT_AUDIENCE,
                MS2_PORT,
                mongoUri
        );
        BOOTED = true;
    }

    @DynamicPropertySource
    static void dynamicProps(DynamicPropertyRegistry r) {
        Assumptions.assumeTrue(dockerAvailable(), "Skip: Docker is not available for @it");
        var a = artemis();

        r.add("spring.artemis.broker-url", () -> "tcp://" + a.host() + ":" + a.port());
        r.add("spring.artemis.user",       () -> "test");
        r.add("spring.artemis.password",   () -> "test");

        r.add("logging.level.org.springframework.jms",                 () -> "DEBUG");
        r.add("logging.level.org.apache.activemq.artemis.core.client", () -> "DEBUG");
        r.add("logging.level.org.apache.activemq.artemis.jms.client",  () -> "DEBUG");
    }

    @AfterAll
    public static void shutdownAll() {
        AggregatorMsJarRunner.stopIfRunning();
        if (ARTEMIS != null) { ARTEMIS.stop(); ARTEMIS = null; }
        if (MONGO   != null) { MONGO.stop();   MONGO   = null; }
        BOOTED = false;
    }

    private static boolean dockerAvailable() {
        try { DockerClientFactory.instance().client(); return true; }
        catch (Throwable t) { return false; }
    }

    private static ArtemisTc artemis() {
        if (ARTEMIS == null) {
            synchronized (SpringCucumberConfigIt.class) {
                if (ARTEMIS == null) ARTEMIS = new ArtemisTc();
            }
        }
        return ARTEMIS;
    }
}
