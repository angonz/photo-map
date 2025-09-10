package com.example.photoviewer;

import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.lang.GeoLocation;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.GpsDirectory;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.viewer.*;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCenter;
import org.jxmapviewer.input.CenterMapListener;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import com.example.photoviewer.model.Photo;
import com.example.photoviewer.model.PhotoMetadata;
import java.util.Set;

public class PhotoMapApp extends JFrame {

    private static final int THUMBNAIL_SIZE = 150;
    private JPanel thumbnailPanel;
    private JXMapViewer mapViewer;
    private List<Photo> photos = new ArrayList<>();
    private Set<Waypoint> waypoints = new HashSet<>();
    private WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<>();
    private File lastDirectory = null;
    private File metadataFile = null; // To track the current metadata file

    // A simple class to hold photo data

    public PhotoMapApp() {
        setTitle("Photo Map");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        initializeComponents();
        createMenuBar();

        setVisible(true);
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        // Main split pane (thumbnails vs. map/photo)
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);

        // --- Left panel for thumbnails ---
        thumbnailPanel = new JPanel();
        thumbnailPanel.setLayout(new BoxLayout(thumbnailPanel, BoxLayout.Y_AXIS));
        thumbnailPanel.setBackground(Color.LIGHT_GRAY);

        JScrollPane leftScrollPane = new JScrollPane(thumbnailPanel);
        leftScrollPane.setPreferredSize(new Dimension(220, 700));
        leftScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        leftScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // --- Right panel (map and photo) ---
        // --- Right panel (map) ---
        mapViewer = new JXMapViewer();
        TileFactoryInfo info = new OSMTileFactoryInfo();
        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        mapViewer.setTileFactory(tileFactory);
        mapViewer.setZoom(15);
        mapViewer.setAddressLocation(new GeoPosition(37.8, -122.4)); // Default to SF

        // Waypoint painter for pins
        waypointPainter.setRenderer(new CustomWaypointRenderer());
        waypointPainter.setWaypoints(waypoints);
        mapViewer.setOverlayPainter(waypointPainter);

