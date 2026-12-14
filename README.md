# STAGS-Software-Training

## Welcome!
This course was created to teach students of FRC Team 1262 robot programming. We will go through subsystem structure, command-based programming, motor control, and autonomous modes. By the end of this course, you should have the knowledge needed to program an FRC robot.

## Setup
The course is run inside of a program named [Coderunner](https://mathewdunne.github.io/CodeRunner/). The software allows you to go through these lesson modules inside your browser, with a code editor and robot sim. If you have any issues installing or running anything, please speak with a mentor.

### Installation
1. Begin by installing [Docker Desktop](https://docs.docker.com/get-docker/desktop/). This will be used to run everything.
2. Install [Git](https://git-scm.com/install/) if you don't have it already. This will be used to obtain the files for Coderunner, though we will use it constantly when working on any projects.
3. Open your terminal (on Windows this will be Command Prompt) and type in these two commands. This will create a folder with all of Coderunner's files.
```bash
git clone https://github.com/mathewdunne/CodeRunner coderunner
cd coderunner
```
4. To start Coderunner, type this command, which differs on each operating system. If you get an error message after a minute or so, retype the command, and it will usually finish.

**Linux**:
```bash
CODERUNNER_DOCKER_GID=$(stat -c '%g' /var/run/docker.sock) CODERUNNER_DEMO_MODE=1 docker compose up
```
**Windows**:
```bash
set "CODERUNNER_DEMO_MODE=1" && docker compose up
```

5. After this point, you can open Docker Desktop and start Coderunner, which will now be listed in **Containers**. This is much easier. I would recommend stopping Coderunner from Docker Desktop and then restarting it from here.

6. To view the Coderunner interface in your browser, go to http://localhost:4000. In some cases, a mentor may host Coderunner from their device and allow students to join. They will provide a link in this case.

7. When opening the Coderunner interface for the first time, you will be asked what project you want to open. There is an option to import a team project. Copy the [link](https://github.com/FieryFuryGame/STAGS-Software-Training) to this repository, and paste it into the text field. This will give you access to each module.

## Good Luck!