# Crowd Delivery Frontend

React frontend application for the Crowdsourced Delivery System.

## Features

- 🔐 **Authentication** - Login and Registration with JWT
- 👤 **Customer Dashboard** - Create and manage delivery requests
- 🚚 **Commuter Dashboard** - View and accept deliveries, update status
- 🎨 **Modern UI** - Clean and responsive design
- 🔒 **Protected Routes** - Role-based access control

## Prerequisites

- Node.js (v14 or higher)
- npm or yarn
- Backend API running on `http://localhost:8080`

## Installation

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

## Running the Application

Start the development server:
```bash
npm start
```

The application will open in your browser at `http://localhost:3000`

## Project Structure

```
frontend/
├── public/
│   └── index.html
├── src/
│   ├── components/
│   │   ├── Navbar.js
│   │   ├── Navbar.css
│   │   └── ProtectedRoute.js
│   ├── context/
│   │   └── AuthContext.js
│   ├── pages/
│   │   ├── Login.js
│   │   ├── Register.js
│   │   ├── CustomerDashboard.js
│   │   └── CommuterDashboard.js
│   ├── services/
│   │   └── api.js
│   ├── App.js
│   ├── App.css
│   ├── index.js
│   └── index.css
├── package.json
└── README.md
```

## Usage

### Register/Login
1. Register a new account (choose Customer or Commuter role)
2. Login with your credentials
3. You'll be redirected to your role-specific dashboard

### Customer Flow
1. Click "Create Delivery" button
2. Fill in pickup location, drop location, and price
3. View all your deliveries
4. Cancel deliveries if needed

### Commuter Flow
1. View "Open Deliveries" tab to see available deliveries
2. Click "Accept Delivery" on any delivery you want to take
3. Switch to "My Deliveries" tab to see accepted deliveries
4. Update status: ASSIGNED → PICKED_UP → DELIVERED

## API Configuration

The frontend is configured to connect to the backend API at `http://localhost:8080`. 

To change the API URL, update `API_BASE_URL` in `src/services/api.js`.

## Building for Production

```bash
npm run build
```

This creates an optimized production build in the `build` folder.

