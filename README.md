# HelpNet 🚁🚨
**AI-Powered Emergency Response System with Autonomous Drones & SOS Mobile Integration**

## 📖 Overview
HelpNet is an advanced, AI-powered emergency management system designed to reduce response times and provide real-time situational awareness during crises. It seamlessly integrates a native Android mobile application for users to report incidents, a robust Django backend for data processing, an autonomous drone simulation for rapid aerial surveillance, and a real-time web dashboard for emergency authority commanders.

## 🌟 Key Features
*   **📱 Mobile SOS App (Android/Kotlin)**: Features real-time SOS triggering, incident reporting, interactive maps (using Osmdroid), live video streaming, and family contact management.
*   **🚁 Drone Simulation & Dispatch (AirSim)**: Autonomous dispatch of simulated drones using Microsoft AirSim to incident coordinates, providing live location updates and aerial coverage.
*   **🗺️ Command & Control Dashboard (React/Vite)**: A centralized web dashboard for emergency responders to monitor live alerts on a map, view drone feeds, and manage incident authority assignments.
*   **🤖 AI-Powered Video Analysis & Face Recognition**: Incorporates advanced machine learning for real-time video feed analysis. Features include suspect face recognition matched against a criminal dataset and the ability to verify if a specific suspect is present by uploading their image.
*   **⚡ Real-Time Communications**: Secure WebSocket integration for instant incident notifications securely broadcasted using Role-Based Access Control (RBAC).
*   **⚙️ Background Processing**: Celery and Redis integration for asynchronous task management (e.g., dispatching drones, processing video streams).
*   **🔒 Secure Authentication**: Robust user registration, login, and token-based authentication system.

## 🔄 System Architecture & Workflow

```mermaid
graph TD
    %% Users & Devices
    User((Mobile User))
    Commander((Commander Dashboard))
    Drone(Autonomous Drone)

    %% Core Application Layer
    subgraph "Frontend Layer"
        MobileApp["Android Mobile App\n(Kotlin, Jetpack Compose)"]
        WebDash["React/Vite Dashboard"]
    end

    subgraph "Backend System (Django)"
        API["Django REST API"]
        Socket["Django Channels / WebSockets"]
        Celery["Celery Task Queue"]
    end

    subgraph "Data & Storage"
        DB[("PostgreSQL + PostGIS")]
        Redis[("Redis Cache/Broker")]
        S3[("AWS S3 Evidence Storage")]
        Ledger[("Blockchain Smart Contracts")]
    end

    subgraph "AI & External Integrations"
        Firebase["Firebase Cloud Messaging"]
        MLModels["AI Video & Face Analysis"]
        ExternalAI["OpenAI / HuggingFace"]
        AirSim["AirSim Drone Simulation"]
    end

    %% Workflows
    User -- "Triggers SOS / Reports Incident" --> MobileApp
    MobileApp -- "REST (Auth, Incidents, Media)" --> API
    MobileApp -- "WebSocket (Live Video Stream)" --> Socket
    
    API -- "CRUD Operations / Spatial Queries" --> DB
    API -- "Store Video/Images" --> S3
    API -- "Log Immutable Incident Record" --> Ledger
    
    API -- "Enqueue Background Tasks" --> Celery
    Celery <--> |"Broker/Results"| Redis
    Socket <--> |"Broker"| Redis
    
    Celery -- "Process Video/Images" --> MLModels
    MLModels -- "Enhance Analysis" --> ExternalAI
    Celery -- "Send Push Notifications" --> Firebase
    Firebase -. "Alerts / Updates" .-> MobileApp
    
    Celery -- "Dispatch Commands / Waypoints" --> AirSim
    AirSim <--> Drone
    AirSim -- "Live Aerial Feed" --> Socket
    
    Socket -- "Real-time Notification Broadcasts\n& Live Video Feeds" --> WebDash
    WebDash -- "Monitor / Manage Agencies" --> Commander
    WebDash -- "API Queries" --> API
    
    %% Styling
    classDef frontend fill:#3b82f6,stroke:#1e3a8a,color:#fff
    classDef backend fill:#10b981,stroke:#047857,color:#fff
    classDef storage fill:#f59e0b,stroke:#b45309,color:#fff
    classDef external fill:#8b5cf6,stroke:#4c1d95,color:#fff
    
    class MobileApp,WebDash frontend
    class API,Socket,Celery backend
    class DB,Redis,S3,Ledger storage
    class Firebase,MLModels,ExternalAI,AirSim external
```


