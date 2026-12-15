# STAGS-Software-Training

## Welcome!
This course was created to teach students of FRC Team 1262 robot programming. We will go through subsystem structure, command-based programming, motor control, and autonomous modes. By the end of this course, you should have the knowledge needed to program an FRC robot. Note that you should have a basic knowledge of Java before beginning.

## Setup
The course is run inside of a program named [Coderunner](https://mathewdunne.github.io/CodeRunner/). The software allows you to go through these lesson modules inside your browser, with a code editor and robot sim. **If you have any issues installing or running anything, please speak with a mentor.**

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

5. After this point, you can open Docker Desktop and start Coderunner, which will now be listed in **Containers**. This is much easier. Stop Coderunner, then navigate to the directory that you cloned the files to. We need to configure Coderunner to link to these lesson files.

6. Rename the '.env.example' to '.env'. Open the file in notepad, and find this line:
```
# LESSONS_CATALOG_REPO=mathewdunne/coderunner-lessons   # owner/repo or full https URL
```

7. Replace it with this (make sure to remove the hashtag):
```
LESSONS_CATALOG_REPO=FieryFuryGame/STAGS-Software-Training   # owner/repo or full https URL
```

8. Save the file, and start Coderunner.

## Good Luck!