package com.mydotey.aicrawler.service;

import com.lowagie.text.pdf.BaseFont;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.xhtmlrenderer.pdf.ITextFontResolver;

import java.io.IOException;

@Service
public class FontManager {

    private static final Logger logger = LoggerFactory.getLogger(FontManager.class);
    private static final String FONT_PATH = "fonts/chinese/NotoSansCJK-Regular.ttf";

    public void configureEmbeddedFonts(ITextFontResolver fontResolver) {
        try {
            fontResolver.addFont(FONT_PATH, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            logger.info("Successfully embedded font from path: {}", FONT_PATH);
        } catch (IOException e) {
            logger.error("Failed to load font from path: {}. Text may not render correctly.", FONT_PATH, e);
        }
    }

    public String getDefaultFontFamily() {
        return "Noto Sans CJK SC";
    }
}
