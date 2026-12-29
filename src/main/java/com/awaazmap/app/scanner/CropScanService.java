
package com.awaazmap.app.scanner;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CropScanService {

    public String validateImage(MultipartFile image) {

        // Check whether image is empty
        if (image == null || image.isEmpty()) {
            return "Please upload a crop image.";
        }

        // Check image type
        if (image.getContentType() == null ||
                !image.getContentType().startsWith("image/")) {

            return "Invalid file. Please upload an image.";
        }

        return "Image uploaded successfully!";
    }
}
