# Project AppleFinder

A Java program that recommends apple varieties in the terminal based on user preferences and generates a description for the recommended variety.

## The Problem

Apple varieties have different sweetness, tartness, and textures, so looking up details can be time-consuming. 
I wanted to develop a program that recommends varieties based on a person’s taste preferences, including a 
description that contains information about its taste and other interesting facts.

## How It Works

- On run, the program loads HTML data from the Apples from New York website, or from a local CSV file when started with --csv
- The HTML/CSV parsers read and construct "profiles" for each fetched apple variety, which hold all their information
- A profile stores a variety's name, taste category, description, and source URL when available
- The finder uses these profiles (stored in memory) and compares them with the user's preferences
- It prints out a numbered list showing all matches tied for the lowest score. The user enters a variety's number to read its description
- Entering `q` at the variety menu returns to the preference prompts. Entering `q` again (at the preference prompt) exits the program.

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

The public repo contains the Java sources and the required libraries. jsoup reads the online HTML, Apache Commons CSV, IO, and Codec support CSV loading.

## Usage

Open a terminal and cd into the AppleFinder folder. Type in bash

```bash
java -cp "lib/*" src/Main.java
```

This runs the program with the online HTML data. You cannot run the HTML data if you  do not have internet connection. To run it with a local CSV file, use the ```apples.csv``` data in the tests folder:

```bash
java -cp "lib/*" src/Main.java --csv tests/apples.csv
```

Here's an example session with the CSV data. ```[]``` denotes user input. 

```
Welcome to Apple Finder!
Loading...
Preferred sweetness (1-4, or q to exit AppleFinder): [4]
Preferred tartness (1-4, or q to exit AppleFinder): [1]

Your preferences: sweetness 4/4, tartness 1/4.
Equally close matches:
1. Fuji
2. Ambrosia
3. SnapDragon
Choose a variety to read about (1-3, or q to return to preferences): [1]

Recommended variety: Fuji
Taste: Very Sweet (sweetness 4/4, tartness 1/4).
Description:
Dense, crisp flesh with a pronounced sweetness.

Choose a variety to read about (1-3, or q to return to preferences): [q]
Preferred sweetness (1-4, or q to exit AppleFinder): [q]
Thank you!
```

Example session with the HTML data. This version uses the web description for varieties. The lines fit to the size of the terminal window. Again, ```[]``` denotes user input. 

```
Welcome to Apple Finder!
Loading...
Preferred sweetness (1-4, or q to exit AppleFinder): [4]
Preferred tartness (1-4, or q to exit AppleFinder): [1]

Your preferences: sweetness 4/4, tartness 1/4.
Equally close matches:
1. Cameo
2. Evercrisp®
3. Fuji
4. Honeycrisp
Choose a variety to read about (1-4, or q to return to preferences): [3]

Recommended variety: Fuji
Taste: Very Sweet (sweetness 4/4, tartness 1/4).
Description (https://www.applesfromny.com/varieties/fuji/):
Fuji apples have it all – they’re super sweet, wildly juicy, extremely crisp, and ideal for
snacking. This Japanese apple has American parents, Red Delicious and Ralls Janet, an antiqu
e apple that goes back to the days of Thomas Jefferson and 1793.

Choose a variety to read about (1-4, or q to return to preferences): [q]
Preferred sweetness (1-4, or q to exit AppleFinder): [q]
Thank you!
```

### Fat JAR 

Alternatively, you can also run the program using the fat JAR file in dist. The bash commands are the same for each platform. 

***HTML***
```bash
java -jar dist/Apple_Finder.jar
```

**CSV**
```bash
java -jar dist/Apple_Finder.jar --csv tests/apples.csv
```

## Roadmap

### MVP scope 

- [x] HttpsRequest HTML data from the Apples from New York website and parses the data with jsoup 
- [x] Asks for user preferences in the terminal; handles exceptions 
- [x] Recommends the closest matching varieties based on parsed data 
- [x] Prints the selected variety’s name, taste, and web description, along with the source URL when available.

### Planned Features 

- [ ] Location-based arguments for user preference
- [ ] Best store prices for a variety 
- [ ] Image of apple variety in description
- [x] Support for CSV data type

## Demo

[Video](https://youtu.be/7ahkwLJQuWc)

## Author

Luke Li, [my GitHub](https://github.com/Luke-jcbts)
