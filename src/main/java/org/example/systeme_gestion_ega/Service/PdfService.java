package org.example.systeme_gestion_ega.Service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import jakarta.servlet.http.HttpServletResponse;
import org.example.systeme_gestion_ega.Model.Compte;
import org.example.systeme_gestion_ega.Model.Transaction;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.IOException;
import java.util.List;

@Service
public class PdfService {

    public void genererReleve(HttpServletResponse response, Compte compte, List<Transaction> transactions) throws IOException {
        // Ajustement des marges du haut pour remonter le header
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // --- PALETTE BANCAIRE ---
        Color bankBlue = new Color(30, 58, 138);
        Color indigoLine = new Color(79, 70, 229);
        Color textGray = new Color(107, 114, 128);

        // --- POLICES ---
        Font fontBankName = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 26, bankBlue);
        Font fontLabel = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, textGray);
        Font fontValue = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
        Font fontRow = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(55, 65, 81));
        Font fontMiniHeader = FontFactory.getFont(FontFactory.HELVETICA, 7, textGray);

        // --- 1. HEADER (LOGO + ESPACE + NOM) ---
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.getDefaultCell().setBorder(PdfPCell.NO_BORDER);

        // Bloc Gauche : Logo et Nom
        PdfPTable brandBlock = new PdfPTable(2);
        brandBlock.setWidths(new float[]{1.2f, 4});
        brandBlock.getDefaultCell().setBorder(PdfPCell.NO_BORDER);

        try {
            Image logo = Image.getInstance("https://cdn-icons-png.flaticon.com/512/2830/2830284.png");
            logo.scaleToFit(45, 45);
            PdfPCell cLogo = new PdfPCell(logo);
            cLogo.setBorder(PdfPCell.NO_BORDER);
            cLogo.setPaddingRight(15f);
            brandBlock.addCell(cLogo);
        } catch (Exception e) { brandBlock.addCell(""); }

        PdfPCell cName = new PdfPCell(new Phrase("EGA BANK", fontBankName));
        cName.setBorder(PdfPCell.NO_BORDER);
        cName.setVerticalAlignment(Element.ALIGN_MIDDLE);
        brandBlock.addCell(cName);
        headerTable.addCell(brandBlock);

        // Infos Agence (Droite - Texte Fixe selon ton souhait)
        PdfPCell cInfo = new PdfPCell();
        cInfo.setBorder(PdfPCell.NO_BORDER);
        cInfo.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph p1 = new Paragraph("DIRECTION GÉNÉRALE", fontMiniHeader);
        p1.setAlignment(Element.ALIGN_RIGHT);
        cInfo.addElement(p1);

        Paragraph p2 = new Paragraph("SIÈGE SOCIAL LOMÉ, TOGO", fontMiniHeader);
        p2.setAlignment(Element.ALIGN_RIGHT);
        cInfo.addElement(p2);

        Paragraph p3 = new Paragraph("GÉNÉRÉ LE : 22/01/2026 à 06:49", fontMiniHeader);
        p3.setAlignment(Element.ALIGN_RIGHT);
        cInfo.addElement(p3);

        headerTable.addCell(cInfo);

        document.add(headerTable);

        // --- 2. TRAIT BLEU (Remonté) ---
        // On réduit l'espace avant le trait
        Paragraph pSpace = new Paragraph("\n");
        pSpace.setLeading(10f);
        document.add(pSpace);

        LineSeparator ls = new LineSeparator();
        ls.setLineColor(indigoLine);
        ls.setLineWidth(1.8f);
        document.add(new Chunk(ls));

        // --- 3. CONTENU ---
        Paragraph title = new Paragraph("RELEVÉ D'OPÉRATIONS OFFICIEL", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.DARK_GRAY));
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingBefore(20f);
        title.setSpacingAfter(25f);
        document.add(title);

        PdfPTable clientTable = new PdfPTable(2);
        clientTable.setWidthPercentage(100);
        clientTable.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
        clientTable.addCell(createLabelValueCell("TITULAIRE DU COMPTE", compte.getClient().getNom().toUpperCase() + " " + compte.getClient().getPrenom(), fontLabel, fontValue));
        clientTable.addCell(createLabelValueCell("IDENTIFIANT IBAN", compte.getNumCompte(), fontLabel, fontValue));
        document.add(clientTable);

        // Bloc Solde
        PdfPCell sCell = new PdfPCell(new Phrase("SOLDE DISPONIBLE : " + String.format("%,.2f", compte.getSolde()) + " FCFA", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE)));
        sCell.setBackgroundColor(bankBlue);
        sCell.setPadding(10f); sCell.setBorder(0);
        PdfPTable sTable = new PdfPTable(1); sTable.setWidthPercentage(45); sTable.setHorizontalAlignment(Element.ALIGN_LEFT);
        sTable.addCell(sCell);
        document.add(sTable);
        document.add(new Paragraph("\n"));

        // --- 4. TABLEAU DES TRANSACTIONS ---
        PdfPTable table = new PdfPTable(new float[]{15, 22, 18, 45});
        table.setWidthPercentage(100);

        String[] headers = {"DATE", "OPÉRATION", "MONTANT", "DÉTAILS DES OPÉRATIONS"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE)));
            cell.setBackgroundColor(new Color(55, 65, 81));
            cell.setPadding(10f); cell.setBorder(0);
            table.addCell(cell);
        }

        boolean alt = false;
        for (Transaction t : transactions) {
            Color rowColor = alt ? new Color(249, 250, 251) : Color.WHITE;

            table.addCell(createRowCell(t.getDateTransaction().toString(), fontRow, rowColor));

            String type = t.getTypeTransaction().name();
            Color typeColor = type.contains("DEPOT") ? new Color(22, 163, 74) : new Color(220, 38, 38);
            table.addCell(createRowCell(type, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, typeColor), rowColor));

            table.addCell(createRowCell(String.format("%,.0f", t.getMontant()) + " F", fontRow, rowColor));

            String description = (type.contains("DEPOT") ? "Dépôt de " : "Retrait de ") + String.format("%,.0f", t.getMontant()) + " FCFA";
            table.addCell(createRowCell(description, FontFactory.getFont(FontFactory.HELVETICA, 8, textGray), rowColor));

            alt = !alt;
        }

        document.add(table);

        // --- 5. FOOTER ---
        document.add(new Paragraph("\n\n"));
        Paragraph certification = new Paragraph("* Ce relevé électronique est certifié conforme par le système central de EGA BANK Togo.", FontFactory.getFont(FontFactory.HELVETICA, 7, textGray));
        certification.setAlignment(Element.ALIGN_CENTER);
        document.add(certification);

        document.close();
    }

    private PdfPCell createLabelValueCell(String label, String value, Font fLabel, Font fValue) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.setPaddingBottom(15f);
        cell.addElement(new Phrase(label, fLabel));
        cell.addElement(new Phrase(value, fValue));
        return cell;
    }

    private PdfPCell createRowCell(String text, Font font, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(10f);
        cell.setBackgroundColor(bg);
        cell.setBorderColor(new Color(229, 231, 235));
        cell.setBorderWidth(0.5f);
        return cell;
    }
}