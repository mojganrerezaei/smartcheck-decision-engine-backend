import sys
import os
import torch
import torch.nn as nn
from PIL import Image
import torchvision.transforms as transforms

# Define the exact same architecture utilized during the training phase
class FlexibleFNN(nn.Module):
    def __init__(self, input_dim=784, hidden_dim=64, output_dim=10):
        super(FlexibleFNN, self).__init__()
        self.hidden_layer = nn.Linear(input_dim, hidden_dim)
        self.relu = nn.ReLU()
        self.output_layer = nn.Linear(hidden_dim, output_dim)
        self.softmax = nn.Softmax(dim=1)

    def forward(self, x):
        out = self.hidden_layer(x)
        out = self.relu(out)
        logits = self.output_layer(out)
        return self.softmax(logits)

def predict_image(image_path, model_path):
    """
    Loads the image, flattens it to a 784 vector, runs inference via the
    calibrated model, and outputs the digit along with its confidence.
    """
    # 1. Instantiate and load the calibrated weights matrix
    model = FlexibleFNN(hidden_dim=64)
    model.load_state_dict(torch.load(model_path, map_location=torch.device('cpu')))
    model.eval()

    # 2. Process the custom image to match QMNIST input specs (Grayscale, 28x28)
    img = Image.open(image_path).convert('L').resize((28, 28))

    # Transform pipeline: Convert to tensor, flatten to 784, normalize range to [0,1]
    transform_pipeline = transforms.Compose([
        transforms.ToTensor(),
        transforms.Lambda(lambda x: torch.flatten(x).unsqueeze(0))
    ])

    img_tensor = transform_pipeline(img)

    # 3. Execute inference forward pass
    with torch.no_grad():
        probs = model(img_tensor)
        confidence, predicted = torch.max(probs, dim=1)

    # Print clean tokenized results for Spring Boot process reader to parse
    print(f"DIGIT:{predicted.item()};CONFIDENCE:{confidence.item():.4f}")

if __name__ == '__main__':
    # Spring Boot passes the target image path as a command-line argument
    if len(sys.argv) < 2:
        print("ERROR: Missing target image path argument.")
        sys.exit(1)

    target_img = sys.argv[1]

    # Path to your calibrated weights saved from the ML project folder
    # Adjust this path to point exactly to your saved 'best_baseline_model.pt' file
    model_weights = "C:/Users/Poone/Desktop/machinelearning/qmnist_confidence_calibration/best_baseline_model.pt"
    predict_image(target_img, model_weights)