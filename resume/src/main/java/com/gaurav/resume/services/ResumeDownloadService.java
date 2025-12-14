package com.gaurav.resume.services;

import com.gaurav.resume.entity.Resume;
import com.gaurav.resume.repository.ResumeRepository;

import com.itextpdf.text.Document;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import java.io.ByteArrayOutputStream;

@Service
@RequiredArgsConstructor
public class ResumeDownloadService {

    private final ResumeRepository resumeRepository;

    // ---------------- PDF DOWNLOAD ----------------
    public byte[] downloadPdf(Long resumeId) {

        Resume resume = getResume(resumeId);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Document document = new Document();
            PdfWriter.getInstance(document, out);

            document.open();

            Font font = FontFactory.getFont(FontFactory.HELVETICA, 11);
            for (String line : resume.getOptimizedText().split("\n")) {
                document.add(new Paragraph(line, font));
            }

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed", e);
        }
    }

    // ---------------- DOCX DOWNLOAD ----------------
    public byte[] downloadDocx(Long resumeId) {

        Resume resume = getResume(resumeId);

        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            for (String line : resume.getOptimizedText().split("\n")) {

                XWPFParagraph paragraph = document.createParagraph();
                XWPFRun run = paragraph.createRun();
                run.setFontFamily("Calibri");
                run.setFontSize(11);
                run.setText(line);
            }

            document.write(out);
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("DOCX generation failed", e);
        }
    }

    // ---------------- COMMON ----------------
    private Resume getResume(Long resumeId) {

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("Resume not found"));

        if (resume.getOptimizedText() == null) {
            throw new RuntimeException("Resume not optimized yet");
        }
        return resume;
    }
}
