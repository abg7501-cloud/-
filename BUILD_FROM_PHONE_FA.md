# ساخت APK GeoShare فقط با گوشی

این پروژه یک starter است و این گردش‌کار، ساخت APK را روی GitHub Actions انجام می‌دهد؛ لازم نیست Android Studio روی گوشی نصب شود. برای دانلود APK باید یک حساب GitHub و پروژه Firebase خودتان را داشته باشید.

## پیش‌نیازها
- حساب GitHub با دسترسی ایجاد repository و اجرای GitHub Actions
- پروژه Firebase و فایل `google-services.json` که برای Android app با شناسه `com.example.geoshare` ساخته شده باشد
- فعال‌کردن Email/Password در Firebase Authentication
- کلید Google Maps API محدودشده به همین شناسه برنامه و Android SHA-1/SHA-256

## راه‌اندازی با مرورگر گوشی
1. فایل ZIP را از حالت فشرده خارج کنید.
2. در مرورگر گوشی وارد GitHub شوید و یک repository جدید و خالی بسازید.
3. فایل‌های داخل پوشه `GeoShare-unified-starter` را در ریشه repository بارگذاری کنید؛ پوشه مخفی `.github` را هم حتماً بارگذاری کنید. اگر رابط بارگذاری وب پوشه مخفی را نشان نمی‌دهد، از گزینه Upload files استفاده کنید و مطمئن شوید فایل `.github/workflows/android-apk.yml` در repository وجود دارد.
4. در repository به `Settings > Secrets and variables > Actions > New repository secret` بروید.
5. Secret با نام `GOOGLE_SERVICES_JSON_BASE64` بسازید. محتوای فایل `google-services.json` را در دستگاه/ابزار امن خودتان به Base64 تبدیل کنید و خروجی را به‌عنوان مقدار secret قرار دهید. خود فایل یا محتوای آن را در چت یا repository عمومی قرار ندهید.
6. Secret دوم با نام `MAPS_API_KEY` بسازید و کلید محدودشده Google Maps را وارد کنید.
7. به `Actions` بروید، workflow با نام `Build GeoShare APK` را باز کنید و `Run workflow` را بزنید.
8. اگر ساخت موفق شد، در صفحه اجرای workflow بخش `Artifacts` فایل `GeoShare-debug-apk` را دریافت کنید. APK را روی گوشی نصب کنید؛ ممکن است Android اجازه نصب از همان مرورگر/مدیر فایل را بخواهد.

## نکته‌های امنیتی
- `google-services.json` و کلید Maps را عمومی نکنید. کلید Maps را در Google Cloud به Android app و APIهای موردنیاز محدود کنید.
- این workflow یک **debug APK** می‌سازد، نه نسخه امضاشده برای انتشار در فروشگاه.
- اگر Firebase secret تنظیم نشود، build عمداً متوقف می‌شود.
- این starter هنوز نسخه کامل محصول نیست: تأیید ایمیل در هر بار ورود enforce نشده، تأیید موبایل به UI وصل نیست، مجوزهای runtime موقعیت و اشتراک زنده پس‌زمینه کامل نیستند، و تست امنیتی/دستگاهی انجام نشده است.
- موقعیت مکانی فقط باید با رضایت روشن هر عضو فعال شود و هر فرد بتواند آن را لغو کند.
