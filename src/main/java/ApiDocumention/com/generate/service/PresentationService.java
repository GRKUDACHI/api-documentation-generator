package ApiDocumention.com.generate.service;

import ApiDocumention.com.generate.model.ApiSpec;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PresentationService {

    public String generatePresentationHtml(ApiSpec spec, String markdown) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang=\"en\">\n");
        html.append("<head>\n");
        html.append("    <meta charset=\"UTF-8\">\n");
        html.append("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("    <title>API Documentation Presentation</title>\n");
        html.append("    <style>\n");
        html.append("        * { margin: 0; padding: 0; box-sizing: border-box; }\n");
        html.append("        body { font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; background: radial-gradient(circle at 20% 20%, rgba(79, 209, 197, 0.10), transparent 28%), radial-gradient(circle at 80% 0%, rgba(44, 179, 171, 0.12), transparent 25%), linear-gradient(135deg, #0f1c26 0%, #0b141d 50%, #0a1118 100%); color: #e8f3f8; }\n");
        html.append("        .slides-container { max-width: 1200px; margin: 0 auto; padding: 28px 22px 100px; }\n");
        html.append("        .slide { background: linear-gradient(160deg, rgba(255,255,255,0.06), rgba(255,255,255,0.03)); border: 1px solid rgba(255,255,255,0.08); border-radius: 18px; padding: 40px; margin-bottom: 22px; box-shadow: 0 22px 60px rgba(0,0,0,0.35); min-height: 460px; display: flex; flex-direction: column; justify-content: center; backdrop-filter: blur(12px); }\n");
        html.append("        .slide h1 { color: #f7fbff; font-size: 2.6em; margin-bottom: 12px; letter-spacing: 0.2px; }\n");
        html.append("        .slide h2 { color: #4fd1c5; font-size: 2em; margin-top: 26px; margin-bottom: 14px; border-bottom: 1px solid rgba(255,255,255,0.08); padding-bottom: 10px; }\n");
        html.append("        .slide h3 { color: #c8d7e2; font-size: 1.45em; margin-top: 18px; margin-bottom: 10px; }\n");
        html.append("        .slide p { color: #b8c7d4; line-height: 1.7; font-size: 1.05em; margin-bottom: 14px; }\n");
        html.append("        .slide table { width: 100%; border-collapse: collapse; margin: 18px 0; table-layout: fixed; }\n");
        html.append("        .slide table th, .slide table td { padding: 12px; text-align: left; border-bottom: 1px solid rgba(255,255,255,0.08); color: #dce7ef; word-break: break-word; white-space: normal; }\n");
        html.append("        .slide table th { background-color: rgba(79, 209, 197, 0.10); color: #def6f3; font-weight: 700; }\n");
        html.append("        .slide table tr:hover { background-color: rgba(255,255,255,0.03); }\n");
        html.append("        .slide code { background-color: rgba(255,255,255,0.08); padding: 2px 6px; border-radius: 6px; font-family: 'Courier New', monospace; color: #7dd3fc; }\n");
        html.append("        .slide pre { background-color: #0a1118; color: #d1e5f0; padding: 18px 50px 18px 18px; border-radius: 12px; overflow-x: auto; margin: 16px 0; border: 1px solid rgba(255,255,255,0.08); position: relative; }\n");
        html.append("        .slide pre code { background-color: transparent; color: #d1e5f0; padding: 0; }\n");
        html.append("        .method-badge { display: inline-block; padding: 9px 16px; border-radius: 8px; font-weight: 700; font-size: 0.9em; margin-right: 10px; letter-spacing: 0.3px; }\n");
        html.append("        .method-GET { background-color: #61affe; color: white; }\n");
        html.append("        .method-POST { background-color: #49cc90; color: white; }\n");
        html.append("        .method-PUT { background-color: #fca130; color: white; }\n");
        html.append("        .method-DELETE { background-color: #f93e3e; color: white; }\n");
        html.append("        .method-PATCH { background-color: #50e3c2; color: white; }\n");
        html.append("        .endpoint { font-family: 'Courier New', monospace; font-size: 1.2em; color: #f7fbff; background-color: rgba(255,255,255,0.06); padding: 12px; border-radius: 10px; display: inline-block; margin: 10px 0; border: 1px solid rgba(255,255,255,0.08); }\n");
        html.append("        .navigation { position: fixed; bottom: 24px; right: 24px; z-index: 1000; display: flex; gap: 10px; }\n");
        html.append("        .nav-btn { background: linear-gradient(120deg, #4fd1c5, #2cb3ab); color: #0a1118; border: none; padding: 12px 20px; border-radius: 10px; cursor: pointer; font-size: 15px; font-weight: 700; box-shadow: 0 12px 25px rgba(79, 209, 197, 0.35); transition: all 0.25s; }\n");
        html.append("        .nav-btn:hover { transform: translateY(-2px); box-shadow: 0 14px 28px rgba(79, 209, 197, 0.45); }\n");
        html.append("        .slide-counter { position: fixed; top: 18px; right: 18px; background-color: rgba(15,28,38,0.8); padding: 10px 16px; border-radius: 10px; font-weight: 700; color: #4fd1c5; border: 1px solid rgba(255,255,255,0.08); box-shadow: 0 10px 20px rgba(0,0,0,0.25); }\n");
        html.append("        .code-block-wrapper { position: relative; margin: 16px 0; }\n");
        html.append("        .copy-button { position: absolute; top: 10px; right: 10px; background: rgba(79, 209, 197, 0.1); border: 1px solid rgba(79, 209, 197, 0.3); border-radius: 6px; padding: 0; cursor: pointer; color: #4fd1c5; transition: all 0.2s ease; z-index: 100; display: flex; align-items: center; justify-content: center; opacity: 0.85; font-size: 0; width: 32px; height: 32px; box-shadow: 0 2px 8px rgba(0,0,0,0.2); margin: 0; }\n");
        html.append("        .copy-button:hover { background: rgba(79, 209, 197, 0.2); border-color: rgba(79, 209, 197, 0.5); opacity: 1; transform: scale(1.05); }\n");
        html.append("        .copy-button.copied { background: rgba(73, 204, 144, 0.2); border-color: rgba(73, 204, 144, 0.5); color: #49cc90; }\n");
        html.append("        .copy-button svg { width: 16px; height: 16px; }\n");
        html.append("    </style>\n");
        html.append("</head>\n");
        html.append("<body>\n");
        html.append("    <div class=\"slide-counter\"><span id=\"current\">1</span> / <span id=\"total\">1</span></div>\n");
        html.append("    <div class=\"slides-container\">\n");
        
        // Slide 1: Title
        html.append("        <div class=\"slide\" data-slide=\"1\">\n");
        html.append("            <h1>API Documentation</h1>\n");
        html.append("            <p style=\"font-size: 1.3em; color: #667eea; margin-top: 20px;\">").append(spec.getMethod()).append(" ").append(escapeHtml(spec.getEndpoint())).append("</p>\n");
        html.append("        </div>\n");
        
        // Slide 2: Endpoint Details
        html.append("        <div class=\"slide\" data-slide=\"2\">\n");
        html.append("            <h2>Endpoint Details</h2>\n");
        html.append("            <p><span class=\"method-badge method-").append(spec.getMethod()).append("\">").append(spec.getMethod()).append("</span></p>\n");
        html.append("            <p class=\"endpoint\">").append(escapeHtml(spec.getEndpoint())).append("</p>\n");
        if (spec.getUrl() != null && !spec.getUrl().equals(spec.getEndpoint())) {
            html.append("            <p style=\"margin-top: 20px;\"><strong>Full URL:</strong> <code>").append(escapeHtml(spec.getUrl())).append("</code></p>\n");
        }
        html.append("        </div>\n");
        
        // Slide 3: Authorization (if present)
        String authValue = null;
        if (spec.getHeaders() != null && !spec.getHeaders().isEmpty()) {
            authValue = spec.getHeaders().entrySet().stream()
                    .filter(e -> e.getKey().toLowerCase().contains("authorization"))
                    .map(Map.Entry::getValue)
                    .findFirst().orElse(null);
            if (authValue != null) {
                html.append("        <div class=\"slide\" data-slide=\"3\">\n");
                html.append("            <h2>Authorization</h2>\n");
                html.append("            <div class=\"code-block-wrapper\">\n");
                html.append("                <button class=\"copy-button\" onclick=\"copyToClipboard('authorization-text', this)\" aria-label=\"Copy to clipboard\" title=\"Copy to clipboard\" data-full-text-id=\"authorization-full\">\n");
                html.append("                    <svg width=\"16\" height=\"16\" viewBox=\"0 0 16 16\" fill=\"none\" xmlns=\"http://www.w3.org/2000/svg\"><path d=\"M5.5 3.5V1.5C5.5 0.671573 6.17157 0 7 0H12.5C13.3284 0 14 0.671573 14 1.5V9.5C14 10.3284 13.3284 11 12.5 11H10.5V13.5C10.5 14.3284 9.82843 15 9 15H3.5C2.67157 15 2 14.3284 2 13.5V5.5C2 4.67157 2.67157 4 3.5 4H5.5V3.5ZM6.5 4H9C9.82843 4 10.5 4.67157 10.5 5.5V10H12.5C12.7761 10 13 9.77614 13 9.5V1.5C13 1.22386 12.7761 1 12.5 1H7C6.72386 1 6.5 1.22386 6.5 1.5V4ZM3.5 5C3.22386 5 3 5.22386 3 5.5V13.5C3 13.7761 3.22386 14 3.5 14H9C9.27614 14 9.5 13.7761 9.5 13.5V5.5C9.5 5.22386 9.27614 5 9 5H3.5Z\" fill=\"currentColor\"/></svg>\n");
                html.append("                </button>\n");
                html.append("                <pre><code id=\"authorization-text\">").append(escapeHtml(authValue)).append("</code></pre>\n");
                html.append("                <script type=\"text/plain\" id=\"authorization-full\" style=\"display:none;\">").append(escapeHtml(authValue)).append("</script>\n");
                html.append("            </div>\n");
                html.append("        </div>\n");
            }
        }
        
        // Slide 4: Headers (excluding Authorization)
        if (spec.getHeaders() != null && !spec.getHeaders().isEmpty()) {
            Map<String, String> filteredHeaders = new LinkedHashMap<>();
            spec.getHeaders().forEach((key, value) -> {
                if (!key.toLowerCase().contains("authorization")) {
                    filteredHeaders.put(key, value);
                }
            });
            if (!filteredHeaders.isEmpty()) {
                html.append("        <div class=\"slide\" data-slide=\"4\">\n");
                html.append("            <h2>Headers</h2>\n");
                html.append("            <table>\n");
                html.append("                <thead>\n");
                html.append("                    <tr><th>Header</th><th>Value</th></tr>\n");
                html.append("                </thead>\n");
                html.append("                <tbody>\n");
                for (Map.Entry<String, String> entry : filteredHeaders.entrySet()) {
                    html.append("                    <tr><td><code>").append(escapeHtml(entry.getKey())).append("</code></td><td>").append(escapeHtml(entry.getValue())).append("</td></tr>\n");
                }
                html.append("                </tbody>\n");
                html.append("            </table>\n");
                html.append("        </div>\n");
            }
        }
        
        // Slide 5: Query Parameters
        if (spec.getQueryParams() != null && !spec.getQueryParams().isEmpty()) {
            html.append("        <div class=\"slide\" data-slide=\"5\">\n");
            html.append("            <h2>Query Parameters</h2>\n");
            html.append("            <table>\n");
            html.append("                <thead>\n");
            html.append("                    <tr><th>Parameter</th><th>Value</th></tr>\n");
            html.append("                </thead>\n");
            html.append("                <tbody>\n");
            for (Map.Entry<String, String> entry : spec.getQueryParams().entrySet()) {
                html.append("                    <tr><td><code>").append(escapeHtml(entry.getKey())).append("</code></td><td>").append(escapeHtml(entry.getValue())).append("</td></tr>\n");
            }
            html.append("                </tbody>\n");
            html.append("            </table>\n");
            html.append("        </div>\n");
        }
        
        // Slide 6: Request Body
        if (spec.getBody() != null && !spec.getBody().isEmpty()) {
            html.append("        <div class=\"slide\" data-slide=\"6\">\n");
            html.append("            <h2>Request Body</h2>\n");
            String body = spec.getBody();
            String bodyToDisplay = formatJsonForDisplay(body);
            // Truncate very large bodies to avoid performance issues
            if (body.length() > 100_000) {
                bodyToDisplay = formatJsonForDisplay(body.substring(0, 100_000)) + "\n\n... (Body truncated - too large to display fully, " + body.length() + " characters total)";
            }
            html.append("            <div class=\"code-block-wrapper\">\n");
            html.append("                <button class=\"copy-button\" onclick=\"copyToClipboard('request-body-text', this)\" aria-label=\"Copy to clipboard\" title=\"Copy to clipboard\" data-full-text-id=\"request-body-full\">\n");
            html.append("                    <svg width=\"16\" height=\"16\" viewBox=\"0 0 16 16\" fill=\"none\" xmlns=\"http://www.w3.org/2000/svg\"><path d=\"M5.5 3.5V1.5C5.5 0.671573 6.17157 0 7 0H12.5C13.3284 0 14 0.671573 14 1.5V9.5C14 10.3284 13.3284 11 12.5 11H10.5V13.5C10.5 14.3284 9.82843 15 9 15H3.5C2.67157 15 2 14.3284 2 13.5V5.5C2 4.67157 2.67157 4 3.5 4H5.5V3.5ZM6.5 4H9C9.82843 4 10.5 4.67157 10.5 5.5V10H12.5C12.7761 10 13 9.77614 13 9.5V1.5C13 1.22386 12.7761 1 12.5 1H7C6.72386 1 6.5 1.22386 6.5 1.5V4ZM3.5 5C3.22386 5 3 5.22386 3 5.5V13.5C3 13.7761 3.22386 14 3.5 14H9C9.27614 14 9.5 13.7761 9.5 13.5V5.5C9.5 5.22386 9.27614 5 9 5H3.5Z\" fill=\"currentColor\"/></svg>\n");
            html.append("                </button>\n");
            html.append("                <pre><code id=\"request-body-text\">").append(escapeHtml(bodyToDisplay)).append("</code></pre>\n");
            html.append("                <script type=\"application/json\" id=\"request-body-full\" style=\"display:none;\">").append(escapeHtml(body)).append("</script>\n");
            html.append("            </div>\n");
            html.append("        </div>\n");
        }
        
        // Slide 7: cURL Example
        String curlExample = generateCurlExample(spec);
        html.append("        <div class=\"slide\" data-slide=\"7\">\n");
        html.append("            <h2>cURL Example</h2>\n");
        html.append("            <div class=\"code-block-wrapper\">\n");
        html.append("                <button class=\"copy-button\" onclick=\"copyToClipboard('curl-example-text', this)\" aria-label=\"Copy to clipboard\" title=\"Copy to clipboard\" data-full-text-id=\"curl-example-full\">\n");
        html.append("                    <svg width=\"16\" height=\"16\" viewBox=\"0 0 16 16\" fill=\"none\" xmlns=\"http://www.w3.org/2000/svg\"><path d=\"M5.5 3.5V1.5C5.5 0.671573 6.17157 0 7 0H12.5C13.3284 0 14 0.671573 14 1.5V9.5C14 10.3284 13.3284 11 12.5 11H10.5V13.5C10.5 14.3284 9.82843 15 9 15H3.5C2.67157 15 2 14.3284 2 13.5V5.5C2 4.67157 2.67157 4 3.5 4H5.5V3.5ZM6.5 4H9C9.82843 4 10.5 4.67157 10.5 5.5V10H12.5C12.7761 10 13 9.77614 13 9.5V1.5C13 1.22386 12.7761 1 12.5 1H7C6.72386 1 6.5 1.22386 6.5 1.5V4ZM3.5 5C3.22386 5 3 5.22386 3 5.5V13.5C3 13.7761 3.22386 14 3.5 14H9C9.27614 14 9.5 13.7761 9.5 13.5V5.5C9.5 5.22386 9.27614 5 9 5H3.5Z\" fill=\"currentColor\"/></svg>\n");
        html.append("                </button>\n");
        html.append("                <pre><code id=\"curl-example-text\">").append(escapeHtml(curlExample)).append("</code></pre>\n");
        html.append("                <script type=\"text/plain\" id=\"curl-example-full\" style=\"display:none;\">").append(escapeHtml(curlExample)).append("</script>\n");
        html.append("            </div>\n");
        html.append("        </div>\n");
        
        // Slide 8: Notes
        html.append("        <div class=\"slide\" data-slide=\"8\">\n");
        html.append("            <h2>Notes</h2>\n");
        html.append("            <ul style=\"list-style: none; padding: 0;\">\n");
        html.append("                <li style=\"padding: 10px 0; border-bottom: 1px solid #eee;\">✓ This endpoint uses the <strong>").append(spec.getMethod()).append("</strong> HTTP method</li>\n");
        if (spec.getHeaders() != null && !spec.getHeaders().isEmpty()) {
            html.append("                <li style=\"padding: 10px 0; border-bottom: 1px solid #eee;\">✓ Make sure to include all required headers</li>\n");
        }
        if (spec.getBody() != null && !spec.getBody().isEmpty()) {
            html.append("                <li style=\"padding: 10px 0; border-bottom: 1px solid #eee;\">✓ The request body should be sent as JSON</li>\n");
        }
        html.append("            </ul>\n");
        html.append("        </div>\n");
        
        html.append("    </div>\n");
        html.append("    <div class=\"navigation\">\n");
        html.append("        <button class=\"nav-btn\" onclick=\"previousSlide()\">← Previous</button>\n");
        html.append("        <button class=\"nav-btn\" onclick=\"nextSlide()\">Next →</button>\n");
        html.append("    </div>\n");
        html.append("    <script>\n");
        html.append("        let currentSlide = 1;\n");
        html.append("        const slides = document.querySelectorAll('.slide');\n");
        html.append("        const total = slides.length;\n");
        html.append("        document.getElementById('total').textContent = total;\n");
        html.append("        function showSlide(n) {\n");
        html.append("            if (n > total) currentSlide = 1;\n");
        html.append("            if (n < 1) currentSlide = total;\n");
        html.append("            slides.forEach(slide => slide.style.display = 'none');\n");
        html.append("            slides[currentSlide - 1].style.display = 'flex';\n");
        html.append("            document.getElementById('current').textContent = currentSlide;\n");
        html.append("            window.scrollTo(0, 0);\n");
        html.append("        }\n");
        html.append("        function nextSlide() { currentSlide++; showSlide(currentSlide); }\n");
        html.append("        function previousSlide() { currentSlide--; showSlide(currentSlide); }\n");
        html.append("        document.addEventListener('keydown', (e) => {\n");
        html.append("            if (e.key === 'ArrowRight') nextSlide();\n");
        html.append("            if (e.key === 'ArrowLeft') previousSlide();\n");
        html.append("        });\n");
        html.append("        function copyToClipboard(elementId, button) {\n");
        html.append("            let text;\n");
        html.append("            if (button.dataset.fullTextId) {\n");
        html.append("                const fullTextElement = document.getElementById(button.dataset.fullTextId);\n");
        html.append("                text = fullTextElement ? fullTextElement.textContent : '';\n");
        html.append("            } else {\n");
        html.append("                const element = document.getElementById(elementId);\n");
        html.append("                text = element.textContent || element.innerText;\n");
        html.append("            }\n");
        html.append("            navigator.clipboard.writeText(text).then(() => {\n");
        html.append("                const originalHTML = button.innerHTML;\n");
        html.append("                button.innerHTML = '<svg width=\"16\" height=\"16\" viewBox=\"0 0 16 16\" fill=\"none\" xmlns=\"http://www.w3.org/2000/svg\"><path d=\"M13.5 2L6 9.5L2.5 6\" stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\" stroke-linejoin=\"round\"/></svg>';\n");
        html.append("                button.classList.add('copied');\n");
        html.append("                button.title = 'Copied!';\n");
        html.append("                setTimeout(() => {\n");
        html.append("                    button.innerHTML = originalHTML;\n");
        html.append("                    button.classList.remove('copied');\n");
        html.append("                    button.title = 'Copy to clipboard';\n");
        html.append("                }, 2000);\n");
        html.append("            }).catch(err => {\n");
        html.append("                console.error('Failed to copy:', err);\n");
        html.append("                button.innerHTML = '<svg width=\"16\" height=\"16\" viewBox=\"0 0 16 16\" fill=\"none\" xmlns=\"http://www.w3.org/2000/svg\"><path d=\"M8 4V8M8 12H8.01M15 8C15 11.866 11.866 15 8 15C4.13401 15 1 11.866 1 8C1 4.13401 4.13401 1 8 1C11.866 1 15 4.13401 15 8Z\" stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\" stroke-linejoin=\"round\"/></svg>';\n");
        html.append("                setTimeout(() => {\n");
        html.append("                    button.innerHTML = '<svg width=\"16\" height=\"16\" viewBox=\"0 0 16 16\" fill=\"none\" xmlns=\"http://www.w3.org/2000/svg\"><path d=\"M5.5 3.5V1.5C5.5 0.671573 6.17157 0 7 0H12.5C13.3284 0 14 0.671573 14 1.5V9.5C14 10.3284 13.3284 11 12.5 11H10.5V13.5C10.5 14.3284 9.82843 15 9 15H3.5C2.67157 15 2 14.3284 2 13.5V5.5C2 4.67157 2.67157 4 3.5 4H5.5V3.5ZM6.5 4H9C9.82843 4 10.5 4.67157 10.5 5.5V10H12.5C12.7761 10 13 9.77614 13 9.5V1.5C13 1.22386 12.7761 1 12.5 1H7C6.72386 1 6.5 1.22386 6.5 1.5V4ZM3.5 5C3.22386 5 3 5.22386 3 5.5V13.5C3 13.7761 3.22386 14 3.5 14H9C9.27614 14 9.5 13.7761 9.5 13.5V5.5C9.5 5.22386 9.27614 5 9 5H3.5Z\" fill=\"currentColor\"/></svg>';\n");
        html.append("                }, 2000);\n");
        html.append("            });\n");
        html.append("        }\n");
        html.append("        showSlide(1);\n");
        html.append("    </script>\n");
        html.append("</body>\n");
        html.append("</html>\n");
        
        return html.toString();
    }

    private String generateCurlExample(ApiSpec spec) {
        StringBuilder curl = new StringBuilder("curl -X ").append(spec.getMethod());
        
        if (spec.getHeaders() != null) {
            for (Map.Entry<String, String> entry : spec.getHeaders().entrySet()) {
                curl.append(" \\\n  -H \"").append(entry.getKey())
                    .append(": ").append(entry.getValue()).append("\"");
            }
        }
        
        if (spec.getBody() != null && !spec.getBody().isEmpty()) {
            curl.append(" \\\n  -d '").append(spec.getBody()).append("'");
        }
        
        curl.append(" \\\n  \"").append(spec.getUrl() != null ? spec.getUrl() : spec.getEndpoint()).append("\"");
        
        return curl.toString();
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
    
    private String formatJsonForDisplay(String json) {
        if (json == null || json.isEmpty()) {
            return "{}";
        }
        
        String trimmed = json.trim();
        
        // For very large JSON, return as-is
        if (trimmed.length() > 100_000) {
            return trimmed;
        }
        
        // Try to format JSON with proper indentation (Postman-style)
        try {
            if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
                return formatJsonWithIndentation(trimmed);
            }
            return trimmed;
        } catch (Exception e) {
            return json;
        }
    }
    
    private String formatJsonWithIndentation(String json) {
        StringBuilder formatted = new StringBuilder();
        int indentLevel = 0;
        boolean inString = false;
        boolean escapeNext = false;
        String indent = "  "; // 2 spaces like Postman
        
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            
            if (escapeNext) {
                formatted.append(c);
                escapeNext = false;
                continue;
            }
            
            if (c == '\\') {
                formatted.append(c);
                escapeNext = true;
                continue;
            }
            
            if (c == '"') {
                inString = !inString;
                formatted.append(c);
                continue;
            }
            
            if (inString) {
                formatted.append(c);
                continue;
            }
            
            switch (c) {
                case '{':
                case '[':
                    formatted.append(c);
                    indentLevel++;
                    // Check if next non-whitespace character is closing brace/bracket
                    int nextNonWhitespace = findNextNonWhitespace(json, i + 1);
                    if (nextNonWhitespace < json.length() && 
                        (json.charAt(nextNonWhitespace) == '}' || json.charAt(nextNonWhitespace) == ']')) {
                        // Empty object/array, don't add newline
                        continue;
                    }
                    formatted.append('\n');
                    formatted.append(repeatString(indent, indentLevel));
                    break;
                    
                case '}':
                case ']':
                    indentLevel--;
                    formatted.append('\n');
                    formatted.append(repeatString(indent, indentLevel));
                    formatted.append(c);
                    break;
                    
                case ',':
                    formatted.append(c);
                    // Check if next non-whitespace is closing brace/bracket
                    nextNonWhitespace = findNextNonWhitespace(json, i + 1);
                    if (nextNonWhitespace < json.length() && 
                        (json.charAt(nextNonWhitespace) == '}' || json.charAt(nextNonWhitespace) == ']')) {
                        // Don't add newline before closing
                        continue;
                    }
                    formatted.append('\n');
                    formatted.append(repeatString(indent, indentLevel));
                    break;
                    
                case ':':
                    formatted.append(c).append(' ');
                    break;
                    
                case ' ':
                case '\n':
                case '\r':
                case '\t':
                    // Skip whitespace (we'll add our own)
                    break;
                    
                default:
                    formatted.append(c);
                    break;
            }
        }
        
        return formatted.toString();
    }
    
    private int findNextNonWhitespace(String str, int start) {
        for (int i = start; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c != ' ' && c != '\n' && c != '\r' && c != '\t') {
                return i;
            }
        }
        return str.length();
    }
    
    private String repeatString(String str, int count) {
        if (count <= 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
}

