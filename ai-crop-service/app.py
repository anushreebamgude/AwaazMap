
from flask import Flask, request, jsonify

app = Flask(__name__)

# Home route
@app.route("/", methods=["GET"])
def home():
    return "AwaazMap AI Crop Service is running!"


# Health check
@app.route("/health", methods=["GET"])
def health():
    return jsonify({
        "status": "success",
        "message": "AI Crop Service is ready!"
    })


# Crop image upload API
@app.route("/api/crop-scanner/upload", methods=["POST"])
def upload_crop_image():

    # Check whether image was received
    if "image" not in request.files:
        return jsonify({
            "status": "error",
            "message": "No image received."
        }), 400

    image = request.files["image"]

    # Check whether file is empty
    if image.filename == "":
        return jsonify({
            "status": "error",
            "message": "Please select an image."
        }), 400

    # Validate image type
    if not image.content_type or not image.content_type.startswith("image/"):
        return jsonify({
            "status": "error",
            "message": "Please upload a valid image."
        }), 400

    return jsonify({
        "status": "success",
        "message": "Crop image received successfully!",
        "filename": image.filename
    })


if __name__ == "__main__":
    app.run(host="127.0.0.1", port=5000, debug=True)
