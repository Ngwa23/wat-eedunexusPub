/* ============================================================
   One-click "Download PDF" for printable documents (invoices,
   ID cards, report cards, financial reports, ...). Renders the
   .sheet element to a canvas (html2canvas) and wraps it in a
   correctly-sized PDF page (jsPDF) — self-hosted, no CDN, so it
   works under the app's strict script-src 'self' CSP.

   This is a rasterized image, not vector text — the existing
   "Print / Save as PDF" button (native browser print-to-PDF)
   still gives a sharper, text-searchable result; this button
   exists for a true one-click download with no print dialog.
   ============================================================ */
async function downloadSheetAsPdf(sheetSelector, filename, opts) {
  const sheet = document.querySelector(sheetSelector);
  if (!sheet) return;
  const button = opts && opts.button;
  const originalLabel = button ? button.innerHTML : null;
  if (button) { button.disabled = true; button.textContent = "Generating PDF…"; }

  try {
    const canvas = await html2canvas(sheet, { scale: 2, useCORS: true, backgroundColor: "#ffffff" });
    const { jsPDF } = window.jspdf;
    const landscape = canvas.width > canvas.height;
    const pdf = new jsPDF({
      orientation: landscape ? "landscape" : "portrait",
      unit: "mm",
      format: "a4",
    });
    const pageW = pdf.internal.pageSize.getWidth();
    const pageH = pdf.internal.pageSize.getHeight();
    const imgW = pageW;
    const imgH = (canvas.height * imgW) / canvas.width;
    const img = canvas.toDataURL("image/jpeg", 0.95);

    if (imgH <= pageH) {
      pdf.addImage(img, "JPEG", 0, 0, imgW, imgH);
    } else {
      // Taller than one page (e.g. a long class report): slice across multiple pages.
      let remaining = imgH, position = 0;
      while (remaining > 0) {
        pdf.addImage(img, "JPEG", 0, position, imgW, imgH);
        remaining -= pageH;
        position -= pageH;
        if (remaining > 0) pdf.addPage();
      }
    }
    pdf.save(filename);
  } catch (err) {
    alert("Could not generate the PDF: " + (err && err.message ? err.message : "unknown error"));
  } finally {
    if (button) { button.disabled = false; button.innerHTML = originalLabel; }
  }
}
