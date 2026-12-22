---
name: Bank SMS / UPI Format Request
about: Help Kash support another Indian bank SMS or UPI notification format
title: "[Parser] Add support for <Bank/App Name>"
labels: enhancement, parser
assignees: ''
---

**Bank / App Name**
(e.g. HDFC Bank, SBI, Federal Bank, Slice, Jupiter, GPay)

**Message Type**
- [ ] Debit SMS
- [ ] Credit / Salary SMS
- [ ] Credit Card Bill / Spend SMS
- [ ] Balance Check / Avl Bal SMS
- [ ] UPI App Notification (≤ ₹500)

**Anonymized Sample Message**
> ⚠️ Replace account numbers, card digits, names, and exact balances with placeholders before posting!

```
Example: Rs.450.00 debited from A/c XX1234 on 22-12-26 at SWIGGY. Avl Bal Rs.12,345.67
```

**Expected Result**
- Amount:
- Type (Debit / Credit):
- Merchant / Payee:
- Available Balance (if present):
