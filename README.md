# Echo AI - Daily Information Lookup Assistant

<div align="center">
  <img src="https://img.shields.io/badge/Kotlin-1.9.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Supabase-181818?style=for-the-badge&logo=supabase&logoColor=white" alt="Supabase">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpack-compose&logoColor=white" alt="Jetpack Compose">
</div>

## Overview

Echo AI is an intelligent Android application that automates daily information lookups, delivering personalized updates directly to users. The app combines the power of AI with a beautiful, intuitive interface to transform how users stay informed about their interests.

## Current Status: Phase 2.3 - In Progress

### Completed Features

#### Phase 1: Foundation
- [x] Project setup with modern Android architecture
- [x] Supabase integration for backend services
- [x] Secure authentication flow with Supabase Auth
- [x] Environment variable management for sensitive data

#### Phase 2.1: Authentication
- [x] Email/password authentication
- [x] Session management
- [x] Error handling and user feedback
- [x] Secure credential storage

#### Phase 2.2: Echo Home Screen
- [x] Masonry grid layout for echo cards
- [x] Real-time data fetching from Supabase
- [x] Pull-to-refresh functionality
- [x] Notification system for new results
- [x] Responsive UI for various screen sizes

#### Phase 2.3: Create Echo Screen (In Progress)
- [x] CreateEchoViewModel with state management
- [x] Circular time picker component
- [ ] Form validation and error handling
- [ ] Supabase integration for saving echoes
- [ ] Success feedback and navigation

## Technical Stack

### Core Technologies
- **Kotlin**: Primary programming language
- **Jetpack Compose**: Modern declarative UI toolkit
- **Supabase**: Backend services (Auth, Database, Storage)
- **Coroutines & Flow**: Asynchronous programming
- **Dependency Injection**: Hilt for DI

### Architecture
- **MVVM (Model-View-ViewModel)**: Clean architecture pattern
- **Unidirectional Data Flow**: Single source of truth
- **Repository Pattern**: Data layer abstraction
- **State Hoisting**: Predictable state management

## Getting Started

### Prerequisites
- Android Studio Giraffe | 2022.3.1 or later
- Android SDK 34
- JDK 17
- Supabase project with tables configured

### Setup
1. Clone the repository
   ```bash
   git clone https://github.com/your-username/echo-ai.git
   ```
2. Create a `.env` file in the project root with your Supabase credentials:
   ```
   SUPABASE_URL=your_supabase_url
   SUPABASE_ANON_KEY=your_supabase_anon_key
   ```
3. Sync project with Gradle files
4. Run the app on an emulator or physical device

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/echoai/echoai/
│   │   │   ├── data/                 # Data layer
│   │   │   │   ├── SupabaseClientProvider.kt
│   │   │   │   └── models/           # Data models
│   │   │   │
│   │   │   ├── feature/              # Feature modules
│   │   │   │   ├── auth/             # Authentication
│   │   │   │   ├── home/             # Home screen
│   │   │   │   └── createecho/       # Create echo flow
│   │   │   │
│   │   │   ├── ui/                   # Shared UI components
│   │   │   └── util/                 # Utility classes
│   │   │
│   │   └── res/                      # Resources
│   └── test/                         # Unit tests
│
├── build.gradle.kts                  # Project-level build config
└── app/build.gradle.kts             # App-level build config
```

## Implementation Details

### Key Components

#### 1. Authentication
- Secure token management
- Session persistence
- Error handling for auth flows

#### 2. Home Screen
- Dynamic grid layout with LazyVerticalStaggeredGrid
- Real-time data synchronization
- Smooth animations and transitions

#### 3. Create Echo Flow
- Intuitive form with validation
- Custom circular time picker
- Error handling and loading states

## Next Steps

### Phase 2.3 (Current)
- [ ] Complete form validation
- [ ] Implement Supabase save functionality
- [ ] Add success feedback animation
- [ ] Handle navigation back to home screen
- [ ] Write unit tests for ViewModel

### Phase 2.4: Echo Detail Screen
- [ ] Design and implement detail view
- [ ] Show echo history and results
- [ ] Add edit/delete functionality
- [ ] Implement sharing options

### Phase 2.5: Settings & Preferences
- [ ] User profile management
- [ ] Notification preferences
- [ ] Theme customization
- [ ] Data export

### Phase 3: Advanced Features
- [ ] Push notifications for new results
- [ ] Offline support
- [ ] Search functionality
- [ ] Categories and tags

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgements

- JetBrains for Kotlin
- Supabase for the amazing backend services
- Android team for Jetpack Compose
- The open-source community for invaluable resources and libraries

---

*Echo AI - Transforming how you stay informed, one echo at a time.*
