package com.construction_site_inspection.model;

import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.text.TextPaint;

/**
 * Created by Yogesh Soni on 3/26/2018.
 */

public class TouchPoint {

    private int id;
    private PointF movingPoint = new PointF();
    private PointF singleTabPoint = new PointF();
    private Paint paint;
    private TextPaint textPaint;
    private Path path;
    private int shapeId;
    private int rotationAngle = -1;
    private String userText;

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setRotationAngle(int rotationAngle) {
        this.rotationAngle = rotationAngle;
    }

    public int getRotationAngle() {
        return rotationAngle;
    }

    public String getUserText() {
        return userText;
    }

    public void setUserText(String userText) {
        this.userText = userText;
    }

    public void setTextPaint(TextPaint textPaint) {
        this.textPaint = textPaint;
    }

    public TextPaint getTextPaint() {
        return textPaint;
    }

    public void setPath(Path path) {
        this.path = path;
    }

    public Path getPath() {
        return path;
    }

    public PointF getMovingPoint() {
        return movingPoint;
    }

    public void setMovingPoint(PointF movingPoint) {
        this.movingPoint = movingPoint;
    }

    public PointF getSingleTabPoint() {
        return singleTabPoint;
    }

    public void setSingleTabPoint(PointF singleTabPoint) {
        this.singleTabPoint = singleTabPoint;
    }

    public void setPaint(Paint paint) {
        this.paint = paint;
    }

    public Paint getPaint() {
        return paint;
    }

    public int getShapeId() {
        return shapeId;
    }

    public void setShapeId(int shapeId) {
        this.shapeId = shapeId;
    }
}
