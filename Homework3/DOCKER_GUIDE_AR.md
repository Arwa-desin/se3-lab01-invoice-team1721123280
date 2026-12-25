# مهمة الطالبة الرابعة — Docker والتشغيل

## الملفات المضافة
- `Dockerfile`: مرحلتان؛ بناء المشروع باستخدام Maven وJava 17 ثم تشغيل `books-api.jar` باستخدام Java 17 بحساب غير root.
- `docker-compose.yml`: يبني الصورة وينشر المنفذ 8080.
- `.dockerignore`: يستبعد الملفات غير اللازمة من محتوى البناء.
- `scripts/test-docker-api.sh`: فحص اختياري لسبعة طلبات API حقيقية عبر التطبيق المشغّل.
- هذا الدليل: خطوات التشغيل والصورة والرفع.

لم تتغير ملفات Java أو pom.xml أو README.md أو صورة CI الموجودة. ملف README الأصلي ينتهي بكتلة أوامر غير مغلقة؛ أخبري الطالبة الخامسة لتستكمل توثيقها، ولا تستبدليه بهذا الدليل.

## 1. التشغيل على جهازك
1. ثبّتي Docker Desktop وافتحيه. على Windows فعّلي WSL 2 إذا طلبه المثبّت.
2. فكّي ضغط الأرشيف وادخلي مجلد `Homework3` الذي يحتوي `pom.xml` و`Dockerfile`.
3. افتحي الطرفية من داخل هذا المجلد وشغّلي:

```bash
docker compose up --build
```

لا تحتاجين تثبيت Java أو Maven على جهازك؛ Docker يبني المشروع داخله. أول تشغيل يحتاج الإنترنت لتنزيل الصور والمكتبات. انتظري ظهور `Started BooksApiApplication`، واتركي هذه النافذة مفتوحة.

إذا كان المنفذ 8080 مستخدماً، أوقفي البرنامج الذي يستخدمه أو غيّري الربط في Compose إلى `"8081:8080"`، واستخدمي 8081 في طلباتك.

## 2. اختبار API وأخذ الصورة الثانية
افتحي نافذة طرفية ثانية داخل `Homework3`. على Windows استخدمي `curl.exe` (وليس اختصار curl في PowerShell):

```powershell
docker compose ps
curl.exe -i http://localhost:8080/api/books
```

المتوقع: الخدمة بحالة `Up` أو `running`، والرد `HTTP/1.1 200` مع قائمة JSON (قد تكون `[]` قبل إضافة أي كتاب).

لإضافة كتاب بسهولة في PowerShell:

```powershell
$book = @{ title = "Docker Test Book"; author = "Homework3 Team"; isbn = "9780000000001"; publishedYear = 2026 } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/books -ContentType "application/json" -Body $book
curl.exe -i http://localhost:8080/api/books
```

على macOS / Linux أو Git Bash:

```bash
docker compose ps
curl -i http://localhost:8080/api/books
curl -i -X POST http://localhost:8080/api/books -H 'Content-Type: application/json' --data '{"title":"Docker Test Book","author":"Homework3 Team","isbn":"9780000000001","publishedYear":2026}'
curl -i http://localhost:8080/api/books
```

**الصورة الثانية المطلوبة:** خذي لقطة حقيقية تظهر `docker compose ps` مع الخدمة قيد التشغيل، وطلب GET مع `200` والكتاب المضاف. احفظيها باسم `screenshots/docker-running.png` وأرسليها للطالبة الخامسة لتربطها في README. لا تستخدمي صورة CI مكانها.

### الاختبار الآلي الاختياري
بعد تشغيل Docker، من Git Bash أو Linux / macOS وبوجود curl:

```bash
bash scripts/test-docker-api.sh
```

يفحص GET (200)، إضافة كتاب (201)، GET (200)، عنوان فارغ (400)، مؤلف فارغ (400)، حذف الكتاب الذي أضافه الاختبار (204)، ثم محاولة حذفه مجدداً (404). لا يحذف كتب زميلاتك. المتوقع ظهور رسالة PASS بعد نجاح الطلبات السبعة. إذا غيّرت المنفذ:

