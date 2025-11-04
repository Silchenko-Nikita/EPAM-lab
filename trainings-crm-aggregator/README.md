run artemis

docker run -it --rm -p 61616:61616 -p 8161:8161 -e ARTEMIS_USERNAME=artemis -e ARTEMIS_PASSWORD=artemis  vromero/activemq-artemis

run mongo

docker run -d --name mongo -p 27017:27017 -v mongo_data:/data/db mongo:7

build docker image

mvn -pl aggregatorMs -am -DskipTests spring-boot:build-image
