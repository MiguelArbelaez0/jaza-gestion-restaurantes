package co.jaza.service;

import co.jaza.api.ApiDtos.ClientProposal;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.openpdf.text.*;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;

public final class ProposalPdf {
    private static final Color INK = new Color(31, 54, 43);
    private static final Color SAGE = new Color(231, 239, 226);
    private static final Color GREEN = new Color(58, 97, 73);
    private static final Locale COLOMBIA = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' uuuu", COLOMBIA);
    private final BaseFont typeface;

    private ProposalPdf() throws IOException {
        typeface = BaseFont.createFont("font-fallback/LiberationSans-Regular.ttf", BaseFont.IDENTITY_H, true);
    }

    public static byte[] render(ClientProposal proposal) throws IOException {
        return new ProposalPdf().write(proposal);
    }

    private Font font(float size, int style, Color color) {
        return new Font(typeface, size, style, color);
    }

    private byte[] write(ClientProposal p) {
        var bytes = new ByteArrayOutputStream();
        var document = new Document(PageSize.A4, 46, 46, 44, 66);
        PdfWriter.getInstance(document, bytes);
        document.addTitle("JAZA · Propuesta de asesoría · Versión " + p.version());
        document.addAuthor("JAZA | Consultoría para Restaurantes");
        var footer = new HeaderFooter(new Phrase("JAZA    /    Propuesta " + p.version()
                + "                                   Página ", font(9, Font.NORMAL, GREEN)), true);
        footer.setBorder(Rectangle.TOP);
        footer.setBorderColor(SAGE);
        footer.setAlignment(Element.ALIGN_RIGHT);
        document.setFooter(footer);
        document.open();
        try {
            var header = new PdfPTable(new float[]{3, 2});
            header.setWidthPercentage(100);
            header.addCell(cell("JAZA    /    Consultoría para Restaurantes", INK, Color.WHITE, 11));
            header.addCell(cell("Versión " + p.version() + "    ·    " + state(p), INK, Color.WHITE, 11));
            document.add(header);

            var title = new Paragraph("Propuesta de asesoría", font(28, Font.BOLD, INK));
            title.setSpacingBefore(19);
            title.setSpacingAfter(8);
            document.add(title);
            document.add(new Paragraph(18, p.company() + "\n" + p.clientName(), font(13, Font.NORMAL, INK)));

            var amount = NumberFormat.getNumberInstance(COLOMBIA);
            amount.setMaximumFractionDigits(2);
            var terms = new PdfPTable(2);
            terms.setWidthPercentage(100);
            terms.setSpacingBefore(22);
            terms.addCell(cell("Inversión total\n" + p.currency() + " " + amount.format(p.price()), SAGE, INK, 13));
            terms.addCell(cell("Vigente hasta\n" + DATE.format(p.validUntil()), SAGE, INK, 13));
            document.add(terms);
            section(document, "Alcance", p.scope());
            section(document, "Entregables", p.deliverables());
            section(document, "Plazo estimado", p.timeline());
        } finally {
            document.close();
        }
        return bytes.toByteArray();
    }

    private String state(ClientProposal p) {
        if (p.accepted()) return "Aceptada";
        if (!p.current()) return "Reemplazada";
        if (!p.shared()) return "Borrador";
        return p.expired() ? "Vencida" : "Compartida";
    }

    private PdfPCell cell(String text, Color background, Color foreground, int size) {
        var cell = new PdfPCell(new Phrase(text, font(size, Font.BOLD, foreground)));
        cell.setBackgroundColor(background);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(15);
        cell.setLeading(0, 1.4f);
        return cell;
    }

    private void section(Document document, String heading, String text) {
        var label = new Paragraph(heading, font(14, Font.BOLD, GREEN));
        label.setSpacingBefore(19);
        label.setSpacingAfter(5);
        document.add(label);
        document.add(new Paragraph(17, text, font(11, Font.NORMAL, INK)));
    }
}
