from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
import uvicorn
import random
import requests
import os

app = FastAPI(title="Carbon Intensity API", description="Provides real-time carbon intensity signals to the Multi-Cloud Scheduler")

# Add CORS middleware to allow requests from our Vite frontend
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

API_TOKEN = os.getenv("ELECTRICITY_MAPS_API_KEY", "zfHUJY63PRk3D9WjCR3H")

def fetch_carbon_intensity(region_id):
    """
    Fetches the real-time carbon intensity for a specific region.
    Integrates with Electricity Maps. 
    For demonstration purposes, returns simulated data if no API token is configured.
    """
    # Simulated data fallback for testing without a real API key
    if API_TOKEN == "YOUR_API_TOKEN_HERE":
        if region_id == "us-east":
            return random.uniform(350.0, 450.0)  # Simulated dirty grid
        elif region_id == "us-west":
            return random.uniform(100.0, 200.0)  # Simulated clean grid
        else:
            return random.uniform(100.0, 500.0)

    # Map our internal regions to Electricity Maps zones
    zone_map = {
        "us-east": "US-MIDA-PJM",
        "us-west": "US-CAL-CISO",
        "eu-west": "FR",        # France (Often cleanly powered by Nuclear)
        "asia-east": "JP-TK",   # Tokyo (Average grid)
        "in-south": "IN",       # India (Average grid)
        "ca-east": "CA-ON",     # Ontario, Canada (Very clean - Nuclear/Hydro)
        "us-northwest": "US-NW-BPAT", # Pacific Northwest (Very clean - Hydro)
        "au-south": "AU-TAS"    # Tasmania (Very clean - Hydro/Wind)
    }
    
    zone = zone_map.get(region_id)
    if not zone:
        print(f"Unsupported region: {region_id}")
        return None

    api_endpoint = f"https://api-access.electricitymaps.com/free-tier/carbon-intensity/latest?zone={zone}"
    try:
        response = requests.get(api_endpoint, headers={"auth-token": API_TOKEN})
        response.raise_for_status()
        
        data = response.json()
        return data.get('carbonIntensity')
    except requests.RequestException as e:
        print(f"Error fetching carbon intensity for {region_id} ({zone}): {e}")
        # Fallback to simulated data if API fails to prevent the demo from breaking
        fallbacks = {
            "us-east": 400.0, "us-west": 150.0, "eu-west": 50.0, 
            "asia-east": 450.0, "in-south": 350.0,
            "ca-east": 40.0, "us-northwest": 30.0, "au-south": 20.0
        }
        return fallbacks.get(region_id, 300.0)

@app.get("/")
def read_root():
    return {"message": "Carbon Intensity API is running. Try accessing /intensity/us-west or /intensity/us-east", "docs_url": "/docs"}