```bash
BASE_URL=http://localhost:8081 bash scripts/test-docker-api.sh
```

## 3. إيقاف التطبيق
من النافذة الثانية:

```bash
docker compose down
```

الكتب مخزنة في الذاكرة وفق مشروع الفريق؛ تفقد عند إعادة تشغيل التطبيق. هذا ليس خللاً في Docker.

## 4. الرفع إلى مستودع الفريق على GitHub دون حذف عملهن
### من الموقع — الطريقة الأبسط
1. افتحي مستودع الفريق نفسه ثم مجلد `Homework3`، وليس صفحة المستودع الرئيسية.
2. اختاري `Add file` ثم `Upload files`.
3. ارفعي الملفات الجديدة فقط: `Dockerfile` و`docker-compose.yml` و`.dockerignore` و`DOCKER_GUIDE_AR.md`. أظهري الملفات المخفية إذا لم يظهر `.dockerignore`.
4. اكتبي رسالة `Add Docker setup for Homework3` ثم اختاري `Commit changes`، أو ارفعي على فرع جديد وافتحي Pull Request إذا كان الفريق يستخدم ذلك.
5. لإنشاء المجلد `scripts` من الموقع: داخل `Homework3` اختاري `Add file` ثم `Create new file`، اكتبي الاسم `scripts/test-docker-api.sh`، والصقي محتوى الملف المرفق نفسه، ثم احفظي التعديل.
6. بعد الاختبار على جهازك، افتحي `Homework3/screenshots` وارفعي `docker-running.png` دون استبدال `ci-success.png`.

لا ترفعي ZIP نفسه بدلاً من الملفات، ولا تحذفي Homework3، ولا تستبدلي ملفات Java أو README الخاصة بزميلاتك. إن لم يظهر زر الرفع، تطلبين من صاحبة المستودع إضافتك كمتعاونة أو ترسلين لها الملفات لترفعها.

### إذا تستخدمين Git على جهازك
من نسخة حديثة للمستودع الجماعي، انسخي الملفات الجديدة إلى `Homework3` ثم نفّذي من جذر المستودع:

```bash
git status
git add Homework3/Dockerfile Homework3/docker-compose.yml Homework3/.dockerignore Homework3/DOCKER_GUIDE_AR.md Homework3/scripts/test-docker-api.sh
git commit -m "Add Docker setup for Homework3"
git push
```

بعد أخذ الصورة:

```bash
git add Homework3/screenshots/docker-running.png
git commit -m "Add Docker API verification screenshot"
git push
```

إذا رفض Git الرفع بسبب تعديلات جديدة من الفريق، لا تستخدمي force push؛ حدّثي نسختك بالتنسيق مع صاحبة المستودع قبل المحاولة مجدداً.

## حالة التحقق
- نجح `mvn -B package` وتم إنتاج `target/books-api.jar`.
- نجح `docker compose config` وتم التحقق من ربط 8080 وإعداد البناء.
- نجح فحص صياغة سكربت الاختبار بـ `bash -n`.
- شُغّل ملف JAR مباشرة باستخدام Java على المنفذ 18080، ونجحت الطلبات السبعة بالقيم 200 و201 و200 و400 و400 و204 و404. **هذا ليس اختباراً عبر Docker.**
- تعذّر تشغيل محرك Docker هنا لأن بيئة الإعداد لا تدعم شبكة Docker المطلوبة (`iptables: Protocol not supported`). لذلك لم يتم التحقق من بناء الصورة أو استجابة التطبيق داخل حاوية، ولم تُنشأ صورة ثانية مزيفة.
- المتبقي لكِ: تنفيذ `docker compose up --build` على جهازكِ، اختبار الطلبات، وأخذ `screenshots/docker-running.png`.
- تم التأكد من تطابق جميع الملفات الأصلية الخمسة عشر في Homework3 مع النسخة المرفوعة؛ أُضيفت ملفات مهمتكِ فقط.
