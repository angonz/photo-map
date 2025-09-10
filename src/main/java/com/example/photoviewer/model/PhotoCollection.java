package com.example.photoviewer.model;

import java.util.ArrayList;
import java.util.List;

public class PhotoCollection {
    private List<PhotoMetadata> photos = new ArrayList<>();

    public List<PhotoMetadata> getPhotos() {
        return photos;
    }

    public void setPhotos(List<PhotoMetadata> photos) {
        this.photos = photos;
    }
}
