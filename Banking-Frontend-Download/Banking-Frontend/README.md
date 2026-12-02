Banking Management System — Frontend
A React-based frontend for a simulated banking application. The interface connects to a separate Spring Boot REST API and provides customer and administrator screens for account management and banking operations.

I built the frontend with reusable components and shared authentication state so that pages can use the signed-in user's details and access token without passing them through every component.
Features
Customer
- Register and sign in.
- View the customer dashboard and account balances.
- View bank account details.
- Transfer funds to another account.
- Browse transaction history and transaction details.
- Update profile information.
Administrator
- Access a separate admin dashboard.
- View and search customers.
- View bank accounts and manage account status.
- Review transactions.
- Use administrative deposit and withdrawal actions for simulated funds.
Application behavior
- React Router handles client-side navigation.
- Protected routes redirect unauthenticated users to the login page.
- Authentication state is shared through the React Context API.
- Axios is used for requests to the backend API.
- Reusable UI components handle navigation, loading states, errors, tables, and confirmations.
- Tailwind CSS is used for responsive page styling.
Technology Stack
- React
- Vite
- Tailwind CSS
- React Router
- Axios
- React Hooks (useState, useEffect, useContext)
The backend is a separate Spring Boot project using Spring Security, JWT, Spring Data JPA, and MySQL.
Prerequisites
- Node.js (LTS) and npm
- The Spring Boot backend running locally
Node.js is required to install frontend dependencies and run the Vite development server. The React application itself runs in the browser.
Getting Started
1. Start the backend
Start the Spring Boot application separately. By default, the frontend sends API requests to:

http://localhost:8080/api
2. Install frontend dependencies
Open a terminal in the Banking-Frontend directory (the directory containing package.json) and run:
npm install
3. Configure the backend API URL
Create a .env file from .env.example if the project includes that example file. The default API base URL is:
VITE_API_BASE_URL=http://localhost:8080/api
Do not put database passwords, JWT signing secrets, or administrator passwords in the frontend environment file. Values prefixed with VITE_ are exposed to browser code and must not be treated as secrets.
4. Start the frontend
npm run dev
On Windows, you can also use start.bat if it is present in the project folder. It installs dependencies when needed and starts the Vite development server.

Open the application at:

http://localhost:5174

The frontend uses port 5174 to avoid conflicts with another Vite project that may already be running on port 5173. Use the URL printed in the terminal if Vite reports a different port.
Project Structure
Banking-Frontend/
├── public/
├── src/
│   ├── api/                 # Axios client and API modules
│   ├── components/          # Shared UI components
│   ├── context/             # Authentication context
│   ├── pages/               # Login, registration, customer and admin pages
│   ├── App.jsx              # Application routes
│   ├── main.jsx             # React entry point
│   ├── index.css            # Global styles and Tailwind
│   └── utils.js             # Shared formatting and helper functions
├── .env.example             # Frontend API configuration example
├── index.html
├── package.json
└── vite.config.js
Backend Connection and CORS
The frontend and backend run as separate applications. The frontend sends HTTP requests to the backend API using Axios. Requests to protected endpoints include the JWT access token in the Authorization header:
Authorization: Bearer <access-token>
The backend CORS configuration must allow the frontend origin:

http://localhost:5174

If the frontend is opened using http://127.0.0.1:5174 instead, that is a different browser origin. Add it to the backend's allowed origins or open the application using http://localhost:5174.
Notes
This project is the frontend only. The Spring Boot backend and MySQL database must be configured and started separately.

This is an educational simulated-banking application. It does not connect to real bank accounts, payment networks, or payment gateways and must not be used to handle real funds or real customer data.