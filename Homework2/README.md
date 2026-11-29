# نظام إدارة الطلبات باستخدام أنماط التصميم (Homework 2)

## 1. طريقة التشغيل
1. استنساخ المستودع من GitHub:
   ```bash
   git clone [https://github.com/Arwa-desin/se3-lab01-invoice-team1721123280.git](https://github.com/Arwa-desin/se3-lab01-invoice-team1721123280.git)
   ```
2. فتح المشروع في **Visual Studio Code** (مع تثبيت إضافة *Extension Pack for Java*) أو **IntelliJ IDEA** والانتقال إلى مجلد `Homework2`.
3. التأكد من توفر **JDK 17** أو أحدث.
4. تشغيل الكلاس الرئيسي `Main.java` الموجود داخل `Homework2/src`.
5. استخدام القائمة النصية في سطر الأوامر (من `1` إلى `8`):
   - `(1)` إنشاء طلب
   - `(2)` اختيار طريقة الدفع (بطاقة مصرفية، الدفع عند الاستلام، PayPal)
   - `(3)` دفع
   - `(4)` شحن
   - `(5)` تسليم
   - `(6)` إلغاء
   - `(7)` عرض الحالة
   - `(8)` خروج

---

## 2. جدول الأنماط الخمسة

| اسم النمط | الكلاسات / الواجهات المشاركة | مكان الكود (اسم الملف) | المشكلة التي حلّها |
| :--- | :--- | :--- | :--- |
| **State Pattern** | `OrderState`, `Order`, `PendingState`, `PaidState`, `ShippedState`, `DeliveredState`, `CancelledState` | `src/state/OrderState.java`, `src/state/Order.java`, `src/state/PendingState.java`, `src/state/PaidState.java`, `src/state/ShippedState.java`, `src/state/DeliveredState.java`, `src/state/CancelledState.java` | إدارة دورة حياة الطلب ومنع الانتقالات غير المسموحة (مثل شحن طلب مُسلّم) مع طباعة رسالة خطأ واضحة دون تداخل شروط `if/else` معقدة. |
| **Strategy Pattern** | `PaymentStrategy`, `CardPayment`, `CashOnDelivery`, `PaymentContext`, `StrategyDemo` | `src/strategy/PaymentStrategy.java`, `src/strategy/CardPayment.java`, `src/strategy/CashOnDelivery.java`, `src/strategy/PaymentContext.java`, `src/strategy/StrategyDemo.java` | تبديل طريقة الدفع لنفس الطلب وقت التشغيل بمرونة وإضافة طرق دفع جديدة مستقبلاً دون استخدام `if/else` أو `switch` داخل كود تنفيذ الدفع. |
| **Adapter Pattern** | `ExternalPayPalLib`, `PayPalAdapter`, `PaymentStrategy` | `src/adapter/ExternalPayPalLib.java`, `src/adapter/PayPalAdapter.java` | دمج مكتبة PayPal الخارجية ذات الواجهة المختلفة (`makeTransaction`) مع واجهة الدفع المتوقعة في النظام (`PaymentStrategy`) دون تعديل المكتبة الخارجية. |
| **Decorator Pattern** | `OrderService`, `BasicOrderService`, `OrderServiceDecorator`, `LoggingOrderService`, `CachingOrderService`, `DecoratorDemo` | `src/decorator/OrderService.java`, `src/decorator/BasicOrderService.java`, `src/decorator/OrderServiceDecorator.java`, `src/decorator/LoggingOrderService.java`, `src/decorator/CachingOrderService.java`, `src/decorator/DecoratorDemo.java` | إضافة ميزتي التسجيل (**Logging**) والتخزين المؤقت (**Caching**) إلى خدمة الطلبات ديناميكياً دون تعديل الكلاس الأصلي `BasicOrderService`. |
| **Facade Pattern** | `CheckoutFacade`, `InventoryService`, `ShippingService`, `NotificationService` | `src/facade/CheckoutFacade.java`, `src/facade/InventoryService.java`, `src/facade/ShippingService.java`, `src/facade/NotificationService.java` | تبسيط عملية الشراء المعقدة بواجهة موحدة (`placeOrder()`) تنسق فحص المخزون والدفع والشحن والإشعار وتحدث حالة الطلب باستدعاء واحد فقط من `Main`. |

