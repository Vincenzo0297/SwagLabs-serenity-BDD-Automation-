# Swag Labs Automation — Docker Execution Guide

Run the Serenity BDD, Cucumber, Java and Maven automation framework inside Docker, using a separate Selenium Chrome container. Docker Compose and Jenkins are not required for this local workflow.

## Prerequisites

- Docker Desktop running in Linux container mode.
- Project Dockerfile with `/app` as its working directory and a Java version compatible with `pom.xml`.
- `serenity.conf` containing the `docker` environment with remote WebDriver URL `http://selenium-chrome:4444/wd/hub`.
- PowerShell terminal in the project root.

## Phase 1 — Initial setup

### 1. Verify Docker

```powershell
docker --version
docker info
```

### 2. Navigate to the project

```powershell
cd "C:\Users\vince\IdeaProjects\OrangeHRM_System_Automation_Testing"
```

### 3. Download Selenium Chrome

```powershell
docker pull selenium/standalone-chrome:latest
```

### 4. Create a shared network (once only)

```powershell
docker network create swaglabs-network
docker network ls
```

Skip creation if the network already exists.

### 5. Configure the Selenium container

For a new container only:

```powershell
docker run -d --name selenium-chrome --network swaglabs-network -p 127.0.0.1:4444:4444 --shm-size=2g selenium/standalone-chrome:latest
```

For an existing container, connect it to the network if it is not already connected:

```powershell
docker network connect swaglabs-network selenium-chrome
```

### 6. Start Selenium and check readiness

```powershell
docker start selenium-chrome
docker ps
(Invoke-RestMethod http://localhost:4444/status).value.ready
```

Wait until the readiness command returns `True`. Dashboard: http://localhost:4444/ui.

## Phase 2 — Build and execute automation

### 7. Build the automation image

```powershell
docker build -t swaglabs-automation:1.0 .
```

### 8. Verify images

```powershell
docker images
```

Expected images: `selenium/standalone-chrome:latest` and `swaglabs-automation:1.0`.

### 9. Verify Maven and Java inside Docker

```powershell
docker run --rm swaglabs-automation:1.0 mvn -version
```

Confirm Java matches the project requirements.

### 10. Execute the automation tests

```powershell
docker run --network swaglabs-network --name swaglabs-automation-container swaglabs-automation:1.0 mvn clean verify -Denvironment=docker
```

The container is retained after execution so logs and reports can be retrieved. No target bind mount is used, avoiding the possible mounted-directory issue observed during Maven clean. If a container with this name already exists, retrieve its reports and remove it before running again.

### 11. Verify execution

```powershell
docker ps -a
docker logs swaglabs-automation-container
docker inspect swaglabs-automation-container --format '{{.State.ExitCode}} {{.State.OOMKilled}}'
```

Exit code `0` normally indicates success. Confirm the Maven test summary shows tests actually executed. An automation container stopping after tests finish is normal.

### 12. Extract Serenity reports

```powershell
New-Item -ItemType Directory -Force .\docker-reports | Out-Null
docker cp swaglabs-automation-container:/app/target/site/serenity/. ./docker-reports/
Start-Process ".\docker-reports\index.html"
```

This requires the report to have been generated successfully. Use a fresh report directory for each run if you want to avoid mixing old and new reports.

## Phase 3 — Cleanup

### 13. Remove the completed automation container

Only after saving any required reports and logs:

```powershell
docker rm swaglabs-automation-container
```

### 14. Stop Selenium Chrome

```powershell
docker stop selenium-chrome
```

### 15. Verify container status

```powershell
docker ps -a
```

Keep the images and network for future runs.

## Daily execution

After the initial setup, run from the project root:

```powershell
docker start selenium-chrome
(Invoke-RestMethod http://localhost:4444/status).value.ready
```

Wait for `True`, then run:

```powershell
docker build -t swaglabs-automation:1.0 .
docker run --network swaglabs-network --name swaglabs-automation-container swaglabs-automation:1.0 mvn clean verify -Denvironment=docker
```

After checking the test results, extract reports and clean up:

```powershell
New-Item -ItemType Directory -Force .\docker-reports | Out-Null
docker cp swaglabs-automation-container:/app/target/site/serenity/. ./docker-reports/
docker rm swaglabs-automation-container
docker stop selenium-chrome
```

Skip rebuilding if the image already contains the desired source code and configuration. Do not remove the automation container until any required reports have been copied.

## Architecture

```mermaid
flowchart TD
    A[PowerShell / IntelliJ] --> B[Docker Engine]
    subgraph N[swaglabs-network]
        C[Automation container: Java, Maven, Serenity, Cucumber]
        D[Selenium Chrome container]
        C -->|Remote WebDriver: selenium-chrome:4444| D
    end
    B --> C
    B --> D
    D --> E[Swag Labs website]
    C --> F[Serenity report]
    F -->|docker cp| G[Windows: docker-reports]
```

## Docker command cheat sheet

| Command | Purpose |
|---|---|
| `docker --version` | Check Docker version |
| `docker info` | Check Docker Engine |
| `docker pull` | Download image |
| `docker images` | List images |
| `docker build` | Build image |
| `docker network create` | Create network |
| `docker network ls` | List networks |
| `docker network connect` | Connect container to network |
| `docker run` | Create and execute container |
| `docker start` | Start existing container |
| `docker stop` | Stop container |
| `docker ps` | List running containers |
| `docker ps -a` | List all containers |
| `docker logs` | View logs |
| `docker inspect` | Inspect container details |
| `docker cp` | Copy files between container and host |
| `docker rm` | Remove container |
| `docker rmi` | Remove image |

## Troubleshooting

| Issue | Action |
|---|---|
| Container name already exists | Inspect the old container, save reports, then remove it before retrying. |
| Selenium not ready | Check `docker logs selenium-chrome` and the status endpoint. |
| Remote WebDriver connection fails | Check that both containers share `swaglabs-network` and that the Docker environment uses `selenium-chrome:4444`. |
| Maven clean stops at `/app/target` | Run without the target bind mount and inspect retained container logs and exit status. |
| Java compilation error | Check the Docker image Java version against `pom.xml`. |
| Report not found | Inspect Maven output and confirm Serenity report generation completed. |

## Implementation status

Jenkins and Selenium browser execution in Docker were previously verified. Full automation execution inside Docker is still to be verified. Integrate these commands into Jenkins only after the local workflow succeeds. For reproducible future builds, consider pinning the Selenium image to a tested version rather than `latest`.
