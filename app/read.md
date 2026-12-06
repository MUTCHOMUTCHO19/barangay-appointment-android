# Barangay Appointment System

## Project Overview

The Barangay Appointment System is a native Android application developed using Kotlin and Jetpack Compose, integrated with a FastAPI backend and MariaDB database.

The system allows residents to view barangay services, book appointments, monitor appointment status, and receive notifications. Administrators can manage residents, services, schedules, appointments, and notifications.

## Technologies Used

### Android Application
- Kotlin
- Android Studio
- Jetpack Compose
- Material Design 3
- Navigation Compose
- Retrofit
- Kotlin Coroutines
- ViewModel
- StateFlow
- Room Database

### Backend
- Python
- FastAPI
- MariaDB
- SQLAlchemy
- Pydantic
- Uvicorn
- JWT Authentication
- OAuth2

## Main Features

### Resident Module
- Resident login and registration
- View available barangay services
- Book appointments
- View personal appointments
- Check appointment status
- View notifications
- View personal profile

### Administrator Module
- Manage barangay services
- Manage registered residents
- Manage schedules
- Manage appointments
- Approve, reject, and update appointments
- Create notifications

## Application Architecture

The Android application follows the MVVM (Model-View-ViewModel) architecture.

### Main Components

**1. Model**
- Data classes
- Room entities
- API response models

**2. View**
- Jetpack Compose screens
- Reusable UI components
- Navigation and user interface elements

**3. ViewModel**
- Manages UI state
- Handles user interactions
- Uses Kotlin Coroutines and StateFlow

**4. Repository**
- Connects the ViewModel to data sources
- Communicates with the FastAPI backend
- Coordinates local Room data and remote API data

**5. Data Sources**
- Retrofit for remote API communication
- Room for local database storage

## Application Modules

The application contains the following major modules:

1. Users and Residents
2. Services
3. Schedules
4. Appointments
5. Notifications

Each module uses repository and ViewModel components to organize application logic.

## Authentication and Security

The application integrates with the FastAPI backend using authentication mechanisms including:

- OAuth2 password login
- JWT access tokens
- Bearer token authorization
- Role-based access control

The backend distinguishes between administrator and resident accounts.

## Backend API Integration

The Android application communicates with the FastAPI backend through Retrofit.

Main API resources include:

| Resource | Operations |
|---|---|
| Users | GET, POST, PUT |
| Services | GET, POST, PUT, DELETE |
| Schedules | GET, POST, PUT, DELETE |
| Appointments | GET, POST, PUT, DELETE |
| Notifications | GET, POST |

The backend provides API documentation through Swagger UI.

## Local Database

Room Database is used for local data storage and caching.

The application uses:
- Room Entities
- Data Access Objects (DAO)
- Repositories
- Database configuration and migrations

## User Interface and Navigation

The application uses Jetpack Compose and Material Design 3.

Implemented interface features include:
- Scaffold layout
- Cards and reusable components
- LazyColumn for vertical lists
- LazyRow for horizontal scrolling
- Bottom navigation
- Navigation arguments
- Loading indicators
- Success and error messages
- Dynamic search using derivedStateOf

## Installation and Setup

### Requirements
- Android Studio
- Android SDK
- Kotlin support
- Python environment for the backend
- MariaDB Server

### Android Setup

1. Open the project in Android Studio.
2. Allow Gradle to synchronize.
3. Configure the backend base URL in the Retrofit configuration.
4. Make sure the Android device and backend server can communicate.
5. Run the application on an emulator or physical Android device.

### Backend Setup

1. Install the required Python dependencies.
2. Configure the MariaDB database connection.
3. Set the required environment variables.
4. Start the FastAPI server using Uvicorn.
5. Open the Swagger documentation to test API endpoints.

Example command:

```bash
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

## Testing

The application should be tested for:

- Resident registration and login
- Administrator login
- Service management
- Schedule management
- Appointment creation and status updates
- Notification creation and viewing
- Resident management
- Navigation between screens
- API communication
- Local database caching
- Error and success feedback

## Project Purpose

The project demonstrates the integration of native Android application development, modern UI design, local data persistence, REST API communication, backend development, and database management.

It aims to improve the efficiency and accessibility of barangay appointment services by reducing manual processing and organizing resident appointments.