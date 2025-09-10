package com.example.photoviewer;

import com.example.photoviewer.model.Photo;
import com.example.photoviewer.model.PhotoCollection;
import com.example.photoviewer.model.PhotoMetadata;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PhotoPersistence {

    private static final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());

    public static void save(File file, List<Photo> photos) throws IOException {
        PhotoCollection collection = new PhotoCollection();
        List<PhotoMetadata> metadataList = new ArrayList<>();
        for (Photo photo : photos) {
            if (photo.getLocation() != null) {
                metadataList.add(new PhotoMetadata(
                        photo.getFile().getAbsolutePath(),
                        photo.getLocation().getLatitude(),
                        photo.getLocation().getLongitude()
                ));
            }
        }
        collection.setPhotos(metadataList);
        mapper.writeValue(file, collection);
    }

    public static List<PhotoMetadata> load(File file) throws IOException {
        if (!file.exists()) {
            return new ArrayList<>();
        }
        PhotoCollection collection = mapper.readValue(file, PhotoCollection.class);
        return collection.getPhotos();
    }
}
