FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
ARG VITE_API_BASE_URL=/api/v1
ARG VITE_ENABLE_DEMO_FALLBACK=true
ENV VITE_API_BASE_URL=${VITE_API_BASE_URL}
ENV VITE_ENABLE_DEMO_FALLBACK=${VITE_ENABLE_DEMO_FALLBACK}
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
