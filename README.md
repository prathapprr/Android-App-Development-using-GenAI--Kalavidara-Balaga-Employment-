# Kalavidara Balaga - Cultural Heritage of Karnataka 🎨

**Kalavidara Balaga** (Artists' Community) is a dedicated Android application designed to bridge the gap between Karnataka's rich folk art forms and the people. The app serves as a digital directory for folk artists, allowing users to discover, contact, and celebrate the diverse cultural heritage of the state.

## 🌟 Features

- **Splash Experience:** An immersive, full-screen entry featuring a custom cultural motif and branding.
- **Discover Artists:** A powerful browsing interface to explore folk artists across various districts of Karnataka.
- **Search & Filters:** Easily find artists by name or filter them by **District** (e.g., Bengaluru, Mysuru, Hubballi) and **Art Type** (e.g., Dollu Kunitha, Yakshagana, Veeragase).
- **Rich Artist Profiles:** Detailed views showcasing:
    - Contact information (Direct Call & WhatsApp integration).
    - Artistic equipment details.
    - AI-generated artistic descriptions.
    - Visual Gallery with immersive full-screen viewing.
- **Join as an Artist:** A simplified onboarding process for folk artists to register their troupes, upload images, and showcase their talent to a wider audience.
- **AI-Powered Descriptions:** Utilizes **Google Gemini AI** to generate compelling descriptions for folk art troupes based on their profiles.
- **Modern UI/UX:** Built with Material 3 components, featuring Shimmer effects for loading states and Lottie animations for a delightful user experience.
- **Multilingual Support:** Support for English and **Kannada**, ensuring accessibility for local artists and users.

## 🛠 Tech Stack

- **Language:** 100% [Kotlin](https://kotlinlang.org/)
- **UI Framework:** XML Layouts with [Material 3](https://m3.material.io/)
- **Architecture:** MVVM (Model-View-ViewModel) for clean separation of concerns.
- **Asynchronous Programming:** Kotlin Coroutines & Flow.
- **Backend & Database:**
    - [Firebase Firestore](https://firebase.google.com/products/firestore) (NoSQL database for artist data)
    - [Firebase Storage](https://firebase.google.com/products/storage) (Hosting artist gallery images)
- **AI Integration:** [Google Generative AI SDK](https://ai.google.dev/) (Gemini Pro)
- **Libraries:**
    - **ViewBinding:** For safe interaction with UI components.
    - **Glide:** For efficient image loading and caching.
    - **Lottie:** For high-quality vector animations.
    - **Shimmer:** For elegant loading states.
    - **Konfetti:** For celebratory UI effects.
    - **ConstraintLayout:** For responsive UI design.

## 📂 Project Structure

```text
com.example.kalavidarabalaga/
├── activities/     # Main UI screens (Splash, Main, Profile, AddArtist)
├── adapters/       # RecyclerView adapters for Artists and Gallery
├── firebase/       # Firestore and Storage helper classes
├── models/         # Data classes (Artist)
├── repository/     # Data source management
├── viewmodels/     # Business logic and UI state handling
└── utils/          # Extensions and helper functions
```

## 🚀 Getting Started

### Prerequisites

- Android Studio Giraffe or newer.
- JDK 17 or higher.
- A Firebase project with Firestore and Storage enabled.
- A Gemini API Key from [Google AI Studio](https://aistudio.google.com/).

### Setup Instructions

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-repo/kalavidara-balaga.git
   ```

2. **Add Firebase:**
   - Download `google-services.json` from your Firebase Console.
   - Place it in the `app/` directory.

3. **Configure API Keys:**
   - Open your `local.properties` file in the root directory.
   - Add your Gemini API key:
     ```properties
     GEMINI_API_KEY=YOUR_API_KEY_HERE
     ```

4. **Build & Run:**
   - Sync the project with Gradle files.
   - Run the app on an emulator or physical device.

## 🤝 Contributing

Contributions are what make the open-source community such an amazing place to learn, inspire, and create. Any contributions you make are **greatly appreciated**.

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📜 License

Distributed under the MIT License. See `LICENSE` for more information.

---
*Created with ❤️ to preserve the Folk Culture of Karnataka.*
