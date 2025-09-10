package com.example.photoviewer;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointRenderer;

import java.awt.*;
import java.awt.geom.Point2D;

/**
 * A custom waypoint renderer that draws waypoints as red circles.
 */
public class CustomWaypointRenderer implements WaypointRenderer<Waypoint> {

    @Override
    public void paintWaypoint(Graphics2D g, JXMapViewer map, Waypoint waypoint) {
        Point2D point = map.getTileFactory().geoToPixel(waypoint.getPosition(), map.getZoom());

        int pinWidth = 14;
        int pinHeight = 22;

        // The point on the map marks the bottom tip of the pin
        int pinX = (int) point.getX() - pinWidth / 2;
        int pinY = (int) point.getY() - pinHeight;

        // Create a teardrop shape
        java.awt.geom.GeneralPath teardrop = new java.awt.geom.GeneralPath();
        teardrop.moveTo(pinX + pinWidth / 2.0f, pinY + pinHeight); // Tip
        teardrop.quadTo(pinX, pinY + pinHeight / 2.0f, pinX, pinY + pinHeight / 4.0f); // Left curve
        teardrop.curveTo(pinX, pinY, pinX + pinWidth, pinY, pinX + pinWidth, pinY + pinHeight / 4.0f); // Top arc
        teardrop.quadTo(pinX + pinWidth, pinY + pinHeight / 2.0f, pinX + pinWidth / 2.0f, pinY + pinHeight); // Right curve
        teardrop.closePath();

        // Draw the pin with a semi-transparent red color
        g.setColor(new Color(255, 0, 0, 180));
        g.fill(teardrop);

        // Draw the black border
        g.setColor(Color.BLACK);
        g.draw(teardrop);

        // Draw a small white circle inside for a highlight effect
        g.setColor(Color.WHITE);
        g.fillOval(pinX + pinWidth / 2 - 3, pinY + 4, 6, 6);
    }
}
