@AGENTS.md

# NutriMate Web (Expo App)

## What this is
A React Native / Expo mobile app for NutriMate. The backend lives at `../nutrimate` (Spring Boot + Kotlin).

## Folder Structure
```
app/
  _layout.tsx              ← root layout — redirects to (auth) or (tabs) based on JWT
  (auth)/
    _layout.tsx            ← stack layout, no tab bar
    login.tsx
    register.tsx
  (tabs)/
    _layout.tsx            ← bottom tab bar
    index.tsx              ← home/dashboard
    profile.tsx

services/
  api.ts                   ← base fetch wrapper (base URL, auth headers)
  authService.ts           ← login() and register() functions

hooks/
  useAuth.ts               ← JWT token state, exposes login/logout/register

constants/
  colors.ts                ← app color palette
```

## Backend API (runs locally on port 8080)
Base URL: `http://localhost:8080`

### Auth
| Method | Path | Body | Response |
|--------|------|------|----------|
| POST | `/api/auth/register` | `{ username, email, password }` | `{ token }` |
| POST | `/api/auth/login` | `{ email, password }` | `{ token }` |

- Auth uses **JWT** (Bearer token)
- Token must be sent as `Authorization: Bearer <token>` on protected routes
- Token expiry: 7 days (604800000ms)

## Key Rules
- Eduard is learning — explain concepts, don't just write code silently
- Always use Expo Router file-based routing (no React Navigation manually)
- Store JWT in `expo-secure-store`, never in AsyncStorage
- Read https://docs.expo.dev/versions/v54.0.0/ before writing Expo-specific code
