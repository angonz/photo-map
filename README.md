# Photo Map

A simple Swing application that allows you to browse photos with geolocation data and view them on a map.

## Features
- **Photo Browser**: Add photos from your local drive and view them as thumbnails.
- **Interactive Map**: Photos with GPS metadata are displayed as waypoints on an interactive map.
- **Metadata Management**: Save photo locations and file paths to a YAML file and load them back later.
- **Progress Indicator**: A progress bar is shown when loading photos or metadata to keep the UI responsive.
- **Zoom and Pan**: The map can be zoomed and panned to explore photo locations.

## Requirements
- Java 11 or later
- Maven (for building)

## How to Run

### Using Maven
1. Navigate to the project directory:
   ```bash
   cd /Users/andres/CascadeProjects/windsurf-project/photo-map/
   ```
2. Run the application:
   ```bash
   mvn compile exec:java
   ```

### Building an Executable JAR
1. Build the project with Maven:
   ```bash
   mvn package
   ```
2. Run the generated JAR file:
   ```bash
   java -jar target/photo-map-1.0-SNAPSHOT.jar
   ```

## Usage
1.  **Add Photos**: Click on `File > Add Photos...` to select one or more image files (`.jpg`, `.jpeg`).
2.  **Save Metadata**: Click on `File > Save Metadata` or `Save Metadata As...` to save the photo data to a `.yml` file.
3.  **Load Metadata**: Click on `File > Load Metadata...` to load a previously saved `.yml` file.

## Supported Image Formats
- JPEG/JPG (for GPS metadata extraction)
