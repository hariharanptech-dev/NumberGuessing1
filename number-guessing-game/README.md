# Number Guessing Game

A beginner-friendly number guessing game written in Java 17. The original dark-themed Swing desktop interface is preserved, and a separate console mode is available for headless environments such as Docker.

## Technology stack

- Java 17
- Maven
- Java Swing/AWT for the Windows desktop interface
- JUnit 5 tests
- Multi-stage Docker build using Eclipse Temurin 17

## Project structure

- `com.guessinggame.Main` - application entry point
- `com.guessinggame.ui` - existing Swing desktop interface
- `com.guessinggame.console.ConsoleGame` - terminal mode
- `com.guessinggame.logic.GameEngine` - shared game logic
- `com.guessinggame.util.InputValidator` - shared input validation

## Prerequisites

For local Windows development:

- JDK 17 or newer
- Maven 3.8 or newer

For Docker:

- Docker Desktop running

## Run the Swing desktop application on Windows

From PowerShell in the project directory:

```powershell
mvn exec:java
```

The normal application entry point starts the Swing window. The same behavior is available from the packaged JAR:

```powershell
mvn clean package
java -jar target\number-guessing-game-1.0.0.jar
```

Controls: `Enter` submits a guess, `Esc` returns to the menu, `N` starts another round from the result screen, and `1`/`2`/`3` select Easy/Medium/Hard from the menu.

## Run console mode locally

Console mode does not load Swing or AWT:

```powershell
mvn exec:java -Dexec.args="--console"
```

Or:

```powershell
mvn clean package
java -jar target\number-guessing-game-1.0.0.jar --console
```

The console version supports difficulty selection, numeric input validation, duplicate-guess detection, higher/lower hints, attempt limits, win/loss results, and replaying another round.

## Docker

Build the image:

```powershell
docker build -t number-guessing-game .
```

Run the interactive console game:

```powershell
docker run --rm -it --name number-guessing-game number-guessing-game
```

The Dockerfile passes `--console` to the executable JAR. This means the container starts directly in terminal mode and does not initialize Swing/AWT. The image still includes the native X11/AWT libraries (`libxtst6`, `libxi6`, `libxrender1`, `libxext6`, `libx11-6`, and `libfreetype6`) so the missing `libXtst.so.6` dependency is not left unresolved if an X11-based run is configured later.

## Why the Swing GUI is not the Docker default

Swing requires an operating-system display server. A normal Windows desktop provides one automatically, but a Linux container normally has no `DISPLAY` server. Installing native libraries fixes linker errors such as `libXtst.so.6: cannot open shared object file`, but it does not create a display. noVNC/Xvfb can provide remote display support, but it adds a browser/VNC connection layer and is unnecessary for the terminal workflow.

The existing Swing application remains the default desktop experience on Windows. The Docker default is console mode so it can be played directly through `docker run -it` without a browser connection.

An X11/Swing Docker run is possible only when an X server is separately configured and shared with the container. That configuration is platform-specific and has not been claimed or tested as part of the default setup.

## Build and test

```powershell
mvn clean test
mvn clean package
```

## Troubleshooting

- **`docker` is not recognized:** Start/install Docker Desktop and open a new PowerShell window.
- **No interactive prompts:** Include both `-i` and `-t` in `docker run --rm -it ...`.
- **Swing does not open locally:** Confirm JDK 17 is installed and run the desktop command without `--console`.
- **`libXtst.so.6` in a custom GUI container:** Confirm the runtime image installs `libxtst6` and rebuild without stale layers using `docker build --no-cache -t number-guessing-game .`.
