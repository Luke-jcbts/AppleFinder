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

![System diagram](docs/AppleFinder.pdf)

## Tech Stack

- **Language:** Java 
- **Libraries:** jsoup, Apache Commons CSV
- **External tools:** IntelliJ
- **Sources:** Apples from New York; the user may use other properly formatted CSV sources
- HTML data is accessed through Java’s HttpClient class 
- The parsed HTML or CSV data will be stored in memory during each run 

## Setup

Step-by-step: how does someone who just cloned your repo get it
running?

```bash
git clone https://github.com/you/your-project
cd your-project
./install.sh   # or whatever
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
