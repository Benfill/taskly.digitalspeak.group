#!/bin/bash

IMAGE_NAME="taskly-client"
CONTAINER_NAME="taskly-client-container"
PORT_MAPPING="3000:3000"

# Function to display usage
usage() {
  echo "Usage: $0 [OPTION]"
  echo "Manage your Next.js Docker image and container."
  echo ""
  echo "Options:"
  echo "  -b, --build       Build the Docker image."
  echo "  -r, --run         Run the Docker container."
  echo "  -d, --delete      Delete the Docker image and stop/remove container if running."
  echo "  -h, --help        Display this help message."
  exit 1
}

# Function to build the image
build_image() {
  echo "---"
  echo "Building Docker image: $IMAGE_NAME"
  echo "---"
  docker build -t "$IMAGE_NAME" .
  if [ $? -eq 0 ]; then
    echo "---"
    echo "Image '$IMAGE_NAME' built successfully."
    echo "---"
  else
    echo "---"
    echo "Failed to build image '$IMAGE_NAME'."
    echo "---"
    exit 1
  fi
}

# Function to run the container
run_container() {
  echo "---"
  echo "Checking for existing container..."
  # Stop and remove existing container if it's running or exists
  if docker ps -a --format '{{.Names}}' | grep -q "$CONTAINER_NAME"; then
    echo "---"
    echo "Stopping and removing existing container: $CONTAINER_NAME"
    docker stop "$CONTAINER_NAME" > /dev/null 2>&1
    docker rm "$CONTAINER_NAME" > /dev/null 2>&1
    echo "---"
  fi

  echo "Running Docker container: $CONTAINER_NAME on port $PORT_MAPPING"
  echo "---"
  docker run -d --name "$CONTAINER_NAME" -p "$PORT_MAPPING" "$IMAGE_NAME"
  if [ $? -eq 0 ]; then
    echo "Container '$CONTAINER_NAME' is running. Access it at http://localhost:3000"
    echo "---"
  else
    echo "Failed to run container '$CONTAINER_NAME'."
    echo "---"
    exit 1
  fi
}

# Function to delete the image and container
delete_image() {
  echo "---"
  echo "Attempting to stop and remove container: $CONTAINER_NAME"
  # Stop and remove the container if it's running or exists
  if docker ps -a --format '{{.Names}}' | grep -q "$CONTAINER_NAME"; then
    docker stop "$CONTAINER_NAME"
    docker rm "$CONTAINER_NAME"
    echo "Container '$CONTAINER_NAME' stopped and removed."
    echo "---"
  else
    echo "Container '$CONTAINER_NAME' not found or not running."
    echo "---"
  fi

  echo "Attempting to delete Docker image: $IMAGE_NAME"
  # Delete the image
  if docker images --format '{{.Repository}}' | grep -q "$IMAGE_NAME"; then
    docker rmi "$IMAGE_NAME"
    if [ $? -eq 0 ]; then
      echo "Image '$IMAGE_NAME' deleted successfully."
      echo "---"
    else
      echo "Failed to delete image '$IMAGE_NAME'. It might be in use or have dependent images."
      echo "---"
      exit 1
    fi
  else
    echo "Image '$IMAGE_NAME' not found."
    echo "---"
  fi
}

# Main script logic
if [ "$#" -eq 0 ]; then
  usage
fi

while getopts "brdh" opt; do
  case "$opt" in
    b) BUILD_FLAG=true ;;
    r) RUN_FLAG=true ;;
    d) DELETE_FLAG=true ;;
    h) usage ;;
    *) usage ;;
  esac
done
shift $((OPTIND-1))

# Execute actions based on flags
if [ "$BUILD_FLAG" = true ]; then
  build_image
fi

if [ "$RUN_FLAG" = true ]; then
  run_container
fi

if [ "$DELETE_FLAG" = true ]; then
  delete_image
fi

exit 0