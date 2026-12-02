# Runs the Spotify API test suite in a container with Java 21 and Maven.
FROM maven:3.9-eclipse-temurin-21

WORKDIR /app

# 1) Copy only pom.xml and download dependencies.
#    Docker caches this layer, so later builds skip the download unless pom.xml changes.
COPY pom.xml .
RUN mvn -B dependency:go-offline

# 2) Copy the rest of the project.
COPY testng.xml .
COPY src ./src

# Secrets are NOT in the image. They are passed when the container starts:
#   docker run --env-file <file> spotify-api-automation
CMD ["mvn", "-B", "test"]