        // Add mouse listeners for panning and zooming
        PanMouseInputListener panListener = new PanMouseInputListener(mapViewer);
        mapViewer.addMouseListener(panListener);
        mapViewer.addMouseMotionListener(panListener);
        mapViewer.addMouseListener(new CenterMapListener(mapViewer));
        mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCenter(mapViewer));

        // --- Map container with zoom controls ---
        JPanel mapContainer = new JPanel(new BorderLayout());

        // Zoom controls
        JPanel zoomControls = new JPanel();
        JButton zoomInButton = new JButton("+");
        JButton zoomOutButton = new JButton("-");
        zoomControls.add(zoomInButton);
        zoomControls.add(zoomOutButton);

        // Add listeners for zoom buttons
        zoomInButton.addActionListener(e -> mapViewer.setZoom(mapViewer.getZoom() - 1));
        zoomOutButton.addActionListener(e -> mapViewer.setZoom(mapViewer.getZoom() + 1));

        mapContainer.add(mapViewer, BorderLayout.CENTER);
        mapContainer.add(zoomControls, BorderLayout.SOUTH);

        mainSplitPane.setLeftComponent(leftScrollPane);
        mainSplitPane.setRightComponent(mapContainer);
        mainSplitPane.setDividerLocation(220);

        add(mainSplitPane, BorderLayout.CENTER);
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem openItem = new JMenuItem("Add Photos...");
        openItem.addActionListener(e -> openFileChooser());

        JMenuItem loadItem = new JMenuItem("Load Metadata...");
        loadItem.addActionListener(e -> loadMetadata());

        JMenuItem saveItem = new JMenuItem("Save Metadata");
        saveItem.addActionListener(e -> saveMetadata(false));

        JMenuItem saveAsItem = new JMenuItem("Save Metadata As...");
        saveAsItem.addActionListener(e -> saveMetadata(true));

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(openItem);
        fileMenu.addSeparator();
        fileMenu.add(loadItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    private void saveMetadata(boolean saveAs) {
        File selectedFile = metadataFile;
        if (saveAs || selectedFile == null) {
            JFileChooser fileChooser = new JFileChooser(lastDirectory);
            fileChooser.setDialogTitle("Save Metadata");
            fileChooser.setFileFilter(new FileNameExtensionFilter("YAML Files", "yml", "yaml"));
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                selectedFile = fileChooser.getSelectedFile();
                if (!selectedFile.getName().toLowerCase().endsWith(".yml") && !selectedFile.getName().toLowerCase().endsWith(".yaml")) {
                    selectedFile = new File(selectedFile.getParentFile(), selectedFile.getName() + ".yml");
                }
                metadataFile = selectedFile;
                lastDirectory = selectedFile.getParentFile();
            } else {
                return; // User cancelled
            }
        }

        try {
            PhotoPersistence.save(selectedFile, photos);
            JOptionPane.showMessageDialog(this, "Metadata saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving metadata: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadMetadata() {
        JFileChooser fileChooser = new JFileChooser(lastDirectory);
        fileChooser.setDialogTitle("Load Metadata");
        fileChooser.setFileFilter(new FileNameExtensionFilter("YAML Files", "yml", "yaml"));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            metadataFile = selectedFile;
            lastDirectory = selectedFile.getParentFile();

            JDialog progressDialog = createProgressDialog("Loading Metadata...");

            SwingWorker<List<File>, Void> worker = new SwingWorker<>() {
                @Override
                protected List<File> doInBackground() throws Exception {
                    clearPhotos();
                    List<PhotoMetadata> metadataList = PhotoPersistence.load(selectedFile);
                    List<File> filesToAdd = new ArrayList<>();
                    for (PhotoMetadata metadata : metadataList) {
                        File photoFile = new File(metadata.getFilePath());
                        if (photoFile.exists()) {
                            filesToAdd.add(photoFile);
                        }
                    }
                    return filesToAdd;
                }

                @Override
                protected void done() {
                    try {
                        List<File> filesToAdd = get();
                        if (!filesToAdd.isEmpty()) {
                            processFilesWithProgress(filesToAdd.toArray(new File[0]));
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(PhotoMapApp.this, "Error loading metadata: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    } finally {
                        progressDialog.dispose();
                    }
                }
            };

            worker.execute();
            progressDialog.setVisible(true);
        }
    }

    private void clearPhotos() {
        photos.clear();
        waypoints.clear();
        thumbnailPanel.removeAll();
        thumbnailPanel.revalidate();
        thumbnailPanel.repaint();
        mapViewer.repaint();
    }

    private void openFileChooser() {
        JFileChooser fileChooser = new JFileChooser(lastDirectory);
        fileChooser.setMultiSelectionEnabled(true);
        fileChooser.setFileFilter(new FileNameExtensionFilter("Image Files", "jpg", "jpeg"));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            lastDirectory = fileChooser.getCurrentDirectory(); // Remember the last directory
            File[] selectedFiles = fileChooser.getSelectedFiles();
            if (selectedFiles.length > 0) {
                processFilesWithProgress(selectedFiles);
            }
        }
    }

    private void addImage(File imageFile) {
        if (!imageFile.exists()) return;

        // Check for duplicates before adding
        if (photos.stream().anyMatch(p -> p.getFile().equals(imageFile))) {
            return; // Don't add duplicates
        }

        GeoLocation location = extractGpsLocation(imageFile);
        Photo photo = new Photo(imageFile, location);
        photos.add(photo);

        if (location != null) {
            waypoints.add(new DefaultWaypoint(new GeoPosition(location.getLatitude(), location.getLongitude())));
            waypointPainter.setWaypoints(waypoints); // Re-set the waypoints to trigger a repaint
            mapViewer.repaint();
        }

        createAndAddThumbnail(photo);
    }

    private GeoLocation extractGpsLocation(File imageFile) {
        try {
            Metadata metadata = ImageMetadataReader.readMetadata(imageFile);
            GpsDirectory gpsDirectory = metadata.getFirstDirectoryOfType(GpsDirectory.class);
            if (gpsDirectory != null && gpsDirectory.getGeoLocation() != null) {
                return gpsDirectory.getGeoLocation();
            }
        } catch (ImageProcessingException | IOException e) {
            System.err.println("Error reading metadata: " + e.getMessage());
        }
        return null;
    }

    private void createAndAddThumbnail(Photo photo) {
        try {
            BufferedImage originalImage = ImageIO.read(photo.getFile());
            if (originalImage == null) return;

            Image thumbnailImage = originalImage.getScaledInstance(THUMBNAIL_SIZE, -1, Image.SCALE_SMOOTH);
            JLabel thumbnailLabel = new JLabel(new ImageIcon(thumbnailImage));
            thumbnailLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            thumbnailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            thumbnailLabel.setToolTipText(photo.getFile().getName());

            final int photoIndex = photos.indexOf(photo);
            thumbnailLabel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    showMainImage(photoIndex);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    thumbnailLabel.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    thumbnailLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
                }
            });

            thumbnailPanel.add(Box.createVerticalStrut(5));
            thumbnailPanel.add(thumbnailLabel);
            thumbnailPanel.revalidate();
            thumbnailPanel.repaint();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading thumbnail: " + photo.getFile().getName(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showMainImage(int index) {
        if (index < 0 || index >= photos.size()) return;

        Photo photo = photos.get(index);

        if (photo.getLocation() != null) {
            mapViewer.setAddressLocation(new GeoPosition(photo.getLocation().getLatitude(), photo.getLocation().getLongitude()));
            mapViewer.setZoom(3); // Zoom a bit closer on a single pin
        }
    }


    private void zoomToFitAllWaypoints() {
        if (waypoints.size() < 2) {
            return; // No need to zoom for 0 or 1 waypoints
        }

        Set<GeoPosition> positions = new HashSet<>();
        for (Waypoint w : waypoints) {
            positions.add(w.getPosition());
        }

        mapViewer.zoomToBestFit(positions, 0.9);
    }

    private void processFilesWithProgress(File[] files) {
        JDialog progressDialog = createProgressDialog("Adding Photos...");
        JProgressBar progressBar = (JProgressBar) progressDialog.getContentPane().getComponent(0);
        progressBar.setMaximum(files.length);

        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            private int progress = 0;

            @Override
            protected Void doInBackground() {
                for (File file : files) {
                    addImage(file);
                    publish(++progress);
                }
                return null;
            }

            @Override
            protected void process(List<Integer> chunks) {
                progressBar.setValue(chunks.get(chunks.size() - 1));
            }

            @Override
            protected void done() {
                progressDialog.dispose();
                zoomToFitAllWaypoints();
            }
        };

        worker.execute();
        progressDialog.setVisible(true);
    }

    private JDialog createProgressDialog(String title) {
        JDialog dialog = new JDialog(this, title, true);
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(false);
        progressBar.setStringPainted(true);
        dialog.add(BorderLayout.CENTER, progressBar);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setSize(300, 75);
        dialog.setLocationRelativeTo(this);
        return dialog;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PhotoMapApp::new);
    }
}
