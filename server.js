const express = require("express");
const bodyParser = require("body-parser");
const cors = require("cors");
require("dotenv").config();
const twilio = require("twilio");

const app = express();
app.use(cors());
app.use(bodyParser.json());

// Twilio client
const client = twilio(process.env.TWILIO_ACCOUNT_SID, process.env.TWILIO_AUTH_TOKEN);

// قاعدة بيانات بسيطة (مؤقتة) في الذاكرة
let users = {}; // { email: { phone, balance, otp } }

// ✅ تسجيل مستخدم جديد
app.post("/register", (req, res) => {
  const { email, phone } = req.body;
  if (users[email]) {
    return res.status(400).json({ error: "الحساب موجود مسبقًا" });
  }
  users[email] = { phone, balance: 0, otp: null };
  res.json({ message: "تم التسجيل بنجاح" });
});

// ✅ إرسال OTP
app.post("/send-otp", async (req, res) => {
  const { email } = req.body;
  if (!users[email]) return res.status(404).json({ error: "الحساب غير موجود" });

  const otp = Math.floor(100000 + Math.random() * 900000).toString();
  users[email].otp = otp;

  try {
    await client.messages.create({
      body: `رمز التحقق لمحفظتك هو: ${otp}`,
      from: process.env.TWILIO_PHONE,
      to: users[email].phone
    });
    res.json({ message: "تم إرسال OTP للهاتف" });
  } catch (err) {
    res.status(500).json({ error: "خطأ في إرسال الرسالة" });
  }
});

// ✅ التحقق من OTP
app.post("/verify-otp", (req, res) => {
  const { email, otp } = req.body;
  if (users[email]?.otp === otp) {
    users[email].otp = null;
    res.json({ message: "تم التحقق بنجاح" });
  } else {
    res.status(400).json({ error: "كود غير صحيح" });
  }
});

// ✅ شحن الرصيد
app.post("/topup", (req, res) => {
  const { email, amount } = req.body;
  if (!users[email]) return res.status(404).json({ error: "الحساب غير موجود" });
  users[email].balance += amount;
  res.json({ balance: users[email].balance });
});

// ✅ تحويل الأموال
app.post("/transfer", (req, res) => {
  const { from, to, amount } = req.body;
  if (!users[from] || !users[to]) return res.status(404).json({ error: "حساب غير موجود" });
  if (users[from].balance < amount) return res.status(400).json({ error: "رصيد غير كافي" });

  users[from].balance -= amount;
  users[to].balance += amount;
  res.json({ fromBalance: users[from].balance, toBalance: users[to].balance });
});

// ✅ دفع الفواتير
app.post("/pay-bill", (req, res) => {
  const { email, service, amount } = req.body;
  if (!users[email]) return res.status(404).json({ error: "الحساب غير موجود" });
  if (users[email].balance < amount) return res.status(400).json({ error: "رصيد غير كافي" });

  users[email].balance -= amount;
  res.json({ message: `تم دفع فاتورة ${service}`, balance: users[email].balance });
});

app.listen(process.env.PORT, () => {
  console.log(`🚀 السيرفر شغال على http://localhost:${process.env.PORT}`);
});
