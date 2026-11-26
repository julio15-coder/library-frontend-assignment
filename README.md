# Library Frontend Assignment

**Name:** MUHIZI BANDORA JULIUS  
**Student ID:** 27339

## Assignment

A page that displays all available offices, with:

- A search feature by office name or office number.
- An Action column with Delete and Update buttons for each office record.

## Project structure

- `frontend/library-frontend` - React app (Vite)
- `clinicsystem` - Spring Boot backend (PostgreSQL)

## How to run

1. **Backend:** create a PostgreSQL database named `clinic_db`, set your password in
   `clinicsystem/src/main/resources/application.properties`, then run
   `ClinicsystemApplication`. It runs on port 8081.
2. **Frontend:**
   ```
   cd frontend/library-frontend
   npm install
   npm run dev
   ```
3. Open http://localhost:5173, log in with **admin / 12345**, then go to **Offices**.
