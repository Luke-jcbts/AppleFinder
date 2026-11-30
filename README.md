# Project AppleFinder

A Java program that generates a description of the recommended apple variety in the terminal 
based on user preferences and data pulled from a local CSV or online HTML source. 

## The Problem

Apple varieties have different sweetness, tartness, and textures, so looking up details can be time-consuming. 
I wanted to develop a program that recommends varieties based on a person’s taste preferences, including a 
description that contains information about its taste and other interesting facts.

## How It Works

- On run, the program loads HTML data from the Apples from New York website, or from a local CSV file when started with --csv
- The HTML/CSV parsers read and construct "profiles" for each fetched apple variety, which hold all their information
- The finder uses these profiles (stored in memory) and compares them with the user's preferences
- If there is an exact match, the finder returns that match's description. If not, the finder prints out a numbered list showing all equally close matches
- If there are multiple matches, the user may choose which description to read by typing in the corresponding number
- The program runs until the user quits the application or a startup error occurs

![System diagram](docs/Flowchart.pdf)

## Tech Stack

- **Language:** Java 
- **Libraries:** jsoup, Apache Commons CSV
- **External tools:** IntelliJ
- **Sources:** Apples from New York; the user may use other properly formatted CSV sources
- HTML data is accessed through Java’s HttpClient class 
- The parsed HTML or CSV data will be stored in memory during each run 

## Setup

### 1. Install Git and JDK 25

```bash
git --version
java --version
javac --version
```

Both java and javac should report version 25. Git should report git followed by a version number (something like git version 2.43.0). 
If not, run the following bash commands for your operating system. 

**Windows**
```bash
winget install --id Git.Git --exact --source winget
winget install --id EclipseAdoptium.Temurin.25.JDK --exact --source winget
```

Once they finish, open a new Git Bash window for the remaining steps. If you do not have the winget tool installed, follow the guide [here](https://learn.microsoft.com/en-us/windows/package-manager/winget/) to download and install it. 

**Linux (Ubuntu)**
```bash
sudo apt update
sudo apt install git openjdk-25-jdk
```

Run the version commands again. If a command is not found, check that the tool is on your PATH.

### 2. Clone the repository

```bash
git clone https://github.com/Luke-jcbts/AppleFinder.git
cd AppleFinder
```

Run the remaining commands from the AppleFinder (project) folder. 

### 3. Download the libraries

The public repo contains the Java sources. Download these libraries once per clone. jsoup reads the online HTML, Apache Commons CSV, IO, and Codec support CSV loading.

```bash
mkdir -p lib

curl -fL -o lib/jsoup-1.24.1.jar "https://repo.maven.apache.org/maven2/org/jsoup/jsoup/1.24.1/jsoup-1.24.1.jar"
curl -fL -o lib/commons-csv-1.14.1.jar "https://repo.maven.apache.org/maven2/org/apache/commons/commons-csv/1.14.1/commons-csv-1.14.1.jar"
curl -fL -o lib/commons-io-2.20.0.jar "https://repo.maven.apache.org/maven2/commons-io/commons-io/2.20.0/commons-io-2.20.0.jar"
curl -fL -o lib/commons-codec-1.19.0.jar "https://repo.maven.apache.org/maven2/commons-codec/commons-codec/1.19.0/commons-codec-1.19.0.jar"
```

## Usage

How to actually run the thing, with examples.

```bash
./backup.sh ~/Documents
```

## Roadmap

### MVP scope 

- HttpsRequest HTML data from the Apples from New York website and parses the data with jsoup 
- Asks for user preferences in the terminal; handles exceptions 
- Recommends the closest matching varieties based on parsed data 
- Prints the selected variety’s name, taste, and web description, along with the source URL when available.

### Planned Features 

- [ ] Location-based arguments for user preference
- [ ] Best store prices for a variety 
- [ ] Image of apple variety in description
- [x] Support for CSV data type

## Author

Luke Li, [my GitHub](https://github.com/Luke-jcbts)
