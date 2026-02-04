package rubikcubesolver;

import org.opencv.core.Mat;
import org.opencv.core.Core;
import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;
import org.opencv.videoio.VideoCapture;
import org.opencv.highgui.HighGui;

public class CubeScanner {

    // 6 faces, 9 stickers
    private static final char[][] cubeFaces = new char[6][9];
    private static final String[] FACE_NAMES = { "U", "R", "F", "D", "L", "B" };

    static {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
    }

    public static char[] scanCubeInteractive() {

        VideoCapture cap = new VideoCapture(1);
        if (!cap.isOpened()) {
            System.out.println("Cannot open camera");
            return null;
        }

        Mat frame = new Mat();
        int currentFace = 0;

        System.out.println("Align the " + FACE_NAMES[currentFace] +
                " face in the grid and press 'c' to capture. Press 'q' to quit.");

        while (true) {

            if (!cap.read(frame) || frame.empty()) {
                System.out.println("No frame from camera");
                break;
            }

            double alpha = 1.3;
            double beta  = 20;
            frame.convertTo(frame, -1, alpha, beta);

            int rows = frame.rows();
            int cols = frame.cols();

            int size = Math.min(rows, cols) / 2;
            int x0 = (cols - size) / 2;
            int y0 = (rows - size) / 2;
            int cell = size / 3;

            Mat hsvFrame = new Mat();
            Imgproc.cvtColor(frame, hsvFrame, Imgproc.COLOR_BGR2HSV);

            drawLiveColorPreview(frame, hsvFrame, x0, y0, cell);

            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    int x = x0 + j * cell;
                    int y = y0 + i * cell;
                    Imgproc.rectangle(
                            frame,
                            new Point(x, y),
                            new Point(x + cell, y + cell),
                            new Scalar(0, 255, 0),
                            2
                    );
                }
            }

            Imgproc.putText(
                    frame,
                    "Face: " + FACE_NAMES[currentFace] +
                            " | 'c' capture, 'q' quit",
                    new Point(10, 30),
                    Imgproc.FONT_HERSHEY_SIMPLEX,
                    0.7,
                    new Scalar(255, 255, 255),
                    2
            );

            HighGui.imshow("Rubik Cube Scanner", frame);
            int key = HighGui.waitKey(30);

            if (key == 'q' || key == 'Q' || key == 27) {  // ESC or q
                cap.release();
                HighGui.destroyAllWindows();
                return null;
            }

            if (key == 'c' || key == 'C') {
                captureFaceColors(hsvFrame, currentFace, x0, y0, cell);

                System.out.println("Captured face " + FACE_NAMES[currentFace] + ": "
                        + new String(cubeFaces[currentFace]));

                currentFace++;

                if (currentFace >= 6) {
                    System.out.println("All 6 faces captured!");
                    break;
                } else {
                    System.out.println("Now align the " + FACE_NAMES[currentFace] +
                            " face and press 'c'.");
                }
            }
        }

        cap.release();
        HighGui.destroyAllWindows();

        System.out.println("\nFinal cube configuration:");
        for (int f = 0; f < 6; f++) {
            System.out.println(FACE_NAMES[f] + ": " + new String(cubeFaces[f]));
        }

        return flattenCube();
    }

    private static void drawLiveColorPreview(Mat bgrFrame, Mat hsvFrame,
                                             int x0, int y0, int cellSize) {

        int margin = cellSize / 4;
        int w = cellSize - 2 * margin;
        int h = cellSize - 2 * margin;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {

                int cx = x0 + j * cellSize + margin;
                int cy = y0 + i * cellSize + margin;

                org.opencv.core.Rect roiRect = new org.opencv.core.Rect(cx, cy, w, h);
                Mat roi = new Mat(hsvFrame, roiRect);

                Scalar meanColor = Core.mean(roi);
                double hVal = meanColor.val[0];
                double sVal = meanColor.val[1];
                double vVal = meanColor.val[2];

                char stickerColor = classifySticker(hVal, sVal, vVal);

                Point center = new Point(cx + w / 2.0, cy + h / 2.0);

                Scalar drawColor = colorToBGR(stickerColor);

                Imgproc.circle(bgrFrame, center, cellSize / 6, drawColor, -1);

                Imgproc.putText(
                        bgrFrame,
                        String.valueOf(stickerColor),
                        new Point(center.x - 8, center.y + 8),
                        Imgproc.FONT_HERSHEY_SIMPLEX,
                        0.7,
                        new Scalar(255, 255, 255),
                        2
                );
            }
        }
    }

    private static Scalar colorToBGR(char c) {
        switch (c) {
            case 'W': return new Scalar(255, 255, 255);
            case 'Y': return new Scalar(0, 255, 255);
            case 'R': return new Scalar(0, 0, 255);
            case 'O': return new Scalar(0, 128, 255);
            case 'G': return new Scalar(0, 255, 0);
            case 'B': return new Scalar(255, 0, 0);
            default:  return new Scalar(200, 200, 200);
        }
    }

    private static void captureFaceColors(Mat hsvFrame, int faceIndex,
                                          int x0, int y0, int cellSize) {

        int margin = cellSize / 4;
        int idx = 0;
        int w = cellSize - 2 * margin;
        int h = cellSize - 2 * margin;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {

                int cx = x0 + j * cellSize + margin;
                int cy = y0 + i * cellSize + margin;

                org.opencv.core.Rect roiRect = new org.opencv.core.Rect(cx, cy, w, h);
                Mat roi = new Mat(hsvFrame, roiRect);

                Scalar meanColor = Core.mean(roi);
                double hVal = meanColor.val[0];
                double sVal = meanColor.val[1];
                double vVal = meanColor.val[2];

                char stickerColor = classifySticker(hVal, sVal, vVal);
                cubeFaces[faceIndex][idx++] = stickerColor;
            }
        }
    }

    private static char classifySticker(double h, double s, double v) {

        if (v > 210 && s < 40) {
            return 'W';
        }

        if (s < 35) {
            return (v > 160) ? 'W' : 'Y';
        }

        if (h > 8 && h <= 25) {
            return 'O';
        }

        if (((h >= 0 && h <= 8) || (h >= 170 && h <= 179)) && s > 70) {
            if (!(v > 230 && s < 80)) {
                return 'R';
            }
        }

        if (h > 25 && h <= 45) {
            return 'Y';
        }

        if (h > 45 && h <= 95) {
            return 'G';
        }

        if (h > 95 && h <= 140) {
            return 'B';
        }
//fallbacks
        if (v < 120 && s > 80) {
            if (h < 30) return 'R';
            else return 'B';
        }

        if (v > 180 && s < 80) {
            return 'Y';
        }

        return 'O';
    }


    public static char[] flattenCube() {
        char[] result = new char[54];
        int idx = 0;

        for (int face = 0; face < 6; face++) {
            for (int i = 0; i < 9; i++) {
                result[idx++] = cubeFaces[face][i];
            }
        }

        return result;
    }

    public static void main(String[] args) {
        scanCubeInteractive();
    }
}
