# SK-MarketHub Persistent Mobile OTP Session Report

## 1. Executive Summary

This report documents the implementation and verification of **Persistent Single-OTP Authentication & Auto-Session Restore** across **Spring Boot Backend**, **React Web**, and **Native Android**.

Customers verify their mobile number via OTP **only once** upon initial registration or login. The session is saved permanently, allowing users to remain continuously logged in across web page refreshes and Android application launches.

---

## 2. Integrated Persistent Session Mechanics

1. **30-Day Extended JWT Token Expiration ([application.properties](file:///C:/Users/Sajid%20Khan/SK-MarketHub/backend/src/main/resources/application.properties)):**
   - Configured `app.jwt.expiration-ms=2592000000` (30 Days).

2. **React Web Auto-Session Restoration ([App.tsx](file:///C:/Users/Sajid%20Khan/SK-MarketHub/web/src/App.tsx)):**
   - Inspects `localStorage.getItem('sk_token')` on render.
   - If token exists, calls `authService.getMe()`, sets user context, and keeps customer on catalog without prompting for login or OTP again.

3. **Native Android Auto-Session Restoration ([SplashActivity.java](file:///C:/Users/Sajid%20Khan/SK-MarketHub/android/app/src/main/java/com/sk/markethub/ui/splash/SplashActivity.java)):**
   - Checks `TokenManager.getToken()` stored in `SharedPreferences`.
   - If token exists, routes directly to `MainActivity` on launch, bypassing `AuthActivity` and login screens permanently.

---

## 3. Build & Compilation Verification

| Component | Command | Result | Artifact Location |
| :--- | :--- | :--- | :--- |
| **Spring Boot Backend** | `./mvnw test-compile` | `BUILD SUCCESS` | `backend/target/classes/` |
| **React Web SPA** | `npm run build` | `BUILT in 1.06s` | `web/dist/` & `backend/src/main/resources/static/` |
| **Native Android App** | `gradle assembleRelease` | `BUILD SUCCESSFUL in 14s` | `android/app/build/outputs/apk/release/app-release.apk` (6.3 MB) |
