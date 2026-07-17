# EcommerceApp — TuteDude Assignment

A basic e-commerce Android app built with **Kotlin, Jetpack Compose, MVVM, Hilt, Room, and Firebase**.

## Features Implemented

| Feature | Status |
|---|---|
| Firebase Auth (email/password) login & register with error handling | ✅ |
| Home screen — product list (image, title, description, price) | ✅ |
| Product details — full description, images, price, uploader name/contact | ✅ |
| Upload product (title, description, price, min. 3 images) → Firestore + Storage | ✅ |
| Favorites — stored locally in Room, add/remove, dedicated screen | ✅ |
| MVVM + Hilt DI + clean UI/Repository/Data separation | ✅ |
| Recommended Products via FakeStoreAPI (Retrofit + Gson) | ✅ |

Not implemented (bonus list — search, category filters, push notifications, pagination) — can be added on request.

## Architecture

```
ui/            → Compose screens + ViewModels (one per feature)
data/model/    → Firestore/domain models (Product, User)
data/local/    → Room (FavoriteEntity, FavoriteDao, AppDatabase)
data/remote/   → Retrofit (FakeStoreApi, FakeStoreProduct)
data/repository/ → AuthRepository, ProductRepository, FavoriteRepository, RecommendedRepository
di/            → Hilt AppModule (provides Firebase, Room, Retrofit instances)
```

- **MVVM**: Each screen has its own `ViewModel` exposing `StateFlow<Resource<T>>`; Composables only read state and call functions.
- **Hilt**: `@HiltAndroidApp` on `MyApplication`, `@AndroidEntryPoint` on `MainActivity`, `@HiltViewModel` on all ViewModels.
- **Room**: Only used for Favorites (as required) — a local snapshot of the product so it renders even offline.
- **Firestore**: `products` collection for uploaded products, `users` collection for profile info (name/contact) used on the details screen.
- **Firebase Storage**: product images are uploaded under `product_images/` and their download URLs saved on the product document.

## Setup Instructions

1. **Clone/open** this project in the latest stable Android Studio (Koala or newer).
2. **Create a Firebase project** at https://console.firebase.google.com
   - Add an Android app with package name `com.tutedude.ecommerce`.
   - Download `google-services.json` and place it inside `app/` (i.e. `app/google-services.json`). This file is **not included** in this repo — you must generate your own.
   - Enable **Authentication → Email/Password**.
   - Enable **Firestore Database** (start in test mode for development).
   - Enable **Storage** (start in test mode for development).
3. **Sync Gradle** — all dependencies (Compose, Hilt, Room, Retrofit, Firebase, Coil) are already declared in `app/build.gradle.kts`.
4. **Run** the app on an emulator or device (minSdk 24).

### Firestore Security Rules (development only — tighten before production)
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /products/{productId} {
      allow read: if true;
      allow write: if request.auth != null;
    }
    match /users/{userId} {
      allow read: if true;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

### Storage Rules (development only)
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /product_images/{fileName} {
      allow read: if true;
      allow write: if request.auth != null;
    }
  }
}
```

## Tech Stack
- Kotlin, Jetpack Compose, Navigation Compose
- MVVM architecture
- Hilt (dependency injection)
- Room (local Favorites database)
- Firebase Authentication, Firestore, Storage
- Retrofit + Gson (FakeStoreAPI integration)
- Coil (image loading)

## Notes
- This project was generated as a complete, ready-to-open Android Studio project. Since it wasn't built inside Android Studio itself, please do a Gradle sync on first open and resolve any dependency-version bumps IDE tooling suggests.
- Add your own `google-services.json` before running — the app will crash on launch without it (Firebase requires this file to initialize).

## Screenshots

| 
Login
|
Register
|
Home
|
|---------------------------------|---|---|
| 
![Login.jpeg](screenshots/Login.jpeg)
|
![Register](screenshots/Register.jpeg)
|
![Home](screenshots/Home.jpeg)
|

|
Product Details
|
Upload Product
|
Favorites
|

|---|---|---|

| 
![Details](screenshots/ProductDetails.jpeg)
| 
![Upload](screenshots/UploadProduct.jpeg)
| 
![Favorites](screenshots/Favorites.jpeg) 
|

## Demo Video

[Watch the app demo here](https://drive.google.com/file/d/1c3WOpLiV4Az68UY3u0vXF-dIcPnQfFGt/view?usp=sharing)

## 

