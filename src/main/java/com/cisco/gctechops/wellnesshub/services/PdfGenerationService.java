package com.cisco.gctechops.wellnesshub.services;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Scanner;

@Service
@Slf4j
public class PdfGenerationService {
    @Autowired
    private TemplateEngine templateEngine;

    @Qualifier("webApplicationContext")
    @Autowired
    private ResourceLoader resourceLoader;

    @Autowired
    private LocalizationService localizationService;

    public void generatePdfFromTemplate(String templateName, Model model, OutputStream outputStream) {
        Context context = new Context(LocaleContextHolder.getLocale());
        context.setVariables(model.asMap());

        String processedHtml = templateEngine.process(templateName,
                                                      context);

        ITextRenderer renderer = new ITextRenderer();

        embedFonts(renderer);

        renderer.setDocumentFromString(processedHtml);
        renderer.layout();
        renderer.createPDF(outputStream);
    }

    private void embedFonts(ITextRenderer renderer) {
        try {
            renderer
                    .getFontResolver()
                    .addFont(new ClassPathResource("static/fonts/NotoSans/static/NotoSans-Regular.ttf").getPath(),
                             true);
            renderer
                    .getFontResolver()
                    .addFont(new ClassPathResource("static/fonts/NotoSans/static/NotoSans-Bold.ttf").getPath(),
                             true);
            renderer
                    .getFontResolver()
                    .addFont(new ClassPathResource("static/fonts/NotoSans/static/NotoSans-SemiBold.ttf").getPath(),
                             true);
        } catch (IOException e) {
            log.error("Failed to embed fonts",
                      e);
        }
    }

    public void addCssToModel(Model model) {
        String[] cssPaths = {
                "/css/pdf-survey-results.css"
        };
        for (String cssPath : cssPaths) {
            String css = readCssFile("classpath:static" + cssPath);
            model.addAttribute(cssPath,
                               css);
        }
    }

    public void addBase64ImagesToModel(Model model) {
        String[] imagePaths = {
                "/images/icon-civic-engagement.png",
                "/images/icon-social-connections.png",
                "/images/icon-work-life-balance.png",
                "/images/icon-personal-safety.png",
                "/images/icon-life-satisfaction.png",
                "/images/icon-environmental-quality.png",
                "/images/icon-knowledge-and-skills.png",
                "/images/icon-work-and-job-quality.png",
                "/images/icon-digital-infrastructure.png",
                "/images/icon-health.png"
        };
        for (String imagePath : imagePaths) {
            Resource imageResource = resourceLoader.getResource("classpath:static" + imagePath);
            String base64Image = encodeToBase64(imageResource);
            model.addAttribute(imagePath,
                               "data:image/png;base64," + base64Image);
        }
    }

    private String encodeToBase64(Resource resource) {
        try (InputStream inputStream = resource.getInputStream()) {
            byte[] bytes = IOUtils.toByteArray(inputStream);
            return Base64
                    .getEncoder()
                    .encodeToString(bytes);
        } catch (IOException e) {
            throw new RuntimeException("Failed to encode image to Base64",
                                       e);
        }
    }

    private String readCssFile(String path) {
        Resource resource = resourceLoader.getResource(path);
        try (InputStream inputStream = resource.getInputStream(); Scanner scanner = new Scanner(inputStream,
                                                                                                StandardCharsets.UTF_8)) {
            return scanner
                    .useDelimiter("\\A")
                    .next();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read CSS file",
                                       e);
        }
    }

    public String createFileName() {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss");
        String dateTimeToken = LocalDateTime
                .now()
                .format(dateFormat);
        return localizationService.getLocalizedMessage("results.pdf.file-name",
                                                       new Object[]{dateTimeToken});
    }
}