## 🏗️ Technology Stack
*   **Backend Support**: Django, Django REST Framework, Django Channels (WebSockets), Celery, Redis
*   **Database**: PostgreSQL with PostGIS for spatial data management
*   **Frontend Dashboard**: React.js, Vite, Node.js
*   **Mobile Application**: Native Android (Kotlin, Jetpack Compose, MVVM Architecture, Retrofit)
*   **Drone Simulation/AI**: Microsoft AirSim, Python, OpenCV, Facial Recognition Libraries
*   **AI/ML External Services**: OpenAI API, HuggingFace Serverless Endpoints
*   **Cloud & Integrations**: Firebase (Authentication/Messaging), AWS S3 (Secure Evidence Storage), Blockchain (Smart Contracts for Immutable Logging)
*   **Infrastructure**: Docker, Docker Compose

## 📂 Repository Structure
```
HelpNet-Project/
├── backend/          # Django backend API, WebSocket servers, Celery tasks
├── dashboard/        # React web dashboard for emergency response authorities
├── mobile_app/       # Native Android Source Code (Kotlin)
├── dronesim/         # Drone tracking, dispatch, and simulation scripts
├── ml_models/        # AI/ML models for incident analysis and classification
├── infrastructure/   # Deployment scripts and Nginx configurations
├── docs/             # Additional project documentation
└── docker-compose.yml# Main Docker orchestration file
```

## 🚀 Getting Started

### Prerequisites
*   [Docker & Docker Compose](https://www.docker.com/) (Recommended for easy setup)
*   Node.js (for manual Dashboard setup)
*   Python 3.10+ (for manual Backend & Dronesim setup)
*   Android Studio (for Mobile App development)

### 🐳 Running with Docker (Recommended)
You can spin up the entire backend, dashboard, database, and background workers using Docker.

1.  Clone the repository and navigate into the project directory.
2.  Set up environment variables:
    *   Navigate to `backend/` and create `.env` using your environment specifics (refer to `.env.example` if available).
    *   Navigate to `dashboard/` and create `.env` using your environment specifics.
3.  Build and start the services:
    ```bash
    docker-compose up --build -d
    ```
4.  Access the services:
    *   **Backend API**: `http://localhost:8000`
    *   **Dashboard**: `http://localhost:8081`
    *   **Flower (Celery Monitor)**: `http://localhost:5555`

### 🛠️ Manual Setup

#### 1. Backend (Django)
```bash
cd backend
python -m venv venv
source venv/bin/activate  # On Windows: venv\Scripts\activate
pip install -r requirements.txt
python manage.py migrate
python manage.py runserver 0.0.0.0:8000
```

#### 2. Dashboard (React)
```bash
cd dashboard
npm install
npm run dev
```

#### 3. Mobile App
1.  Open the `mobile_app/Helpnet` directory in **Android Studio**.
2.  Sync the project with Gradle files.
3.  Build and run on a physical device or an Android Emulator.

#### 4. Drone Simulation
```bash
cd dronesim
pip install -r requirements.txt
python control_drone.py # or the relevant simulation start script
```

## 👥 Contributing
Pull requests are welcome. For major changes, please open an issue first to discuss what you would like to change.

## 📄 License
**Copyright (c) 2026 Niraj Sahani. All rights reserved.**

This project and its source code are **Proprietary and Confidential**. 
Any unauthorized use, copying, modification, merging, publishing, distribution, sublicensing, or selling of this software, in whole or in part, is strictly prohibited without the express written consent of the author.
