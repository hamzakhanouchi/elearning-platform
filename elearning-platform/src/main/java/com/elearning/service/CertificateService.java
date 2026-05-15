package com.elearning.service;

import com.elearning.model.Enrollment;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * =============================================
 * CERTIFICATE SERVICE - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING - Génération PDF et envoi de la réponse HTTP :
 * Dans une Servlet :
 * response.setContentType("application/pdf");
 * response.setHeader("Content-Disposition", "attachment; filename=certificat.pdf");
 * OutputStream out = response.getOutputStream();
 * // Générer le PDF avec PDFBox et écrire dans out
 * out.flush();
 * out.close();
 *
 * Le problème : la logique de génération est mélangée avec la logique HTTP (Servlet).
 * Violation du principe de séparation des responsabilités.
 *
 * AVEC SPRING :
 * - CertificateService génère le PDF en mémoire (byte[]) → SRP respecté
 * - CertificateController retourne ResponseEntity<byte[]> → propre
 * - Spring gère automatiquement les headers HTTP et le Content-Type
 *
 * AVANTAGES SPRING :
 * - Séparation claire service (logique) / contrôleur (HTTP)
 * - byte[] facile à tester unitairement
 * - ResponseEntity<byte[]> : Spring sérialise automatiquement la réponse
 */
@Service
public class CertificateService {

    /**
     * Génère un certificat PDF pour un cours terminé.
     *
     * @param enrollment L'inscription avec les données étudiant/cours
     * @return Les bytes du PDF généré
     */
    public byte[] generateCertificate(Enrollment enrollment) throws IOException {
        // Vérifier que le cours est complété
        if (!enrollment.getCompleted()) {
            throw new RuntimeException("Le cours n'est pas encore terminé. Complétez toutes les leçons et réussissez le quiz final.");
        }

        String studentName = enrollment.getStudent().getUsername();
        String courseTitle = enrollment.getCourse().getTitle();
        String trainerName = enrollment.getCourse().getTrainer().getUsername();
        String completionDate = LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd MMMM yyyy", java.util.Locale.FRENCH)
        );

        try (PDDocument document = new PDDocument()) {
            // Page en orientation paysage (A4 paysage pour un certificat)
            PDPage page = new PDPage(new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth()));
            document.addPage(page);

