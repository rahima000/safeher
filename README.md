# SafeHer 🛡️👩‍💻

SafeHer is a native Android application built using Kotlin, designed to serve as a comprehensive safety and empowerment platform for women. The application bridges the gap between psychological safety requirements and robust engineering to deliver trauma-informed user experiences during high-stress scenarios.

## 🚀 Key Features & UX Framework

*   **Emergency Service Mapping:** Leverages live geolocation to instantly point users to the nearest police stations, hospitals, and designated safe spaces.
*   **Secure Evidence Vault:** Built with strict privacy heuristics to allow safe documentation and storage of critical incidents.
*   **Educational Repository:** Clean, distraction-free layouts delivering information on gender-based violence (GBV), legal rights, self-defense, and mental health.

## 🧠 The UX & Engineering Intersection

### 1. Trauma-Informed Design (Psychology Focus)
When a user opens an emergency app, they may be experiencing high cognitive load or panic. SafeHer implements critical UX design heuristics to address this:
*   **Reduced Interaction Friction:** Maximized tap targets for emergency triggers so users don't struggle with fine-motor control under stress.
*   **Discreet Visual Hierarchy:** High contrast where needed for immediate action, but built with privacy features to protect user data from third-party sight.

### 2. Technical Implementation (Software Engineering Focus)
*   **Language:** 100% Kotlin for fast, optimized, native Android performance.
*   **Architecture:** Clean architecture principles separating the data layers from the UI layers, ensuring scalability for media uploads and maps integration.
*   **Media Cloud Integration:** Explored Cloudinary onboarding structures (`cloudinary_onboarding.kt`) to ensure seamless, secure image and evidence hosting.
*   
📊 Code-to-Insight Highlight: Secure Evidence UploadsThe User Pain Point (Psychology): During field analysis, users expressed deep anxiety regarding phone confiscation or device destruction by perpetrators. Traditional local storage exposes evidence to being deleted manually from the phone's gallery.The UX Design Principle (Feedback Loops): Users under high stress require immediate, unambiguous feedback loops confirming that their data is permanent and completely invisible to local snooping.The Engineering Solution (cloudinary_onboarding.kt): I built a native Kotlin upload pipeline that securely offloads media assets off the device memory directly into private, authenticated Cloudinary cloud storage buckets via signed API payloads.The UX Result: As soon as an asset hits the pipeline, the local phone gallery remains clean (discretion), while the interface fires an instantaneous, calming "Saved Securely" notification banner—satisfying the psychological need for certainty under duress.
