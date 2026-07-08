package com.docsuite.app.ui.pdf.viewer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.docsuite.app.domain.model.Annotation
import com.docsuite.app.domain.model.AnnotationType

/**
 * Custom View overlay for rendering and drawing annotations on top of a PDF page.
 *
 * Annotations are stored using normalized coordinates (0.0–1.0) relative to page
 * dimensions, so they scale correctly across different screen sizes and zoom levels.
 *
 * Supports rendering:
 * - Highlight, underline, and strikethrough (rectangular overlays)
 * - Freehand drawings (path data)
 * - Text notes (icon markers with tap-to-expand)
 */
class AnnotationOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Current annotations to render
    private var annotations: List<Annotation> = emptyList()

    // Drawing state
    private var isDrawingMode = false
    private var currentDrawColor = "#FF0000"
    private var currentStrokeWidth = 4f
    private val currentPath = Path()
    private val pathPoints = mutableListOf<Pair<Float, Float>>()

    // Paints
    private val highlightPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val strokePaint = Paint().apply {
        style = Paint.Style.STROKE
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val notePaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    // Callback for when a new freehand annotation is completed
    var onAnnotationDrawn: ((List<Pair<Float, Float>>, String, Float) -> Unit)? = null

    fun setAnnotations(annotations: List<Annotation>) {
        this.annotations = annotations
        invalidate()
    }

    fun setDrawingMode(enabled: Boolean) {
        isDrawingMode = enabled
        invalidate()
    }

    fun setDrawColor(color: String) {
        currentDrawColor = color
    }

    fun setDrawStrokeWidth(width: Float) {
        currentStrokeWidth = width
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        if (w == 0f || h == 0f) return

        for (annotation in annotations) {
            when (annotation.type) {
                AnnotationType.HIGHLIGHT -> drawHighlight(canvas, annotation, w, h)
                AnnotationType.UNDERLINE -> drawUnderline(canvas, annotation, w, h)
                AnnotationType.STRIKETHROUGH -> drawStrikethrough(canvas, annotation, w, h)
                AnnotationType.FREEHAND, AnnotationType.SIGNATURE -> drawFreehand(canvas, annotation, w, h)
                AnnotationType.TEXT_NOTE -> drawNoteMarker(canvas, annotation, w, h)
                else -> { /* STAMP, IMAGE handled separately */ }
            }
        }

        // Draw current in-progress path
        if (isDrawingMode && pathPoints.isNotEmpty()) {
            strokePaint.color = Color.parseColor(currentDrawColor)
            strokePaint.strokeWidth = currentStrokeWidth * resources.displayMetrics.density
            strokePaint.alpha = 200
            canvas.drawPath(currentPath, strokePaint)
        }
    }

    private fun drawHighlight(canvas: Canvas, ann: Annotation, w: Float, h: Float) {
        highlightPaint.color = Color.parseColor(ann.color)
        highlightPaint.alpha = (ann.opacity * 255).toInt()
        val rect = RectF(ann.x * w, ann.y * h, (ann.x + ann.width) * w, (ann.y + ann.height) * h)
        canvas.drawRect(rect, highlightPaint)
    }

    private fun drawUnderline(canvas: Canvas, ann: Annotation, w: Float, h: Float) {
        strokePaint.color = Color.parseColor(ann.color)
        strokePaint.strokeWidth = 2f * resources.displayMetrics.density
        strokePaint.alpha = 255
        val y = (ann.y + ann.height) * h
        canvas.drawLine(ann.x * w, y, (ann.x + ann.width) * w, y, strokePaint)
    }

    private fun drawStrikethrough(canvas: Canvas, ann: Annotation, w: Float, h: Float) {
        strokePaint.color = Color.parseColor(ann.color)
        strokePaint.strokeWidth = 2f * resources.displayMetrics.density
        strokePaint.alpha = 255
        val y = (ann.y + ann.height / 2) * h
        canvas.drawLine(ann.x * w, y, (ann.x + ann.width) * w, y, strokePaint)
    }

    private fun drawFreehand(canvas: Canvas, ann: Annotation, w: Float, h: Float) {
        val pathData = ann.pathData ?: return
        strokePaint.color = Color.parseColor(ann.color)
        strokePaint.strokeWidth = ann.strokeWidth * resources.displayMetrics.density
        strokePaint.alpha = (ann.opacity * 255).toInt()

        val path = Path()
        val segments = pathData.split("|")
        for (segment in segments) {
            val parts = segment.split(":")
            if (parts.size != 2) continue
            val cmd = parts[0]
            val coords = parts[1].split(",").mapNotNull { it.toFloatOrNull() }
            when (cmd) {
                "moveTo" -> if (coords.size >= 2) path.moveTo(coords[0] * w, coords[1] * h)
                "lineTo" -> if (coords.size >= 2) path.lineTo(coords[0] * w, coords[1] * h)
                "quadTo" -> if (coords.size >= 4) path.quadTo(
                    coords[0] * w, coords[1] * h,
                    coords[2] * w, coords[3] * h
                )
            }
        }
        canvas.drawPath(path, strokePaint)
    }

    private fun drawNoteMarker(canvas: Canvas, ann: Annotation, w: Float, h: Float) {
        notePaint.color = Color.parseColor(ann.color)
        notePaint.alpha = 220
        val cx = ann.x * w
        val cy = ann.y * h
        val radius = 12f * resources.displayMetrics.density
        canvas.drawCircle(cx, cy, radius, notePaint)

        // Draw "N" letter inside
        notePaint.color = Color.WHITE
        notePaint.textSize = 14f * resources.displayMetrics.density
        notePaint.textAlign = Paint.Align.CENTER
        canvas.drawText("N", cx, cy + 5f * resources.displayMetrics.density, notePaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isDrawingMode) return false

        val nx = event.x / width  // normalized
        val ny = event.y / height

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                currentPath.reset()
                pathPoints.clear()
                currentPath.moveTo(event.x, event.y)
                pathPoints.add(nx to ny)
                invalidate()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                currentPath.lineTo(event.x, event.y)
                pathPoints.add(nx to ny)
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (pathPoints.size > 1) {
                    onAnnotationDrawn?.invoke(
                        pathPoints.toList(),
                        currentDrawColor,
                        currentStrokeWidth
                    )
                }
                currentPath.reset()
                pathPoints.clear()
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
