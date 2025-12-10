package com.cloud_site_inspection.custom_view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.cloud_site_inspection.model.TouchPoint;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Created by Steve Job on 3/20/2018.
 */

public class CustomView extends View {


    //Current Touch Point
    PointF movingPoint;
    PointF singleTabPoint;
    RectF mSrcRectF;
    RectF mDestRectF;
    Matrix mMatrix;
    Paint mPaint;
    //Store Point in List
    List<TouchPoint> touchPoints = new ArrayList<>();
    Stack<TouchPoint> touchPointStack = new Stack<>();
    Stack<TouchPoint> getTouchPointStack = new Stack<>();
    private Context context;
    //Paint
    private Paint drawPaint;
    private Paint drawLinePaint;
    private Paint drawCirclePaint;
    private TextPaint drawTextPaint;
    private Paint drawFreePaint;
    private Paint arrowPaint;
    private Path path;
    private Bitmap imageBitmap;
    private TouchPoint touchPoint;
    //Canvas
    private Canvas canvas;


    //Current tool selection
    private int currentToolId = 6;
    private int strokeSize = 10;
    private int rotationValue = 0;

    //Default Color Red
    private int colorCode = Color.RED;

    //Set Text
    private String userText = "";

    private boolean rotationIsOn = false;

    public CustomView(Context context) {
        super(context);
        this.context = context;
        mPaint = new Paint();
        mMatrix = new Matrix();
        mSrcRectF = new RectF();
        mDestRectF = new RectF();
        init();
    }

    public CustomView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        mPaint = new Paint();
        mMatrix = new Matrix();
        mSrcRectF = new RectF();
        mDestRectF = new RectF();
        init();
    }

    public CustomView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mPaint = new Paint();
        mMatrix = new Matrix();
        mSrcRectF = new RectF();
        mDestRectF = new RectF();
        init();
    }

