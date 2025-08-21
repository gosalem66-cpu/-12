# 💳 Wallet App (Prototype)

محفظة إلكترونية متكاملة (نسخة أولية) مع: تسجيل الدخول، شحن رصيد، تحويل، دفع فواتير، التحقق عبر OTP (SMS).

---

## 📂 الملفات

### 1. `index.html`
```html
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>المحفظة الإلكترونية</title>
  <style>
    body { font-family: Tahoma, sans-serif; background:#f5f5f5; margin:0; padding:0; }
    .container { max-width:600px; margin:20px auto; background:#fff; padding:20px; border-radius:12px; box-shadow:0 0 10px rgba(0,0,0,0.1); }
    h2 { text-align:center; color:#333; }
    input, select, button { width:100%; padding:10px; margin:8px 0; border-radius:6px; border:1px solid #ccc; }
    button { background:#007bff; color:#fff; border:none; cursor:pointer; }
    button:hover { background:#0056b3; }
  </style>
</head>
<body>
  <div class="container">
    <h2>لوحة المحفظة</h2>
    <p>رصيدك الحالي: <span id="balance">0</span> جنيه</p>

    <h3>🔄 تحويل أموال</h3>
    <input type="text" id="toPhone" placeholder="رقم الهاتف المستلم">
    <input type="number" id="amount" placeholder="المبلغ">
    <button onclick="startTransfer()">تحويل</button>

    <h3>💰 شحن رصيد</h3>
    <input type="number" id="rechargeAmount" placeholder="المبلغ">
    <button onclick="startRecharge()">شحن</button>

    <h3>💡 دفع فواتير</h3>
    <select id="billType">
      <option value="electricity">كهرباء</option>
      <option value="internet">إنترنت</option>
      <option value="water">مياه</option>
    </select>
    <input type="text" id="billAccount" placeholder="رقم الحساب">
    <input type="number" id="billAmount" placeholder="المبلغ">
    <button onclick="startBillPayment()">دفع</button>

    <div id="otpSection" style="display:none;">
      <h3>✅ أدخل كود التحقق</h3>
      <input type="text" id="otpInput" placeholder="رمز OTP">
      <button onclick="verifyOTP()">تأكيد</button>
    </div>

    <p id="status"></p>
  </div>

  <script>
    let currentAction = null;
    let otpCode = null;

    function sendOTP(phone) {
      fetch("http://localhost:3000/send-otp", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ phone })
      }).then(res => res.json()).then(data => {
        if(data.success){
          otpCode = data.otp; // للتجارب فقط (في الإنتاج لا نظهر الكود)
          document.getElementById("status").innerText = "تم إرسال كود التحقق إلى هاتفك.";
          document.getElementById("otpSection").style.display = "block";
        }
      });
    }

    function startTransfer(){
      currentAction = "transfer";
      sendOTP(document.getElementById("toPhone").value);
    }

    function startRecharge(){
      currentAction = "recharge";
      sendOTP("+201234567890"); // رقم المستخدم
    }

    function startBillPayment(){
      currentAction = "bill";
      sendOTP("+201234567890");
    }

    function verifyOTP(){
      const entered = document.getElementById("otpInput").value;
      if(entered === otpCode){
        document.getElementById("status").innerText = `✔ العملية (${currentAction}) تمت بنجاح.`;
        document.getElementById("otpSection").style.display = "none";
      } else {
        document.getElementById("status").innerText = "❌ كود غير صحيح";
      }
    }
  </script>
</body>
</html>
```

---

### 2. `server.js` (Node.js + Express + Twilio)
```js
const express = require("express");
const bodyParser = require("body-parser");
const cors = require("cors");
const twilio = require("twilio");
require("dotenv").config();

const app = express();
app.use(cors());
app.use(bodyParser.json());

const client = twilio(process.env.TWILIO_SID, process.env.TWILIO_AUTH_TOKEN);

// إرسال OTP
app.post("/send-otp", async (req, res) => {
  const { phone } = req.body;
  const otp = Math.floor(100000 + Math.random() * 900000).toString();

  try {
    await client.messages.create({
      body: `رمز التحقق الخاص بك هو: ${otp}`,
      from: process.env.TWILIO_PHONE,
      to: phone
    });
    res.json({ success: true, otp });
  } catch (err) {
    console.error(err);
    res.json({ success: false });
  }
});

app.listen(3000, () => console.log("🚀 Server running on port 3000"));
```

---

### 3. `.env` (بيانات حساسة)
```ini
TWILIO_SID=your_twilio_sid
TWILIO_AUTH_TOKEN=your_twilio_auth_token
TWILIO_PHONE=+1234567890
```

---

## 🚀 التشغيل
1. ثبّت الحزم:
   ```bash
   npm install express body-parser cors twilio dotenv
   ```
2. ضع بيانات Twilio في `.env`.
3. شغل السيرفر:
   ```bash
   node server.js
   ```
4. افتح `index.html` في المتصفح.

---

⚠️ ملاحظة: الكود أعلاه **للتجارب فقط**، في الإصدار النهائي لا يتم إعادة الـ OTP للواجهة وإنما يرسل فقط للهاتف.
