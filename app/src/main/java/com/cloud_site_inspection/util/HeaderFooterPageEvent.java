package com.cloud_site_inspection.util;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;
import com.cloud_site_inspection.app.Constant;
import com.cloud_site_inspection.app.Root;

/**
 * Created by neha on 23/4/18.
 */

public class HeaderFooterPageEvent extends PdfPageEventHelper {

    public void onStartPage(PdfWriter writer, Document document) {
        //ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_CENTER, new Phrase("page " + document.getPageNumber()), 550, 30, 0);

        //ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_CENTER, new Phrase("Top Left"), 30, 800, 0);
        ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_CENTER, new Phrase("Pg. " + document.getPageNumber()), 30, 820, 0);
        //ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_CENTER, new Phrase("Top Right"), 550, 800, 0);
    }

    public void onEndPage(PdfWriter writer, Document document) {

        String strReportFooterText = Root.getDefaultAppSharedPreferences(Root.getAppContext())
                .getString(Constant.REPORT_FOOTER, "");
        //ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_LEFT, new Phrase(strReportFooterText), 110, 30, 0);
        com.itextpdf.text.Font valueColor = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.UNDEFINED, 12, com.itextpdf.text.Font.NORMAL);
        valueColor.setColor(BaseColor.BLACK);
        ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_CENTER, new Phrase(strReportFooterText,valueColor), 300, 30, 0);
        //ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_CENTER, new Phrase(strReportFooterText), 550, 20, 0);
    }
}
