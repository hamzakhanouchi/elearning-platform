package com.elearning.controller;

import com.elearning.model.Enrollment;
import com.elearning.service.CertificateService;
import com.elearning.service.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.security.Principal;
import java.util.Map;

/**
 * =============================================
 * CERTIFICATE CONTROLLER - COMPARAISON SPRING vs SANS SPRING
 * =============================================
 *
 * SANS SPRING - Envoi du PDF depuis une Servlet :
 * response.setContentType("application/pdf");
 * response.setHeader("Content-Disposition", "attachment; filename=certificat.pdf");
 * OutputStream os = response.getOutputStream();
 * byte[] pdfBytes = generatePDF(enrollment);
 * os.write(pdfBytes);
 * os.flush();
 * os.close();
 *
 * Problème : la Servlet gère à la fois la logique HTTP et la génération du PDF.
 * Violation du principe de séparation des responsabilités.
 *
 * AVEC SPRING :
 * - CertificateService : génère le byte[] du PDF (logique métier)
 * - CertificateController : construit ResponseEntity<byte[]> (logique HTTP)
 * - Spring gère automatiquement l'écriture dans le flux de réponse HTTP
 * - ResponseEntity avec HttpHeaders pour le Content-Disposition
 *
 * AVANTAGES SPRING :
 * - Séparation claire service / contrôleur
 * - ResponseEntity<byte[]> : Spring sérialise automatiquement
 * - Code testable : CertificateService retourne byte[], facile à tester unitairement
 */
@RestController
@RequestMapping("/api/certificates")
public class CertificateController {

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private EnrollmentService enrollmentService;

    /**
     * GET /api/certificates/{courseId}
     * Télécharger le certificat PDF si le cours est terminé.
     */
    @GetMapping("/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> downloadCertificate(@PathVariable Long courseId,
                                                 Principal principal) {
        try {
            Enrollment enrollment = enrollmentService.getEnrollment(courseId, principal.getName());

            if (!enrollment.getCompleted()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Vous devez terminer le cours avant d'obtenir le certificat.")
                );
            }

            byte[] pdfBytes = certificateService.generateCertificate(enrollment);

            // Construction de la réponse HTTP avec le PDF
            // SANS SPRING : response.setContentType("application/pdf"), response.getOutputStream()
            // AVEC SPRING : ResponseEntity avec headers → Spring gère tout automatiquement
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData(
                    "attachment",
                    "certificat-" + enrollment.getCourse().getTitle().replaceAll("\\s+", "-") + ".pdf"
            );
            headers.setContentLength(pdfBytes.length);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);

        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(
                    Map.of("error", "Erreur lors de la génération du certificat.")
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}