### شرح تطبيق الأنماط في المشروع
- **State Pattern:** طُبّق في حزمة `state` لإدارة حالات الطلب (`Pending` → `Paid` → `Shipped` → `Delivered` أو `Cancelled`). اخترناه لأن سلوك العمليات (`pay`, `ship`, `deliver`, `cancel`) يتغير جذرياً حسب الحالة الحالية للطلب، مما يفصل منطق كل حالة في كلاس مستقل ويمنع الانتقالات غير المسموحة تلقائياً.
- **Strategy Pattern:** طُبّق في حزمة `strategy` عبر الواجهة `PaymentStrategy` والكلاس `PaymentContext` مع دالة التبديل `setPaymentStrategy(...)`. اخترناه لتغليف كل طريقة دفع في كلاس مستقل، بحيث يمكن تغيير طريقة الدفع لنفس الطلب وقت التشغيل أو إضافة طرق جديدة مستقبلاً دون تعديل كود التنفيذ أو اللجوء إلى `if/else` و`switch`.
- **Adapter Pattern:** طُبّق في حزمة `adapter` عبر كلاس `PayPalAdapter` الذي يغلف المكتبة الخارجية `ExternalPayPalLib`. اخترناه لأن المكتبة الخارجية توفر الدالة `makeTransaction(double value, String currency)` بواجهة غير متوافقة مع واجهة النظام `pay(double amount)` ولا يجوز تعديلها، فقام المحوّل بالترجمة بينهما ليصبح PayPal استراتيجية دفع ثالثة بشكل شفاف.
- **Decorator Pattern:** طُبّق في حزمة `decorator` عبر الواجهة `OrderService` والكلاس الأساسي `BasicOrderService` والمغلف المجرّد `OrderServiceDecorator` الذي ترث منه `LoggingOrderService` و`CachingOrderService`. اخترناه لأنه يتيح تغليف الكائن الأصلي بطبقات وظيفية إضافية وقت التشغيل دون تعديل شيفرة الكلاس الأصلي، تحقيقاً لمبدأ الفتح للتوسيع والإغلاق للتعديل (*Open/Closed Principle*).
- **Facade Pattern:** طُبّق في حزمة `facade` عبر كلاس `CheckoutFacade` بدالة واحدة `placeOrder()`. اخترناه لعزل `Main` عن تفاصيل التعامل المباشر مع الخدمات الفرعية (`InventoryService` و`ShippingService` و`NotificationService`) وتقليل الترابط بين مكونات النظام.

### الفرق بين Strategy و Adapter في مشروعنا
- **Strategy Pattern:** يركّز على **تبديل الخوارزمية أو السلوك** وقت التشغيل بين عدة خيارات متكافئة (البطاقة المصرفية، الدفع عند الاستلام، PayPal)، وكلها تلتزم منذ البداية بنفس الواجهة الموحدة `PaymentStrategy`.
- **Adapter Pattern:** يركّز على **حل عدم توافق الواجهات** مع مكون جاهز لا يمكن تعديله (`ExternalPayPalLib`)؛ حيث يغلفه ويحوّل واجهته (`makeTransaction`) إلى الواجهة التي يتوقعها النظام (`PaymentStrategy`).
- **التكامل بينهما في المشروع:** قام `PayPalAdapter` بدور الجسر لجعل المكتبة الخارجية متوافقة مع `PaymentStrategy`، وبفضل ذلك استطاع `Strategy` التعامل مع `PayPalAdapter` كأي استراتيجية دفع أخرى دون معرفة تفاصيل المكتبة الخارجية.

---

## 3. مخطط UML Class Diagram

![UML Class Diagram](screenshots/uml_diagram.png)

*(يوضح المخطط جميع الكلاسات والواجهات والعلاقات للأنماط الخمسة مع الإشارة إلى اسم كل نمط على جزئه)*

---

## 4. مثال التشغيل (Screenshots)

### سيناريو ناجح كامل — الدفع بالبطاقة المصرفية (Card Payment)
![Card Payment Scenario](screenshots/run_card.png)

### سيناريو ناجح كامل — الدفع عند الاستلام (Cash on Delivery)
![Cash on Delivery Scenario](screenshots/run_cod.png)

### سيناريو ناجح كامل — الدفع عبر PayPal (عبر Adapter)
![PayPal Scenario](screenshots/run_paypal.png)

### سيناريو محاولة انتقال ممنوعة (توضيح عمل State Pattern)
![Invalid State Transition](screenshots/run_invalid_state.png)

### اختبار نمط Decorator (Logging و Caching)
![Logging and Caching Test](screenshots/logging_caching-test.png)

---

## 5. بيانات المجموعة

- **رقم المجموعة:** `15`

| الاسم الثلاثي | الرقم الجامعي | حساب GitHub |
| :--- | :--- | :--- |
| بتول حسن اليونس | `1722198938` | `@batoul351` |
| إيمان محمد نور الشنبور | `1722166936` | `@eman2005sha` |
| لجين محمد غياث القاضي | `1720068600` | `@Lujainki` |
| عائشة عبد المعين الطويل | `1722197259` | `@Aisha765` |
| أروى حفيظ عماد | `1721123280` | `@Arwa-desin` |
