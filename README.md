# Project AppleFinder

A Java program that generates a description of the recommended apple variety in the terminal 
based on user preferences and data pulled from a local CSV or online HTML source. 

## The Problem

Apple varieties have different sweetness, tartness, and textures, so looking up details can be time-consuming. 
I wanted to develop a program that recommends varieties based on a person’s taste preferences, including a 
description that contains information about its taste and other interesting facts.

## How It Works

A paragraph or a few bullets explaining what the software does at a
high level. If you have a diagram, embed it here:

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
- Reads local CSV files with Apache Commons CSV
- Asks for user preferences in the terminal; handles exceptions 
- Recommends the closest matching varieties based on parsed data 
- Displays the variety’s name, taste, and description, along with its source URL when available

### Planned Features 

- [ ] Location-based arguments for user preference
- [ ] Best store prices for a variety 
- [ ] Image of apple variety in description
- [x] Support for CSV data type

## Author

Luke Li, [my GitHub](https://github.com/Luke-jcbts)