//    public CustomView(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
//        super(context, attrs, defStyleAttr, defStyleRes);
//        init();
//    }


    public void init() {

        drawPaint = new Paint();
        drawPaint.setColor(colorCode);
        drawPaint.setStrokeWidth(strokeSize);

        drawLinePaint = new Paint();
        drawLinePaint.setColor(colorCode);
        drawLinePaint.setStrokeWidth(strokeSize);

        //Circle
        drawCirclePaint = new Paint();
        drawCirclePaint.setStyle(Paint.Style.STROKE);
        drawCirclePaint.setColor(colorCode);
        drawCirclePaint.setAntiAlias(false);
        drawCirclePaint.setStrokeWidth(strokeSize);

        //Free Draw
        drawFreePaint = new Paint();
        drawFreePaint.setColor(colorCode);
        drawFreePaint.setAntiAlias(true);
        drawFreePaint.setStyle(Paint.Style.STROKE);
        drawFreePaint.setStrokeJoin(Paint.Join.ROUND);
        drawFreePaint.setStrokeCap(Paint.Cap.ROUND);
        drawFreePaint.setStrokeWidth(strokeSize);


        arrowPaint = new Paint();
        arrowPaint.setAntiAlias(true);
        arrowPaint.setColor(colorCode);
        //drawFreePaint.setStrokeWidth(10);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        try {
            this.canvas = canvas;
            if (imageBitmap != null) {
                Log.d("data", "custom view bitmap w h =" + imageBitmap.getWidth() + " " + imageBitmap.getHeight());
                // Setting size of Source Rect
                mSrcRectF.set(0, 0, imageBitmap.getWidth(), imageBitmap.getHeight());

                // Setting size of Destination Rect
                mDestRectF.set(0, 0, getWidth(), getHeight());

                // Scaling the bitmap to fit the PaintView
                mMatrix.setRectToRect(mSrcRectF, mDestRectF, Matrix.ScaleToFit.CENTER);

                // Drawing the bitmap in the canvas
                canvas.drawBitmap(imageBitmap, mMatrix, mPaint);
            }

            if (touchPointStack != null && !touchPointStack.isEmpty()) {
                int id = 1;
                for (TouchPoint point : touchPointStack) {
                    point.setId(id++);

                    switch (point.getShapeId()) {
                        case 1:

                            canvas.drawLine(point.getSingleTabPoint().x, point.getSingleTabPoint().y,
                                    point.getMovingPoint().x, point.getMovingPoint().y, point.getPaint());

                            break;
                        case 2:

                            RectF oval3 = new RectF(point.getSingleTabPoint().x, point.getSingleTabPoint().y,
                                    point.getMovingPoint().x, point.getMovingPoint().y);
                            canvas.drawOval(oval3, point.getPaint());

//                            canvas.drawCircle(point.getSingleTabPoint().x, point.getSingleTabPoint().y,
//                                    Math.abs(y),  point.getPaint());
                            break;

                        case 3:

                            StaticLayout mTextLayout = new StaticLayout(point.getUserText(), point.getTextPaint(), canvas.getWidth() / 2,
                                    Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, false);

                            canvas.save();
                            if (point.getId() == touchPointStack.size()) {
                                point.setRotationAngle(rotationValue);
                                canvas.rotate(point.getRotationAngle(), point.getMovingPoint().x, point.getMovingPoint().y);
                            } else {
                                canvas.rotate(point.getRotationAngle(), point.getMovingPoint().x, point.getMovingPoint().y);
                            }

                            // calculate x and y position where your text will be placed
                            float textX = point.getMovingPoint().x;
                            float textY = point.getMovingPoint().y;

                            canvas.translate(textX, textY);
                            mTextLayout.draw(canvas);
                            canvas.restore();

                            //canvas.drawText(userText, point.getMovingPoint().x, point.getMovingPoint().y, point.getPaint());
                            break;

                        case 4:


                            drawTriangle(canvas, point, point.getMovingPoint().x,
                                    point.getMovingPoint().y, 50);

                            break;
                        case 5:

                            canvas.drawRect(point.getSingleTabPoint().x, point.getSingleTabPoint().y,
                                    point.getMovingPoint().x, point.getMovingPoint().y, point.getPaint());
                            break;

                        case 6:
                            canvas.drawPath(point.getPath(), point.getPaint());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // invalidate();
    }

    //Draw Arrow
    private void drawTriangle(Canvas canvas, TouchPoint point, float x, float y, int width) {

        int halfWidth = width / 2;

        int deltaX = (int) (point.getMovingPoint().x - point.getSingleTabPoint().x);
        int deltaY = (int) (point.getMovingPoint().y - point.getSingleTabPoint().y);

        double rotation = -Math.atan2(deltaX, deltaY);
        rotation = Math.toDegrees(rotation) + 180;

        Path path = new Path();
        path.moveTo(x, y - halfWidth); // Top
        path.lineTo(x - halfWidth, y + halfWidth); // Bottom left
        path.lineTo(x + halfWidth, y + halfWidth); // Bottom right
        path.lineTo(x, y - halfWidth); // Back to Top
        path.close();
        canvas.save();
        canvas.rotate((int) rotation, x, y);
        canvas.drawPath(path, point.getPaint());
        canvas.restore();
        canvas.drawLine(point.getSingleTabPoint().x, point.getSingleTabPoint().y,
                point.getMovingPoint().x, point.getMovingPoint().y, point.getPaint());

    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        try {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:

                    //Free hand Tool
                    if (currentToolId == 6) {
                        path = new Path();
                        touchPoint = new TouchPoint();
                        touchPoint.setShapeId(currentToolId);
                        touchPoint.setSingleTabPoint(singleTabPoint);
                        touchPoint.setPaint(drawFreePaint);
                        touchPoint.setPath(path);
                        touchPoint.setMovingPoint(movingPoint);
                        touchPointStack.add(touchPoint);

                        path.moveTo(event.getX(), event.getY());
                        postInvalidate();
                    } else if (currentToolId != 3) {
                        //Add Touch Point in Stack
                        singleTabPoint = new PointF();
                        movingPoint = new PointF();

                        singleTabPoint.set(event.getX(), event.getY());
                        movingPoint.set(event.getX(), event.getY());

                        touchPoint = new TouchPoint();
                        touchPoint.setShapeId(currentToolId);
                        touchPoint.setSingleTabPoint(singleTabPoint);
                        touchPoint.setMovingPoint(movingPoint);
                        if (currentToolId == 1) {
                            touchPoint.setPaint(drawPaint);
                        }
                        if (currentToolId == 4) {

                            touchPoint.setPaint(drawPaint);
                        } else {
                            touchPoint.setPaint(drawCirclePaint);
                        }

                        touchPointStack.add(touchPoint);

                        //Text Tool
                    } else if (currentToolId == 3) {
                        singleTabPoint.set(event.getX(), event.getY());
                        movingPoint.set(event.getX(), event.getY());
                    }
                    //clear store Re-Undo point
                    getTouchPointStack.clear();
                    break;
                case MotionEvent.ACTION_MOVE:

                    if ((event.getX() > 50 || event.getX() < canvas.getWidth())
                            && (event.getY() > 100 || event.getY() < canvas.getHeight())) {

                        if (currentToolId == 6) {
                            path.lineTo(event.getX(), event.getY());
                            postInvalidate();

                        } else {
                            movingPoint.set(event.getX(), event.getY());
                        }
                    }
                    break;
                case MotionEvent.ACTION_UP:

                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        invalidate();
        return true;
    }

    //Undo
    public void undo() {
        if (touchPointStack.size() > 0) {
            getTouchPointStack.add(touchPointStack.pop());
            invalidate();
        }
    }

    //Redo
    public void redo() {
        if (touchPointStack.size() > -1) {
            if (getTouchPointStack.size() > 0) {
                touchPointStack.push(getTouchPointStack.pop());
                invalidate();
            }
        }
    }

    //Current Tool Selected
    public void setCurrentToolId(int toolId) {
        currentToolId = toolId;
        rotationValue = 0;
    }

    //Only Draw Text
    public void setUserText(String userText, String textSize) {

        if (TextUtils.isEmpty(textSize)) {
            textSize = "30";
        }

        int fontSize = Integer.parseInt(textSize);
        fontSize = fontSize * 3;
        this.userText = userText;

        //Add Touch Point in Stack
        singleTabPoint = new PointF();
        movingPoint = new PointF();

        singleTabPoint.set(getWidth() / 2, getHeight() / 2);
        movingPoint.set(getWidth() / 2, getHeight() / 2);

        touchPoint = new TouchPoint();
        touchPoint.setShapeId(currentToolId);
        touchPoint.setSingleTabPoint(singleTabPoint);
        touchPoint.setMovingPoint(movingPoint);

        //Text
        drawTextPaint = new TextPaint();
        drawTextPaint.setStyle(Paint.Style.FILL);
        drawTextPaint.setColor(colorCode);
        drawTextPaint.setTextSize(fontSize);

        touchPoint.setUserText(userText);
        touchPoint.setTextPaint(drawTextPaint);
        touchPointStack.add(touchPoint);

        currentToolId = 3;

        invalidate();
    }

    //Changed Color
    public void changeColor(int colorCode) {
        this.colorCode = colorCode;
        init();
        //currentToolId = -1;
    }

    //Draw Image on Canvas
    public void setImageBitmap(Bitmap imageBitmap) {
        try {
            this.imageBitmap = imageBitmap;
            invalidate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Clear All Drawing
    public void clearAllDrawItem() {
        touchPointStack.clear();
        getTouchPointStack.clear();
        touchPoints.clear();
    }

    //Set Draw Line Stroke
    public void setLineStrokeSize(int lineStrokeSize) {
        strokeSize = lineStrokeSize;
        init();
    }

    public void textRotation() {
        rotationValue += 30;
        if (rotationValue >= 360) {
            rotationValue = 30;
        }
        rotationIsOn = true;
        invalidate();
    }
}
