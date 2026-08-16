FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends nodejs npm \
    && rm -rf /var/lib/apt/lists/*
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM maven:3.9.9-eclipse-temurin-21
WORKDIR /app
COPY docker/StaticFileServer.java /tmp/StaticFileServer.java
RUN javac -d /opt/frenchmentor-static-server /tmp/StaticFileServer.java
COPY --from=build /app/dist /usr/share/frenchmentor/html
EXPOSE 80
ENTRYPOINT ["java", "-cp", "/opt/frenchmentor-static-server", "StaticFileServer", "/usr/share/frenchmentor/html", "80", "http://backend:8080"]