NETWORK_PROFILES = {
    "us-east-client": {
        "us-east": {"lat": (10, 30), "tp": (900, 1000), "dist": 100},
        "us-west": {"lat": (70, 90), "tp": (600, 800), "dist": 4000},
        "eu-west": {"lat": (85, 110), "tp": (400, 600), "dist": 6000},
        "asia-east": {"lat": (200, 240), "tp": (200, 300), "dist": 10800},
        "in-south": {"lat": (220, 260), "tp": (150, 250), "dist": 13000},
        "ca-east": {"lat": (15, 35), "tp": (850, 950), "dist": 400},
        "us-northwest": {"lat": (75, 95), "tp": (550, 750), "dist": 4200},
        "au-south": {"lat": (230, 270), "tp": (100, 200), "dist": 16000}
    },
    "us-west-client": {
        "us-east": {"lat": (70, 90), "tp": (600, 800), "dist": 4000},
        "us-west": {"lat": (10, 30), "tp": (900, 1000), "dist": 100},
        "eu-west": {"lat": (140, 170), "tp": (300, 400), "dist": 9000},
        "asia-east": {"lat": (120, 150), "tp": (400, 500), "dist": 8200},
        "in-south": {"lat": (240, 280), "tp": (150, 250), "dist": 14000},
        "ca-east": {"lat": (75, 95), "tp": (500, 750), "dist": 3800},
        "us-northwest": {"lat": (20, 40), "tp": (800, 900), "dist": 800},
        "au-south": {"lat": (150, 180), "tp": (300, 400), "dist": 12000}
    },
    "eu-client": {
        "us-east": {"lat": (85, 110), "tp": (400, 600), "dist": 6000},
        "us-west": {"lat": (140, 170), "tp": (300, 400), "dist": 9000},
        "eu-west": {"lat": (5, 20), "tp": (900, 1000), "dist": 500},
        "asia-east": {"lat": (240, 280), "tp": (150, 300), "dist": 9700},
        "in-south": {"lat": (130, 160), "tp": (350, 500), "dist": 7600},
        "ca-east": {"lat": (80, 105), "tp": (400, 600), "dist": 5500},
        "us-northwest": {"lat": (150, 180), "tp": (250, 350), "dist": 8500},
        "au-south": {"lat": (260, 300), "tp": (100, 200), "dist": 16000}
    },
    "asia-client": {
        "us-east": {"lat": (200, 240), "tp": (200, 300), "dist": 10800},
        "us-west": {"lat": (120, 150), "tp": (400, 500), "dist": 8200},
        "eu-west": {"lat": (240, 280), "tp": (150, 300), "dist": 9700},
        "asia-east": {"lat": (5, 20), "tp": (900, 1000), "dist": 100},
        "in-south": {"lat": (90, 120), "tp": (400, 600), "dist": 6500},
        "ca-east": {"lat": (200, 240), "tp": (150, 300), "dist": 10300},
        "us-northwest": {"lat": (110, 140), "tp": (400, 550), "dist": 7700},
        "au-south": {"lat": (110, 140), "tp": (350, 500), "dist": 8600}
    },
    "in-client": {
        "us-east": {"lat": (220, 260), "tp": (150, 250), "dist": 13000},
        "us-west": {"lat": (240, 280), "tp": (150, 250), "dist": 14000},
        "eu-west": {"lat": (130, 160), "tp": (350, 500), "dist": 7600},
        "asia-east": {"lat": (90, 120), "tp": (400, 600), "dist": 6500},
        "in-south": {"lat": (10, 30), "tp": (900, 1000), "dist": 500},
        "ca-east": {"lat": (210, 250), "tp": (150, 250), "dist": 12500},
        "us-northwest": {"lat": (230, 260), "tp": (150, 250), "dist": 13000},
        "au-south": {"lat": (130, 160), "tp": (300, 450), "dist": 9000}
    }
}

ENERGY_SOURCES = {
    "us-east": "Fossil/Gas",
    "us-west": "Solar/Gas",
    "eu-west": "Nuclear",
    "asia-east": "Gas/Coal",
    "in-south": "Coal/Solar",
    "ca-east": "Nuclear/Hydro",
    "us-northwest": "Hydro",
    "au-south": "Hydro/Wind"
}

COMPUTE_COSTS = {
    "us-east": 0.120,
    "us-west": 0.145,
    "eu-west": 0.110,
    "asia-east": 0.150,
    "in-south": 0.075,
    "ca-east": 0.095,
    "us-northwest": 0.105,
    "au-south": 0.135
}

@app.get("/intensity/{region_id}")
def get_intensity(region_id: str, origin: str = "us-east-client"):
    """
    Endpoint to retrieve the current carbon intensity for the provided region ID.
    Returns JSON with the normalized score and raw intensity.
    """
    intensity = fetch_carbon_intensity(region_id)
    if intensity is not None:
        score = calculate_normalized_score(intensity, max_intensity=500.0)
        
        # Simulate network performance metrics based on origin distance
        profile = NETWORK_PROFILES.get(origin, NETWORK_PROFILES["us-east-client"])
        region_profile = profile.get(region_id, {"lat": (100, 200), "tp": (100, 500), "dist": 5000})
        
        latency_ms = random.randint(*region_profile["lat"])
        throughput_mbps = random.randint(*region_profile["tp"])
        distance_km = region_profile.get("dist", 5000)
            
        return {
            "region": region_id,
            "carbon_intensity": intensity,
            "green_score": round(score, 2),
            "latency_ms": latency_ms,
            "throughput_mbps": throughput_mbps,
            "distance_km": distance_km,
            "main_energy": ENERGY_SOURCES.get(region_id, "Unknown"),
            "compute_cost": COMPUTE_COSTS.get(region_id, 0.12)
        }
    return {"error": "Unable to fetch data for region."}

def calculate_normalized_score(intensity, max_intensity):
    """
    Calculates a normalized score based on the current intensity.
    Returns: 1.0 (cleanest) to 0.0 (dirtiest)
    """
    if max_intensity == 0:
        return 1.0
    score = 1.0 - (intensity / max_intensity)
    return max(0.0, min(1.0, score))

if __name__ == "__main__":
    print("Starting Carbon Signals HTTP Server on port 8000...")
    uvicorn.run(app, host="0.0.0.0", port=8000)
