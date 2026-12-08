# STK Terminal — স্বতন্ত্র Android অ্যাপ

এটা একটা আলাদা, হালকা Android Studio প্রজেক্ট। এর ভেতরে শুধু একটা WebView
আছে যেটা সরাসরি আপনার আসল Netlify সাইটের `terminal.js` লোড করে — একই
পাসওয়ার্ড/লগইন/কমান্ড সিস্টেম সমেত। **আপনার web app-এর একটা লাইনও বদলানো
হয়নি।** ভিডিও/সোশ্যাল অংশের কিছুই এখানে নেই, শুধু টার্মিনাল।

## এক নজরে

- `app/src/main/java/com/stk/terminal/MainActivity.kt` — WebView সেটআপ
- `app/src/main/res/values/strings.xml` — ডিফল্ট সাইটের ঠিকানা
- স্ক্রিনে কিছুক্ষণ চেপে ধরলে (long-press) ওপরে একটা ঠিকানা-বার আসবে, সেখান
  থেকে অ্যাপ রিবিল্ড না করেই সাইটের ঠিকানা বদলানো যাবে (useful যদি Netlify
  deploy preview-র ঠিকানা বদলায়)

## Android Studio-তে খোলা ও APK বানানো

1. Android Studio খুলুন → **Open** → এই ফোল্ডারটা (`StkTerminalApp`) বেছে নিন।
2. প্রথমবার খুললে Android Studio নিজে থেকেই Gradle sync করবে, দরকারি
   Gradle আর SDK টুলস নামাবে (ইন্টারনেট লাগবে, একটু সময় নেবে)।
3. Sync শেষ হলে উপরে ডান দিকে ▶ (Run) বাটনে চাপুন, বা মেনু থেকে
   **Build → Build Bundle(s) / APK(s) → Build APK(s)**।
4. Build শেষ হলে "locate" লিংকে চাপলে `app/build/outputs/apk/debug/app-debug.apk`
   ফাইলটা পাবেন — এটাই আপনার ফোনে ইনস্টল করার APK।

## সাইটের ঠিকানা বদলানো

`app/src/main/res/values/strings.xml`-এ `default_site_url` বদলে দিন, অথবা
অ্যাপ চালু করে স্ক্রিনে চেপে ধরে ঠিকানা-বার থেকে বদলান (রিবিল্ড লাগবে না)।

## কম্পিউটার ছাড়া, শুধু ফোন (Termux) দিয়ে বিল্ড করা

এই প্রজেক্টে একটা `.github/workflows/build.yml` ফাইল আছে, যেটা GitHub-এর
নিজের সার্ভারে (বিনামূল্যে) আসল কম্পাইলের কাজটা করে দেয়। আপনার ফোন শুধু
কোড পাঠাবে।

1. **GitHub অ্যাকাউন্ট বানান** (phone browser দিয়ে): `github.com` → Sign up।
2. **নতুন খালি রিপো বানান**: লগইন করে উপরে ডানে `+` → `New repository` →
   নাম দিন (যেমন `stk-terminal-app`) → **খালি** রাখুন (README/gitignore
   যোগ করবেন না) → Create।
3. **Personal Access Token বানান** (push করতে লাগবে): প্রোফাইল ছবি →
   Settings → নিচে স্ক্রল করে Developer settings → Personal access tokens →
   Tokens (classic) → Generate new token → scope-এ `repo` টিক দিন →
   Generate → টোকেনটা কপি করে রাখুন (একবারই দেখাবে)।
4. **Termux-এ প্রজেক্ট আপলোড করুন:**
   ```
   termux-setup-storage
   pkg install git -y
   cd ~/storage/downloads
   unzip StkTerminalApp.zip
   cd StkTerminalApp
   git init
   git add -A
   git commit -m "first build"
   git branch -M main
   git remote add origin https://<আপনার-ইউজারনেম>:<টোকেন>@github.com/<আপনার-ইউজারনেম>/stk-terminal-app.git
   git push -u origin main
   ```
   `<আপনার-ইউজারনেম>` আর `<টোকেন>` নিজের মতো বসান।
5. Push হলেই GitHub নিজে থেকে বিল্ড শুরু করবে। ব্রাউজারে রিপোর **Actions**
   ট্যাবে গিয়ে দেখুন (সবুজ টিক মানে সফল, লাল X মানে এরর — এরর হলে ওই
   পেজের লেখা আমাকে পাঠান)।
6. বিল্ড শেষ হলে ওই Actions রান-এর পাতায় নিচে **Artifacts** অংশে
   `stk-terminal-debug-apk` নামে একটা জিপ পাবেন, ডাউনলোড করুন — ওর ভেতরে
   `app-debug.apk`, সেটাই ইনস্টল করার ফাইল।

## সীমাবদ্ধতা

- এই অ্যাপ ইন্টারনেট ছাড়া কাজ করবে না — এটা লাইভ সাইট থেকেই terminal.js আর
  পাসওয়ার্ড-চেক লোড করে।
- Termux bridge (`stk connect`) এই অ্যাপের ভেতর থেকেও আগের মতোই কাজ করবে,
  কারণ এটা একই terminal.js, শুধু আলাদা একটা শেলের (Android app) ভেতরে
  দেখানো হচ্ছে।