            float pageWidth = page.getMediaBox().getWidth();
            float pageHeight = page.getMediaBox().getHeight();

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {

                // ===== FOND ET BORDURE =====
                // Fond blanc (déjà par défaut)
                // Bordure décorative
                content.setNonStrokingColor(0.1f, 0.2f, 0.5f); // Bleu foncé
                content.addRect(20, 20, pageWidth - 40, pageHeight - 40);
                content.fill();

                content.setNonStrokingColor(1f, 1f, 1f); // Blanc
                content.addRect(30, 30, pageWidth - 60, pageHeight - 60);
                content.fill();

                content.setNonStrokingColor(0.1f, 0.2f, 0.5f); // Bleu foncé intérieur
                content.addRect(40, 40, pageWidth - 80, pageHeight - 80);
                content.fill();

                content.setNonStrokingColor(0.95f, 0.97f, 1f); // Fond légèrement bleuté
                content.addRect(50, 50, pageWidth - 100, pageHeight - 100);
                content.fill();

                // ===== TITRE PRINCIPAL =====
                content.beginText();
                content.setNonStrokingColor(0.1f, 0.2f, 0.5f);
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 42);
                String title = "CERTIFICAT DE COMPLETION";
                float titleWidth = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD)
                        .getStringWidth(title) / 1000 * 42;
                content.newLineAtOffset((pageWidth - titleWidth) / 2, pageHeight - 120);
                content.showText(title);
                content.endText();

                // ===== LIGNE DECORATIVE =====
                content.setStrokingColor(0.8f, 0.6f, 0.1f); // Or
                content.setLineWidth(2);
                content.moveTo(80, pageHeight - 140);
                content.lineTo(pageWidth - 80, pageHeight - 140);
                content.stroke();

                // ===== TEXTE "Décerné à" =====
                content.beginText();
                content.setNonStrokingColor(0.3f, 0.3f, 0.3f);
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 18);
                String presentedTo = "Ce certificat est décerné à";
                float presentedToWidth = new PDType1Font(Standard14Fonts.FontName.HELVETICA)
                        .getStringWidth(presentedTo) / 1000 * 18;
                content.newLineAtOffset((pageWidth - presentedToWidth) / 2, pageHeight - 190);
                content.showText(presentedTo);
                content.endText();

                // ===== NOM DE L'ÉTUDIANT =====
                content.beginText();
                content.setNonStrokingColor(0.1f, 0.2f, 0.5f);
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD_OBLIQUE), 36);
                float nameWidth = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD_OBLIQUE)
                        .getStringWidth(studentName) / 1000 * 36;
                content.newLineAtOffset((pageWidth - nameWidth) / 2, pageHeight - 255);
                content.showText(studentName);
                content.endText();

                // ===== LIGNE SOUS NOM =====
                content.setStrokingColor(0.5f, 0.5f, 0.5f);
                content.setLineWidth(1);
                content.moveTo(pageWidth / 2 - 150, pageHeight - 265);
                content.lineTo(pageWidth / 2 + 150, pageHeight - 265);
                content.stroke();

                // ===== TEXTE "pour avoir complété" =====
                content.beginText();
                content.setNonStrokingColor(0.3f, 0.3f, 0.3f);
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 16);
                String forCompleting = "pour avoir complété avec succès le cours";
                float forCompletingWidth = new PDType1Font(Standard14Fonts.FontName.HELVETICA)
                        .getStringWidth(forCompleting) / 1000 * 16;
                content.newLineAtOffset((pageWidth - forCompletingWidth) / 2, pageHeight - 310);
                content.showText(forCompleting);
                content.endText();

                // ===== TITRE DU COURS =====
                // Tronquer si trop long
                String displayTitle = courseTitle.length() > 50
                        ? courseTitle.substring(0, 47) + "..."
                        : courseTitle;
                content.beginText();
                content.setNonStrokingColor(0.1f, 0.2f, 0.5f);
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 26);
                float courseTitleWidth = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD)
                        .getStringWidth(displayTitle) / 1000 * 26;
                content.newLineAtOffset((pageWidth - courseTitleWidth) / 2, pageHeight - 360);
                content.showText(displayTitle);
                content.endText();

                // ===== DATE =====
                content.beginText();
                content.setNonStrokingColor(0.3f, 0.3f, 0.3f);
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 14);
                String dateText = "Complété le " + completionDate;
                float dateWidth = new PDType1Font(Standard14Fonts.FontName.HELVETICA)
                        .getStringWidth(dateText) / 1000 * 14;
                content.newLineAtOffset((pageWidth - dateWidth) / 2, pageHeight - 410);
                content.showText(dateText);
                content.endText();

                // ===== SIGNATURE DU FORMATEUR =====
                float sigX = pageWidth / 2 - 120;
                float sigY = 120;

                // Ligne de signature
                content.setStrokingColor(0.3f, 0.3f, 0.3f);
                content.setLineWidth(1);
                content.moveTo(sigX, sigY);
                content.lineTo(sigX + 240, sigY);
                content.stroke();

                // Signature fictive (cursive simulée)
                content.beginText();
                content.setNonStrokingColor(0.1f, 0.2f, 0.5f);
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD_OBLIQUE), 18);
                String sig = "Prof. " + trainerName;
                float sigWidth = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD_OBLIQUE)
                        .getStringWidth(sig) / 1000 * 18;
                content.newLineAtOffset(sigX + (240 - sigWidth) / 2, sigY + 25);
                content.showText(sig);
                content.endText();

                content.beginText();
                content.setNonStrokingColor(0.5f, 0.5f, 0.5f);
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                String sigLabel = "Formateur certifié - E-Learning Platform";
                float sigLabelWidth = new PDType1Font(Standard14Fonts.FontName.HELVETICA)
                        .getStringWidth(sigLabel) / 1000 * 11;
                content.newLineAtOffset(sigX + (240 - sigLabelWidth) / 2, sigY - 18);
                content.showText(sigLabel);
                content.endText();

                // ===== SCEAU / TAMPON =====
                content.beginText();
                content.setNonStrokingColor(0.8f, 0.6f, 0.1f);
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
                String seal = "★  E-LEARNING PLATFORM  ★";
                float sealWidth = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD)
                        .getStringWidth(seal) / 1000 * 10;
                content.newLineAtOffset((pageWidth - sealWidth) / 2, 70);
                content.showText(seal);
                content.endText();
            }

            // Sérialiser en bytes
            // SANS SPRING : on écrirait directement dans response.getOutputStream()
            // AVEC SPRING : on retourne byte[] et le contrôleur gère ResponseEntity
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();
        }
    }
}