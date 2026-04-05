# Carbon-Aware Multi-Cloud Scheduler: System Architecture & Design

## 1. Executive Summary
The **Carbon-Aware Multi-Cloud Scheduler** is an intelligent, intent-based routing system designed to dynamically distribute cloud computing workloads across geographical regions. By continuously ingesting real-time data from global electrical grids, the scheduler performs **Multi-Objective Optimization** to find the optimal trade-off between carbon footprint (gCO2eq/kWh), network latency (ms), physical distance (km), and compute cost ($). 

This project demonstrates the transition from traditional performance-only scheduling (finding the fastest edge node) to **Sustainable Spatial Shifting**, where workloads are transparently routed to geographies powered by renewable energy (e.g., Solar, Wind, Hydro, Nuclear) without violating strict Service Level Agreements (SLAs).

---

## 2. System Architecture

The project utilizes a modern decoupled Client-Server architecture:

### 2.1 Backend (Python / FastAPI)
*   **Carbon Signal Ingestion:** Interfaces directly with the **Electricity Maps API** to fetch live carbon intensity data for specific grid zones (e.g., `US-CAL-CISO` for California, `FR` for France).
*   **Network Profiling Engine:** Simulates client-to-datacenter constraints. Depending on where the "Client" originates (e.g., US-East, Tokyo, Europe), the backend generates realistic latency limits and transit distances.
*   **Cost & Energy Mapping:** Attaches approximate hourly compute costs and primary energy sources (Nuclear, Hydro, Coal) to each operating region.

### 2.2 Frontend (HTML / JavaScript / TailwindCSS)
*   **Live Dashboard Container:** Polls the backend dynamically (every 60 seconds) to ensure scheduling decisions act on the most precise, up-to-the-minute grid metrics.
*   **Interactive Spatial Map (Leaflet.js):** Visually draws the geographic layout of the multi-cloud topology, instantly reflecting spatial shifting decisions via animated vector paths.
*   **Time-Series Visualization (Chart.js):** Tracks the real-time ebb and flow of regional carbon intensity over the user's session.

---

## 3. The Core Scheduling Algorithm (Weighted Sum Model)

Scheduling decisions rely on a mathematical approach known as **Scalarization**, effectively collapsing four disparate metrics into a single, dimensionless parameter called `Score`. The scheduler evaluates all active regions and selects the node with the lowest possible Score.

### 3.1 The Equation
`Score = (Carbon_Intensity × W_c) + (Latency × W_l) + (Distance × W_d) + (Cost × W_$ )`

Where **W** represents the normalized multiplier weight.

### 3.2 Data Normalization & Magnitude Equalization
Because the raw inputs exist on entirely different numerical scales, hard-coded fractional multipliers are used to normalize them to an even playing field:
*   **Carbon** (~20 - 450 bounds) → Default Weight: `1.0`
*   **Latency** (~10 - 300ms) → Default Weight: `1.5`
*   **Distance** (up to 15,000km) → Default Weight: `0.005` (prevents sheer distance from dominating the calculation)
*   **Cost** (~$0.10) → Default Weight: `50.0` 

*(Note: Distance is maintained as a separate variable from Latency to accurately penalize the "Network Carbon Footprint"—the hidden energy consumed by transmitting data through thousands of miles of undersea cables and repeaters, as well as accounting for geographic data boundary compliance).*

---

## 4. Intent-Based Routing Profiles

Modern cloud workloads have different SLAs. The algorithm intelligently alters the **Weights (W)** to accommodate different operational intents:

1.  **Balanced (Default):** Distributes weight evenly. It seeks clean energy but will not route a request across the globe if a moderately clean, much closer datacenter is available.
2.  **Eco-Friendly:** Applies massive penalties (`W_c = 5.0`) to dirty energy and heavily forgives latency and distance. This profile is engineered for asynchronous logic, AI model training, and background batch jobs where execution time is flexible but sustainability is critical.
3.  **Performance:** Minimizes carbon weighting and heavily penalizes latency (`W_l = 5.0`). This profile mimics standard internet routing, built for real-time CDNs, video gaming, and streaming where jitter is unacceptable.
4.  **Cost-Optimized:** Applies a dominant weight to hourly cost (`W_$ = 3000`). It mathematically compels the scheduler to route workloads to whichever region is yielding the absolute cheapest compute capacity at that moment.

---

## 5. Physical Topology Overview

The simulation dynamically spans **8 Datacenter Regions** worldwide against **5 simulated Client Origins**:

**Cloud Regions Considered:**
*   `us-east` (US MIDA PJM) - Fossil/Gas
*   `us-west` (US CAL CISO) - Solar/Gas
*   `ca-east` (Ontario) - Nuclear/Hydro
*   `us-northwest` (Hydro Grid) - Hydro
*   `eu-west` (France) - Nuclear
*   `asia-east` (Tokyo) - Gas/Coal
*   `au-south` (Tasmania) - Hydro/Wind
*   `in-south` (Karnataka) - Coal/Solar

---

## 6. Conclusion & Future Enhancements

The Carbon-Aware Multi-Cloud Scheduler demonstrates that environmental sustainability can be programmatically integrated into standard cloud network routing protocols. 

**Future directions for this architecture could include:**
*   **Temporal Shifting:** Implementing predictive API modeling to recommend executing a job *later in the day* when the local grid shifts entirely to solar power, replacing the need to route it to another physical continent.
*   **Dynamic PUE Indexing:** Integrating precise Power Usage Effectiveness (PUE) metrics from actual datacenter cooling hardware in addition to regional grid signals.