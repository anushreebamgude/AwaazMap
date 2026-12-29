
package com.awaazmap.app.ai;

import ai.onnxruntime.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.util.*;

@Service
public class OnnxModelService {

    private OrtEnvironment environment;
    private OrtSession session;

    private static final int IMAGE_SIZE = 224;

    private static final String[] CLASS_NAMES = {
        "Pepper Bacterial Spot",
        "Pepper Healthy",
        "Potato Early Blight",
        "Potato Late Blight",
        "Potato Healthy",
        "Tomato Bacterial Spot",
        "Tomato Early Blight",
        "Tomato Late Blight",
        "Tomato Leaf Mold",
        "Tomato Septoria Leaf Spot",
        "Tomato Spider Mites",
        "Tomato Target Spot",
        "Tomato Yellow Leaf Curl Virus",
        "Tomato Mosaic Virus",
        "Tomato Healthy"
    };

    public OnnxModelService() {

        try {
            environment = OrtEnvironment.getEnvironment();

            OrtSession.SessionOptions options =
                    new OrtSession.SessionOptions();

            session = environment.createSession(
                    "models/model.onnx",
                    options
            );

            System.out.println("AI Model Loaded Successfully!");
            System.out.println("Input Names: " + session.getInputNames());
            System.out.println("Output Names: " + session.getOutputNames());
            System.out.println("Input Info: " + session.getInputInfo());
            System.out.println("Output Info: " + session.getOutputInfo());

        } catch (Exception e) {
            System.out.println("AI Model Loading Failed!");
            e.printStackTrace();
        }
    }

    public Map<String, Object> predict(MultipartFile imageFile)
            throws Exception {

        if (session == null) {
            throw new IllegalStateException("AI model is not loaded.");
        }

        BufferedImage originalImage;

        try (InputStream input = imageFile.getInputStream()) {
            originalImage = ImageIO.read(input);
        }

        if (originalImage == null) {
            throw new IllegalArgumentException("Invalid image file.");
        }

        // Resize image to 224 x 224
        BufferedImage resizedImage = new BufferedImage(
                IMAGE_SIZE,
                IMAGE_SIZE,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D graphics = resizedImage.createGraphics();

        graphics.drawImage(
                originalImage,
                0,
                0,
                IMAGE_SIZE,
                IMAGE_SIZE,
                null
        );

        graphics.dispose();

        // Convert image to normalized RGB tensor
        float[] inputData = new float[3 * IMAGE_SIZE * IMAGE_SIZE];

        float[] mean = {0.485f, 0.456f, 0.406f};
        float[] std = {0.229f, 0.224f, 0.225f};

        int pixelIndex = 0;

        for (int channel = 0; channel < 3; channel++) {

            for (int y = 0; y < IMAGE_SIZE; y++) {

                for (int x = 0; x < IMAGE_SIZE; x++) {

                    int rgb = resizedImage.getRGB(x, y);

                    int value;

                    if (channel == 0) {
                        value = (rgb >> 16) & 0xFF;
                    } else if (channel == 1) {
                        value = (rgb >> 8) & 0xFF;
                    } else {
                        value = rgb & 0xFF;
                    }

                    float normalized = (value / 255.0f - mean[channel])
                            / std[channel];

                    inputData[pixelIndex++] = normalized;
                }
            }
        }

        long[] shape = {1, 3, IMAGE_SIZE, IMAGE_SIZE};

        try (OnnxTensor tensor = OnnxTensor.createTensor(
                    environment,
                    FloatBuffer.wrap(inputData),
                    shape)) {

            Map<String, OnnxTensor> inputs = new HashMap<>();
            inputs.put("input", tensor);

            try (OrtSession.Result results = session.run(inputs)) {

                float[][] output = (float[][]) results
                        .get(0)
                        .getValue();

                float[] scores = output[0];

                int bestIndex = 0;

                for (int i = 1; i < scores.length; i++) {
                    if (scores[i] > scores[bestIndex]) {
                        bestIndex = i;
                    }
                }

                // Calculate softmax confidence
                double maxScore = scores[bestIndex];
                double sum = 0;

                for (float score : scores) {
                    sum += Math.exp(score - maxScore);
                }

                double confidence =
                        (1.0 / sum) * 100.0;

                Map<String, Object> response = new LinkedHashMap<>();

                response.put("status", "success");
                response.put("predictedClass", CLASS_NAMES[bestIndex]);
                response.put("confidence", Math.round(confidence * 100.0) / 100.0);

                return response;
            }
        }
    }
}
