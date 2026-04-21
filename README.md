# SportyWeather

Android weather forecast app built for the Sporty Group home assignment.

## Features

- Current-day weather for the device's current location
- 7-day forecast for the selected city
- City search to view the forecast anywhere

## Tech stack

- Kotlin + Coroutines
- Jetpack Compose
- Clean Architecture, multi-module (`core/*`, `feature/*`)
- Ktor client for networking
- Koin for dependency injection

## API

The app uses [Open-Meteo](https://open-meteo.com/) for both weather data and city
geocoding:

- Forecast: `https://api.open-meteo.com/v1/forecast`
- Geocoding: `https://geocoding-api.open-meteo.com/v1/search`

**No API key is required.** Open-Meteo is free for non-commercial use and does
not require registration or authentication, so the project is runnable out of
the box with no extra configuration.