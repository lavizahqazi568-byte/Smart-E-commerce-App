# Lavizah — Smart E-Commerce Android App

**"Where Cute Meets Royal"** — A Kotlin + Jetpack Compose Material 3 Android application built for [lavizah.com](https://lavizah.com), styled with a lavender, lilac, and royal purple palette (`#7B3FA0`, `#B57EDC`, `#F3ECFA`).

## Key Features
- **Customer Shopping**: Home showcase (Featured Collections, Picked For You, New Arrivals), category browsing (Outfits & Clothing, Jewellery, Cosmetics, Gifts, Hair Accessories), search & sort, product detail variants, wishlist, cart with promo codes (`ROYAL10`, `LAVIZAH15`), and checkout (COD, Card, JazzCash/Easypaisa).
- **Order Tracking**: 5-step order status timeline (`Placed → Confirmed → Packed → Shipped → Delivered`) with courier & tracking number display.
- **AI Shopping Stylist & Support**: Grounded `gpt-4o-mini` assistant with catalog recommendation cards and human support escalation.
- **Admin Portal** (Demo PIN: `1234`):
  - Automated KPIs & Daily/Weekly/Monthly sales charts
  - AI Profit & Benefit Analysis (`OpenAiService`)
  - Full Product CRUD with Gallery image picker & persistent local storage (`LavizahStorage`)
  - Order status & courier tracking assignment

## Setup
1. Open `d:\Android` in Android Studio.
2. Add your OpenAI key in `local.properties` (gitignored):
   ```properties
   OPENAI_API_KEY=your_key_here
   ```
3. Build & run `:app` or execute unit tests:
   ```bash
   ./gradlew assembleDebug testDebugUnitTest
   ```
