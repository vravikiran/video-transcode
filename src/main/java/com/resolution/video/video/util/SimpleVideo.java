package com.resolution.video.video.util;

import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.javacv.FFmpegFrameRecorder;
import org.bytedeco.javacv.Java2DFrameConverter;

import java.awt.*;
import java.awt.image.BufferedImage;

public class SimpleVideo {
    public static void main(String[] args) {
        String outputFile = "simple_video.mp4";
        int width = 1920;
        int height = 1080;
        int fps = 30;
        int durationSec = 10;

        FFmpegFrameRecorder recorder = new FFmpegFrameRecorder(outputFile, width, height);
        recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);
        recorder.setFormat("mp4");
        recorder.setFrameRate(fps);

        Java2DFrameConverter converter = new Java2DFrameConverter();

        try {
            recorder.start();

            for (int i = 0; i < fps * durationSec; i++) {
                // Create a solid color frame
                BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_3BYTE_BGR);
                Graphics2D g = image.createGraphics();
                g.setColor(new Color(50, 100, 200)); // background color
                g.fillRect(0, 0, width, height);

                // Optional: Add text
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 100));
                g.drawString("Sample Video", 100, 200);
                g.dispose();

                recorder.record(converter.convert(image));
            }

            recorder.stop();
            recorder.release();
            System.out.println("Video created: " + outputFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
