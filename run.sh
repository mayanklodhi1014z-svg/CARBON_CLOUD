#!/bin/bash

echo "Starting Carbon-Aware Multi-Cloud Scheduling Environment..."

# 1. Kill any existing process on port 8000 to prevent [Errno 98] Address already in use
echo "Cleaning up previously locked ports (Port 8000)..."
fuser -k 8000/tcp 2>/dev/null || true
lsof -t -i :8000 | xargs kill -9 2>/dev/null || true

# Give the OS a second to fully release the port
sleep 1

# 2. Start the FastAPI backend server in the background
echo "Starting FastAPI backend server..."
python3 -m uvicorn carbon_signal_ingestion:app --host 0.0.0.0 --port 8000 &
BACKEND_PID=$!

# Wait for the backend to initialize
sleep 2

# 3. Open the Dashboard UI in the default web browser (cross-platform support)
echo "Opening Dashboard in the browser..."
if command -v xdg-open > /dev/null 2>&1; then
    xdg-open index.html
elif command -v open > /dev/null 2>&1; then
    open index.html
elif command -v start > /dev/null 2>&1; then
    start index.html
else
    echo "Please open project_new/index.html in your web browser manually."
fi

echo "========================================================="
echo " Server successfully running on http://127.0.0.1:8000"
echo " Press Ctrl+C to gracefully stop the server and exit."
echo "========================================================="

# 4. Keep the script active and cleanly shutdown the backend on Ctrl+C
trap "echo -e '\nShutting down backend server...'; kill -9 $BACKEND_PID 2>/dev/null; exit 0" SIGINT SIGTERM

# Wait for background process to keep the script running
wait $BACKEND_PID
