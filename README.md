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

Open a terminal in the AppleFinder folder and check that it contains src/ and lib/ with ```ls -la ```. Type in bash

```bash
java -cp "lib/*" src/Main.java
```

This runs the program with the online HTML data. You cannot run the HTML data if you  do not have internet connection. To run it with a local CSV file, use the ```apples.csv``` data in the project folder

```csv
name,taste,description
Gala,MILDLY_SWEET,"Crisp, with a mild sweetness."
Granny Smith,VERY_TART,Sharp and tart.
Golden Delicious,MILDLY_SWEET,A mellow yellow apple with a gentle sweetness.
Red Delicious,MILDLY_SWEET,A deep red apple with a mild flavor and little tang.
Bramley,VERY_TART,"A sharp cooking apple that softens into a tangy sauce."
Paula Red,VERY_TART,An early-season apple with a tart bite.
Honeycrisp,BALANCED,"A juicy apple with a crunch and a mix of sweetness and tang."
Empire,BALANCED,A firm apple with a sweet first bite and a tart finish.
Jonagold,BALANCED,A touch of acidity balances its honeyed flavor.
Fuji,VERY_SWEET,"Dense, crisp flesh with a pronounced sweetness."
Ambrosia,VERY_SWEET,A sweet apple with a honey-like flavor and little acidity.
SnapDragon,VERY_SWEET,A crunchy apple with a sweet flavor and a hint of spice.
```

and run:

```bash
java -cp "lib/*" src/Main.java --csv apples.csv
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
java -jar Apple_Finder.jar
```

**CSV**
```bash
java -jar Apple_Finder.jar --csv apples.csv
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
