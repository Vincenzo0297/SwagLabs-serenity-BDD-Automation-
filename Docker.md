# Swag Labs Automation — Docker Execution Guide

Run the Serenity BDD, Cucumber, Java and Maven automation framework inside Docker, using a separate Selenium Chrome container. Docker Compose is not required. This guide covers both manual local execution and automated execution triggered by Jenkins.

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

## Using Docker Desktop — Run and monitor automation

### 1. Open the Containers tab

After creating the automation container using Step 10, open Docker Desktop → **Containers** (not Images). Turn off **Only show running containers** to see completed containers too.

| Container | During execution | After execution |
|---|---|---|
| `selenium-chrome` | Running | Running until stopped manually |
| `swaglabs-automation-container` | Running | Exited |

An exited automation container is normal for a test runner; it does not by itself indicate success or failure. If it is missing, check `docker ps -a` and whether it was created using `--rm`.

### 2. Monitor automation logs

Click `swaglabs-automation-container` → **Logs**. Review Maven output, Cucumber scenarios and test results. Look for `BUILD SUCCESS`, verify that tests actually ran and check the exit code using Step 11.

### 3. Watch Chrome inside Docker

Open the [Selenium Grid dashboard](http://localhost:4444/ui) while tests are running. Select **Sessions** and an active session. If live viewing is available, use it to watch browser actions. Chrome runs inside Docker rather than opening on the Windows desktop.

### 4. Retrieve the Serenity report

Keep the completed automation container until reports have been copied. From the project terminal:

```powershell
New-Item -ItemType Directory -Force .\docker-reports | Out-Null
docker cp swaglabs-automation-container:/app/target/site/serenity/. ./docker-reports/
Start-Process ".\docker-reports\index.html"
```

The report must have been generated successfully. Save reports separately for each run if needed.

### 5. Run again directly from Docker Desktop

If both containers were retained and configured correctly:

1. Click Start (▶) beside `selenium-chrome`.
2. Wait for Selenium readiness (`http://localhost:4444/status`, `value.ready` is true).
3. Click Start (▶) beside `swaglabs-automation-container`.
4. Monitor Logs and check test results.
5. Copy the Serenity report before removing the container or starting another run.
6. Stop Selenium when finished, if desired.

Alternatively, restart the existing automation container and attach to its output:

```powershell
docker start -a swaglabs-automation-container
```

Do not perform Step 13 cleanup if you want to reuse the same container through Docker Desktop. If code or configuration changes, rebuild the image and recreate the automation container after saving its reports; restarting an old container does not pick up a newly built image.

No Jenkins, IntelliJ or Docker Compose is required to start the existing containers through Docker Desktop. A terminal is still useful for report extraction and troubleshooting.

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

## Jenkins — Automated Docker execution

### 1. Prepare Docker

Start Docker Desktop and ensure Selenium is running and ready:

```powershell
docker start selenium-chrome
docker network inspect swaglabs-network
(Invoke-RestMethod http://localhost:4444/status).value.ready
```

### 2. Update the Jenkinsfile deployment stage

Replace the previous Maven version verification stage with the following. The existing environment variables `CONTAINER_NAME` and `DOCKER_IMAGE` refer to `swaglabs-automation-container` and `swaglabs-automation:1.0` respectively.

```groovy
stage('Deploy to Docker') {
    steps {
        echo 'Deploying Automation Framework to Docker'

        bat 'docker run --network swaglabs-network --name %CONTAINER_NAME%-%BUILD_NUMBER% %DOCKER_IMAGE% mvn clean verify -Denvironment=docker'

        echo 'Docker Automation Execution Completed'
    }
}
```

The build number gives each Jenkins run a unique container name. Unlike `mvn -version`, this command executes the automation tests. Unlike `--rm`, it retains the completed container for inspection and report retrieval.

### 3. Push and run Jenkins

```powershell
git add Jenkinsfile
git commit -m "Enable automated Docker test execution"
git push origin main
```

Open http://localhost:8080, select **SwagLab Pipeline**, and click **Build Now**. Jenkins builds the image and automatically creates and starts the automation container. Do not manually start another automation container while Jenkins is running.

### 4. Monitor and retrieve reports

Open Docker Desktop → Containers → the automation container for the current build → Logs. A completed container normally shows Exited. Check the actual test results and exit code.

For example, for Jenkins build 12 (replace 12 with your actual build number):

```powershell
$container = 'swaglabs-automation-container-12'
docker ps -a
docker logs $container
docker inspect $container --format '{{.State.ExitCode}} {{.State.OOMKilled}}'
New-Item -ItemType Directory -Force .\docker-reports-12 | Out-Null
docker cp "${container}:/app/target/site/serenity/." ./docker-reports-12/
Start-Process ".\docker-reports-12\index.html"
```

After saving the reports, optionally remove the completed container:

```powershell
docker rm $container
```

Automated report extraction and cleanup in Jenkins are still pending. The existing Jenkins archive stage may contain Windows test reports rather than the Docker test reports. If the existing Windows Test stage is retained, the suite runs twice.

### 5. Resolve an existing container name conflict

```powershell
docker ps -a
docker rename swaglabs-automation-container swaglabs-automation-old
```

Only rename if the original name exists and the destination name is unused. The build-number suffix prevents the original fixed-name conflict. Preserve any required reports before removing old containers.

### Jenkins workflow diagram

```mermaid
flowchart TD
    A[Start Docker Desktop and Selenium] --> B[Click Build Now in Jenkins]
    B --> C[Checkout GitHub code]
    C --> D[System Health Check]
    D --> E[Build and Windows Test]
    E --> F[Build Docker Image]
    F --> G[Deploy and automatically start automation container]
    G --> H[Execute tests using Selenium container]
    H --> I[Container exits with test result]
    I --> J[Inspect logs and retrieve Docker reports]
    J --> K[Optional container cleanup]
```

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
| `docker rename` | Rename an existing container |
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

Jenkins and Selenium browser execution in Docker were previously verified. The Jenkins deployment command has now been updated to automatically execute the automation container, as confirmed by the user. Verify the test summary and exit code for each run; automated Docker report extraction and cleanup remain pending. For reproducible future builds, consider pinning the Selenium image to a tested version rather than `latest`.
