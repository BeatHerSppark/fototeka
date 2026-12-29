# What is simulated

The design describes a complete store. This version implements the core and replaces outside services:

| In the design | Here |
|---|---|
| Card payments through cPay | A page where you choose whether the bank approves. No card data is collected. |
| E-mail and SMS | `LoggingNotifier` writes to the log. A provider can implement `Notifier`. |
| Courier integration | The manager moves the shipment by hand. The waybill number is generated. |
| PDF invoices | The invoice number and VAT are stored, without a PDF. |
| Google sign-in | E-mail and password only. |
| Import from Instagram | The catalog is seeded by a Flyway migration. |
| Server-side rendering on a VPS | Static pages are prerendered, the rest renders in the browser. Hosted on free plans. |
