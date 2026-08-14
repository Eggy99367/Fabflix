FROM maven:3.8.5-openjdk-11-slim AS builder

# install npm
RUN apt-get update && apt-get install -y curl \
    && curl -fsSL https://deb.nodesource.com/setup_18.x | bash - \
    && apt-get install -y nodejs \
    && rm -rf /var/lib/apt/lists/*

ARG MVN_PROFILE="default"

# create and `cd` into a folder called "app" inside the virtual machine
WORKDIR /app

# copy everything in the current folder into the "app" folder. (src/ WebContent/ etc)
COPY . .

# download dependencies
RUN cd frontend && npm install && cd ..

# build React pages into static files and move to WebContent
RUN chmod +x ./deploy_react.sh
RUN ./deploy_react.sh

# compile the application inside the app folder to generate the war file
RUN mvn clean package -P${MVN_PROFILE}

# download all the necessary software to run tomcat (this is another base image)
FROM tomcat:10-jdk11

# `cd` into the "app" folder inside the machine
WORKDIR /app

# remove tomcat's default ROOT app so it doesn't conflict with ours
RUN rm -rf /usr/local/tomcat/webapps/ROOT

# copy the war file what we have generated earlier into the tomcat webapps folder inside the container
COPY --from=builder /app/target/fabflix.war /usr/local/tomcat/webapps/ROOT.war

# open the 8080 port of the container, so that outside requests can reach the tomcat server
EXPOSE 8080

# start tomcat server in the foreground
CMD ["catalina.sh", "run"]

# Side note: The final image would only contain the `tomcat` base image but not the `maven` base image.
# Learn more about Docker multi-stage build at (https://docs.docker.com/build/building/multi-stage/).