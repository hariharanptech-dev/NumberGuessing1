# Stage 1: Build the shaded JAR with Maven and JDK 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests

# Stage 2: Runtime with JRE 17 + virtual display (Xvfb) + noVNC for browser/Render access
FROM eclipse-temurin:17-jre
WORKDIR /app

# Install virtual X11 display, lightweight window manager, VNC server, and noVNC web client
RUN apt-get update && apt-get install -y --no-install-recommends \
    xvfb \
    fluxbox \
    x11vnc \
    novnc \
    websockify \
    && rm -rf /var/lib/apt/lists/* \
    && ln -sf /usr/share/novnc/vnc.html /usr/share/novnc/index.html

COPY --from=build /app/target/number-guessing-game-1.0.0.jar app.jar

ENV DISPLAY=:99
ENV PORT=8080

EXPOSE 8080

# Start virtual display, window manager, Swing app, VNC server, and noVNC web server on $PORT
CMD ["sh", "-c", "Xvfb :99 -screen 0 1024x768x24 & sleep 1 && fluxbox & x11vnc -display :99 -nopw -listen localhost -xkb -forever -shared & java -jar app.jar & exec websockify --web=/usr/share/novnc ${PORT:-8080} localhost:5900"]
