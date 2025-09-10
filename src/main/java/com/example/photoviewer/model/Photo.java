package com.example.photoviewer.model;

import com.drew.lang.GeoLocation;

import java.io.File;

public class Photo {
    private final File file;
    private final GeoLocation location;

    public Photo(File file, GeoLocation location) {
        this.file = file;
        this.location = location;
    }

    public File getFile() {
        return file;
    }

    public GeoLocation getLocation() {
        return location;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Photo photo = (Photo) o;
        return file.equals(photo.file);
    }

    @Override
    public int hashCode() {
        return file.hashCode();
    }
}
