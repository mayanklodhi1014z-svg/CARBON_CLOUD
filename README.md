# Carbon-Aware Multi-Cloud Scheduler

A dynamic, intent-based routing dashboard that distributes cloud computing workloads across geographical regions based on real-time **Carbon Footprint**, **Latency**, **Distance**, and **Cost**.

---

##  Prerequisites
- **Python 3.8+** installed on your system.
- A modern web browser (Chrome, Firefox, Edge, Safari).

---

##  Installation & Setup

1. **Open a terminal** and navigate to this project folder.
2. **Create a virtual environment** (recommended to keep dependencies clean):
   ```bash
   python3 -m venv venv
   ```
3. **Activate the virtual environment**:
   - On **Linux/macOS**:
     ```bash
     source venv/bin/activate
     ```
   - On **Windows**:
     ```bash
     venv\Scripts\activate
     ```
4. **Install the required Python packages**:
   ```bash
   pip install fastapi uvicorn requests
   ```

*(Note: The integration with the Electricity Maps API uses an embedded testing token. If you have your own token, you can export it via `export ELECTRICITY_MAPS_API_KEY="your_key"` before running).*

---

##  How to Run the Application

### Quick Start (Recommended)
You can launch the entire project (backend server, port cleanup, and UI) with a single command using the provided bash script:

```bash
./run.sh
```
*This script will automatically close any old backend instances, start the server, open the dashboard in your browser, and gracefully shut everything down when you press `Ctrl+C`.*

### Manual Start
If you prefer to start the components manually:

#### 1. Start the Backend Server
Run the following command in your terminal to start the data ingestion API on **Port 8000**:
```bash
source venv/bin/activate
uvicorn carbon_signal_ingestion:app --host 0.0.0.0 --port 8000
```
*(Leave this terminal running in the background).*

### 2. Launch the Frontend UI
Because the backend handles CORS (Cross-Origin Resource Sharing), you don't even need a web server for the frontend! 
- Simply **double-click** the `index.html` file to open it in your web browser.
- **Alternative (via Terminal):** If you prefer to serve the UI on a local port (e.g., 8080), open a **new** terminal tab and run:
  ```bash
  python3 -m http.server 8080
  ```
  Then visit [http://localhost:8080](http://localhost:8080) in your browser.

---

##  Troubleshooting & Important Commands

### 1. "Address already in use" (Killing the Port)
If you try to start the backend and get an `[Errno 98] error while attempting to bind on address ('0.0.0.0', 8000)`, it means an old version of the server is still invisibly running. 

**Quick Kill Command:**
```bash
pkill -f uvicorn
```
**Alternative (Force Kill Port 8000):**
```bash
kill -9 $(lsof -t -i :8000)
```

### 2. UI Not Updating? (Browser Caching)
Web browsers aggressively cache JavaScript and HTML. If you changed the Python backend or HTML files and things look broken, perform a **Hard Refresh**:
- **Windows / Linux:** `Ctrl + Shift + R` (or `Ctrl + F5`)
- **macOS:** `Cmd + Shift + R`

### 3. API Limit Exceeded / Disconnected
If the Electricity Maps API undergoes maintenance or rate-limits the token, the backend is built with a **failsafe**. It will auto-fallback to simulated carbon footprints so your dashboard and presentation will never crash during a demo.

---
