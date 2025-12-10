package ApiDocumention.com.generate.controller;

import ApiDocumention.com.generate.dto.GenerateDocRequest;
import ApiDocumention.com.generate.dto.GenerateDocResponse;
import ApiDocumention.com.generate.entity.Doc;
import ApiDocumention.com.generate.entity.User;
import ApiDocumention.com.generate.model.ApiSpec;
import ApiDocumention.com.generate.repository.DocRepository;
import ApiDocumention.com.generate.repository.UserRepository;
import ApiDocumention.com.generate.service.CurlParserService;
import ApiDocumention.com.generate.service.MarkdownService;
import ApiDocumention.com.generate.service.PresentationService;
import ApiDocumention.com.generate.service.PostmanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/docs")
@CrossOrigin(origins = "*")
public class DocController {

    private static final Logger logger = LoggerFactory.getLogger(DocController.class);

    @Autowired
    private CurlParserService curlParserService;

    @Autowired
    private MarkdownService markdownService;

    @Autowired
    private PresentationService presentationService;

    @Autowired
    private PostmanService postmanService;

    @Autowired
    private DocRepository docRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/generate")
    public ResponseEntity<?> generateDocumentation(@RequestBody GenerateDocRequest request) {
        try {
            // Validate request
            if (request == null || request.getRawText() == null || request.getRawText().trim().isEmpty()) {
                logger.warn("Empty request received");
                return ResponseEntity.badRequest().body(new ErrorResponse("Request body cannot be empty"));
            }

            // Check input size (warn if very large)
            int inputSize = request.getRawText().length();
            if (inputSize > 10_000_000) { // 10MB
                logger.warn("Very large input received: {} characters", inputSize);
            } else {
                logger.info("Processing request with {} characters", inputSize);
            }

            // Get current user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            logger.debug("User {} is generating documentation", username);

            // Parse the curl/bash request
            logger.debug("Parsing curl/bash request");
            long startTime = System.currentTimeMillis();
            ApiSpec spec;
            try {
                spec = curlParserService.parseCurl(request.getRawText());
                logger.debug("Curl parsing completed in {} ms", System.currentTimeMillis() - startTime);
                
                // Log body info for debugging
                if (spec.getBody() != null) {
                    int bodyLength = spec.getBody().length();
                    boolean isArray = spec.getBody().trim().startsWith("[");
                    boolean isObject = spec.getBody().trim().startsWith("{");
                    logger.debug("Body extracted: length={}, isArray={}, isObject={}", bodyLength, isArray, isObject);
                } else {
                    logger.warn("No body extracted from curl command");
                }
            } catch (Exception e) {
                logger.error("Error parsing curl command: {}", e.getMessage(), e);
                throw new IllegalArgumentException("Failed to parse curl command: " + e.getMessage());
            }

            // Generate markdown
            logger.debug("Generating markdown");
            startTime = System.currentTimeMillis();
            String markdown = markdownService.generateMarkdown(spec);
            logger.debug("Markdown generated: {} characters in {} ms", markdown.length(), System.currentTimeMillis() - startTime);

            // Generate presentation HTML
            logger.debug("Generating presentation HTML");
            startTime = System.currentTimeMillis();
            String presentationHtml = presentationService.generatePresentationHtml(spec, markdown);
            logger.debug("Presentation HTML generated: {} characters in {} ms", presentationHtml.length(), System.currentTimeMillis() - startTime);

            // Generate Postman instructions HTML
            logger.debug("Generating Postman instructions");
            startTime = System.currentTimeMillis();
            String postmanInstructions = postmanService.generatePostmanInstructions(spec);
            logger.debug("Postman instructions generated: {} characters in {} ms", postmanInstructions.length(), System.currentTimeMillis() - startTime);

            // Create meta information
            Map<String, Object> meta = new HashMap<>();
            meta.put("method", spec.getMethod());
            meta.put("endpoint", spec.getEndpoint());
            meta.put("url", spec.getUrl());
            meta.put("hasHeaders", spec.getHeaders() != null && !spec.getHeaders().isEmpty());
            meta.put("hasBody", spec.getBody() != null && !spec.getBody().isEmpty());
            meta.put("hasQueryParams", spec.getQueryParams() != null && !spec.getQueryParams().isEmpty());

            // Save to database (optional) - with error handling
            try {
                Doc doc = new Doc();
                doc.setUser(user);
                doc.setRawText(request.getRawText());
                doc.setMarkdown(markdown);
                doc.setPresentationHtml(presentationHtml);
                docRepository.save(doc);
                logger.debug("Documentation saved to database");
            } catch (Exception dbException) {
                logger.error("Error saving to database (continuing anyway): {}", dbException.getMessage(), dbException);
                // Continue even if database save fails
            }

            // Return response
            GenerateDocResponse response = new GenerateDocResponse(markdown, presentationHtml, postmanInstructions, meta);
            logger.info("Documentation generated successfully for user {}", username);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            logger.error("Invalid request: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new ErrorResponse("Invalid request: " + e.getMessage()));
        } catch (OutOfMemoryError e) {
            logger.error("Out of memory error while processing large content", e);
            return ResponseEntity.status(500).body(new ErrorResponse("Content too large to process. Please reduce the size of your API payload."));
        } catch (Exception e) {
            logger.error("Error generating documentation: {}", e.getMessage(), e);
            String errorMessage = e.getMessage();
            if (errorMessage == null || errorMessage.isEmpty()) {
                errorMessage = "An unexpected error occurred while generating documentation";
            }
            // Provide more helpful error messages
            if (errorMessage.contains("max") && errorMessage.contains("size")) {
                return ResponseEntity.status(413).body(new ErrorResponse("Request payload too large. Maximum size is 50MB."));
            }
            return ResponseEntity.status(500).body(new ErrorResponse("Error generating documentation: " + errorMessage));
        }
    }

    // Inner class for error responses
    public static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}

