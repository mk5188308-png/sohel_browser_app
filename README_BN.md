# SOHEL VAI BROWSER — GitHub থেকে APK তৈরি ও ডাউনলোড

এই ZIP-এর ভেতরের ফাইলগুলো GitHub Repository-এর Root-এ আপলোড করবেন। ZIP ফাইলটিকে একক ফাইল হিসেবে আপলোড করবেন না; Extract করে ভেতরের সব ফাইল ও ফোল্ডার আপলোড করবেন।

## কোন ফোল্ডার কী কাজে লাগবে

- `android-app/` — আপনার Android Browser-এর মূল Source Code।
- `github-browser-only/` — Browser-এর Logo ও GitHub সংক্রান্ত নোট।
- `.github/workflows/android-build.yml` — GitHub Actions দিয়ে APK বানানোর নির্দেশনা।

## Android Studio ছাড়াই APK ডাউনলোড

১. GitHub-এ Repository তৈরি করে এই ZIP-এর ভেতরের সব ফাইল Root-এ আপলোড করুন।
২. GitHub Repository-এর **Actions** ট্যাব খুলুন।
৩. **Build SOHEL VAI Browser APK** workflow-এর সর্বশেষ সফল Run খুলুন।
৪. নিচের **Artifacts** থেকে `SOHEL-VAI-BROWSER-APK` ডাউনলোড করুন।
৫. ZIP Extract করলে `app-debug.apk` পাবেন। সেটি Android ফোনে খুলে Install করুন।

স্থায়ী ডাউনলোড লিংকের জন্য GitHub-এ `v2.0.1`-এর মতো একটি Tag/Release তৈরি ও Push করলে Workflow সফল হওয়ার পর Releases-এ APK যুক্ত হবে।

## জরুরি কথা

GitHub Android Source Code-কে সরাসরি ইনস্টল করে না। GitHub Actions আগে Source Code Compile করে APK বানায়; এরপর আপনি APK ডাউনলোড করে ফোনে Install করবেন। এই পদ্ধতিতে Android Studio আলাদা করে ব্যবহার করতে হবে না। প্রথম Build কয়েক মিনিট সময় নিতে পারে।

এই ZIP-এ Admin Panel, Worker source ও User Panel JavaScript রাখা হয়নি; সেগুলো আলাদা private deployment-এ থাকবে।
