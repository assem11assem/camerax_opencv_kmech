package com.momomomo111.camerax_opencv.util

import android.graphics.Bitmap
import com.momomomo111.camerax_opencv.data.Params
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.core.Point
import org.opencv.core.Scalar
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

object ImageProcessorUtil {
    fun processBitmap(bitmap: Bitmap, params: Params): Bitmap {
        val mat = Mat()
        Utils.bitmapToMat(bitmap, mat)
        
        val matMask = Mat(mat.rows(), mat.cols(), 0)
        val matTemp = Mat(mat.rows(), mat.cols(), mat.type())
        val matOutput = Mat(mat.rows(), mat.cols(), mat.type())

        when (params) {
            is Params.GaussianBlurParams -> {
                Imgproc.GaussianBlur(
                    mat,
                    matOutput,
                    Size(params.kSize, params.kSize),
                    params.sigmaX,
                    params.sigmaY
                )
            }
            is Params.ThresholdParams -> {
                Imgproc.cvtColor(mat, mat, Imgproc.COLOR_RGB2GRAY)
                Imgproc.threshold(
                    mat,
                    matOutput,
                    params.thresh,
                    params.maxVal,
                    0
                )
            }
            is Params.CannyParams -> {
                Imgproc.cvtColor(mat, mat, Imgproc.COLOR_RGB2GRAY)
                Imgproc.Canny(
                    mat,
                    matOutput,
                    params.threshold1,
                    params.threshold2
                )
            }
            is Params.GrayScaleParams -> {
                Imgproc.cvtColor(mat, matOutput, Imgproc.COLOR_RGB2GRAY)
            }
            is Params.RgbExtractionParams -> {
                val sMin = Scalar(params.lowerR, params.lowerG, params.lowerB)
                val sMax = Scalar(params.upperR, params.upperG, params.upperB)
                Core.inRange(mat, sMin, sMax, matMask)
                Core.bitwise_and(mat, mat, matOutput, matMask)
            }
            is Params.HsvExtractionParams -> {
                val sMin = Scalar(params.lowerH, params.lowerS, params.lowerV)
                val sMax = Scalar(params.upperH, params.upperS, params.upperV)
                Imgproc.cvtColor(mat, mat, Imgproc.COLOR_RGB2HSV)
                Core.inRange(mat, sMin, sMax, matMask)
                Core.bitwise_and(mat, mat, matTemp, matMask)
                Imgproc.cvtColor(matTemp, matOutput, Imgproc.COLOR_HSV2RGB)
            }
            is Params.ErodeParams -> {
                Imgproc.erode(
                    mat,
                    matOutput,
                    Mat(params.kSize, params.kSize, 0),
                    Point(-1.0, -1.0),
                    params.iterations
                )
            }
            is Params.DilateParams -> {
                Imgproc.dilate(
                    mat,
                    matOutput,
                    Mat(params.kSize, params.kSize, 0),
                    Point(-1.0, -1.0),
                    params.iterations
                )
            }
        }
        
        val outputBitmap = Bitmap.createBitmap(matOutput.cols(), matOutput.rows(), Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(matOutput, outputBitmap)
        
        mat.release()
        matMask.release()
        matTemp.release()
        matOutput.release()
        
        return outputBitmap
    }
}
