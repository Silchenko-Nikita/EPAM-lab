package com.epam.it.support;

import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

public final class MongoTc {
    private final MongoDBContainer c = new MongoDBContainer(DockerImageName.parse("mongo:6.0"));
    public MongoTc() { c.start(); }
    public String uri()  { return c.getConnectionString(); }
    public String host() { return c.getHost(); }
    public int    port() { return c.getMappedPort(27017); }
    public void   stop() { c.stop(); }
}
