package com.mydotey.aicrawler.service;

import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Entities.EscapeMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class PdfService {

    private static final Logger logger = LoggerFactory.getLogger(PdfService.class);

    @Autowired
    private FontManager fontManager;

    public void generatePdf(String url, Document doc, String outputPath) {
        try {
            Document processedDoc = doc.clone();

            processedDoc.setBaseUri(url);

            processedDoc.select("[src]").forEach(el -> el.attr("src", el.absUrl("src")));
            processedDoc.select("link[href]").forEach(el -> el.attr("href", el.absUrl("href")));

            processedDoc.select("script").remove();

            for (Element element : processedDoc.getAllElements()) {
                Attributes attributes = element.attributes();
                List<String> toRemove = new ArrayList<>();
                for (Attribute attr : attributes) {
                    String key = attr.getKey();
                    if (key.contains(":") && !key.equalsIgnoreCase("xlink:href")) {
                        toRemove.add(key);
                    }
                    if (key.equalsIgnoreCase("href") && attr.getValue().toLowerCase().startsWith("javascript:")) {
                        toRemove.add(key);
                    }
                }
                for (String key : toRemove) {
                    element.removeAttr(key);
                }
            }

            Element htmlEl = processedDoc.select("html").first();
            if (htmlEl != null) {
                htmlEl.attr("xmlns:xlink", "http://www.w3.org/1999/xlink");
            } else {
                processedDoc.children().wrap("<html></html>");
                processedDoc.select("html").first().attr("xmlns:xlink", "http://www.w3.org/1999/xlink");
            }

            String defaultFont = fontManager.getDefaultFontFamily();
            processedDoc.head().append("<style>body, * { font-family: '" + defaultFont + "', sans-serif !important; }</style>");

            processedDoc.outputSettings().syntax(Document.OutputSettings.Syntax.xml).escapeMode(EscapeMode.xhtml);
            String xhtml = processedDoc.html();

            File outputFile = new File(outputPath);
            outputFile.getParentFile().mkdirs();

            try (OutputStream os = new FileOutputStream(outputFile)) {
                ITextRenderer renderer = new ITextRenderer();
                fontManager.configureEmbeddedFonts(renderer.getFontResolver());
                renderer.setDocumentFromString(xhtml, url);
                renderer.layout();
                renderer.createPDF(os);
            }

            logger.info("PDF generated successfully for {}: {}", url, outputPath);

        } catch (Exception e) {
            logger.error("Error generating PDF for {}: {}", url, e.getMessage(), e);
        }
    }
}
