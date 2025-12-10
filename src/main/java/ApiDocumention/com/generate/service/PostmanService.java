package ApiDocumention.com.generate.service;

import ApiDocumention.com.generate.model.ApiSpec;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PostmanService {

    public String generatePostmanInstructions(ApiSpec spec) {
        StringBuilder html = new StringBuilder();
        
        // Get authorization if exists
        String authValue = null;
        boolean hasAuth = false;
        if (spec.getHeaders() != null && !spec.getHeaders().isEmpty()) {
            authValue = spec.getHeaders().entrySet().stream()
                    .filter(e -> e.getKey().toLowerCase().contains("authorization"))
                    .map(Map.Entry::getValue)
                    .findFirst().orElse(null);
            hasAuth = (authValue != null);
        }
        
        String url = spec.getUrl() != null ? spec.getUrl() : spec.getEndpoint();
        boolean hasBody = spec.getBody() != null && !spec.getBody().isEmpty();
        
        html.append("<div class=\"postman-instructions\">");
        html.append("<div class=\"postman-header\">");
        html.append("<h1>📮 How to Test This API in Postman</h1>");
        html.append("<p class=\"postman-intro\">Follow these step-by-step instructions with visual guides to test the API successfully.</p>");
        html.append("</div>");
        
        // Step 1: Method and URL
        html.append("<div class=\"postman-step\">");
        html.append("<div class=\"step-number\">1</div>");
        html.append("<div class=\"step-content\">");
        html.append("<h2>Set HTTP Method and URL</h2>");
        html.append("<p>Open Postman and configure the request method and endpoint URL.</p>");
        html.append("<div class=\"postman-demo\">");
        html.append("<div class=\"demo-box\">");
        html.append("<div class=\"demo-label\">1. Create New Request</div>");
        html.append("<div class=\"demo-text\">Click <strong>New</strong> → <strong>HTTP Request</strong></div>");
        html.append("</div>");
        html.append("<div class=\"demo-box\">");
        html.append("<div class=\"demo-label\">2. Select Method</div>");
        html.append("<div class=\"demo-method\">").append(spec.getMethod()).append("</div>");
        html.append("</div>");
        html.append("<div class=\"demo-box\">");
        html.append("<div class=\"demo-label\">3. Enter URL</div>");
        html.append("<div class=\"demo-url\">").append(escapeHtml(url)).append("</div>");
        html.append("</div>");
        html.append("</div>");
        html.append("<div class=\"postman-screenshot\">");
        html.append("<div class=\"screenshot-label\">📸 Postman Screenshot - Step 1</div>");
        html.append("<div class=\"screenshot-container\">");
        html.append(generatePostmanMockupStep1(spec.getMethod(), url));
        html.append("</div>");
        html.append("</div>");
        html.append("</div>");
        html.append("</div>");
        
        // Step 2: Authorization (if exists)
        if (hasAuth) {
            html.append("<div class=\"postman-step postman-step-critical\">");
            html.append("<div class=\"step-number step-number-critical\">2</div>");
            html.append("<div class=\"step-content\">");
            html.append("<h2>⚠️ Add Authorization Header (CRITICAL!)</h2>");
            html.append("<p class=\"warning-text\"><strong>This step is mandatory!</strong> Without the Authorization header, you will get a 401 Unauthorized error.</p>");
            html.append("<div class=\"postman-demo\">");
            html.append("<div class=\"demo-box\">");
            html.append("<div class=\"demo-label\">1. Click Headers Tab</div>");
            html.append("<div class=\"demo-text\">In Postman, click on the <strong>Headers</strong> tab below the URL bar</div>");
            html.append("</div>");
            html.append("<div class=\"demo-box\">");
            html.append("<div class=\"demo-label\">2. Add Authorization Header</div>");
            html.append("<div class=\"demo-header-row\">");
            html.append("<div class=\"demo-header-key\">Key: <code>Authorization</code></div>");
            html.append("<div class=\"demo-header-value\">Value: <code>").append(escapeHtml(authValue)).append("</code></div>");
            html.append("</div>");
            html.append("</div>");
            html.append("<div class=\"demo-box\">");
            html.append("<div class=\"demo-label\">3. Enable the Header</div>");
            html.append("<div class=\"demo-text\">Make sure the checkbox next to the Authorization header is <strong>checked</strong> ✓</div>");
            html.append("</div>");
            html.append("</div>");
        html.append("<div class=\"postman-screenshot\">");
        html.append("<div class=\"screenshot-label\">📸 Postman Screenshot - Step 2 (Authorization Header)</div>");
        html.append("<div class=\"screenshot-container\">");
        html.append(generatePostmanMockupStep2(authValue));
        html.append("</div>");
        html.append("</div>");
            html.append("</div>");
            html.append("</div>");
        }
        
        // Step 3: Request Body (if exists)
        if (hasBody) {
            int stepNum = hasAuth ? 3 : 2;
            html.append("<div class=\"postman-step\">");
            html.append("<div class=\"step-number\">").append(stepNum).append("</div>");
            html.append("<div class=\"step-content\">");
            html.append("<h2>Add Request Body</h2>");
            html.append("<p>Configure the request body with your JSON payload.</p>");
            html.append("<div class=\"postman-demo\">");
            html.append("<div class=\"demo-box\">");
            html.append("<div class=\"demo-label\">1. Click Body Tab</div>");
            html.append("<div class=\"demo-text\">Click on the <strong>Body</strong> tab in Postman</div>");
            html.append("</div>");
            html.append("<div class=\"demo-box\">");
            html.append("<div class=\"demo-label\">2. Select Raw and JSON</div>");
            html.append("<div class=\"demo-text\">Select <strong>raw</strong> option, then choose <strong>JSON</strong> from the dropdown on the right</div>");
            html.append("</div>");
            html.append("<div class=\"demo-box\">");
            html.append("<div class=\"demo-label\">3. Paste Request Body</div>");
            html.append("<div class=\"demo-code-block\">");
            html.append("<pre><code>").append(escapeHtml(formatJsonForDisplay(spec.getBody()))).append("</code></pre>");
            html.append("</div>");
            html.append("</div>");
            html.append("</div>");
        html.append("<div class=\"postman-screenshot\">");
        html.append("<div class=\"screenshot-label\">📸 Postman Screenshot - Step ").append(stepNum).append(" (Request Body)</div>");
        html.append("<div class=\"screenshot-container\">");
        html.append(generatePostmanMockupStep3(spec.getBody()));
        html.append("</div>");
        html.append("</div>");
            html.append("</div>");
            html.append("</div>");
        }
        
        // Step 4: Send Request
        int stepNum = hasBody ? (hasAuth ? 4 : 3) : (hasAuth ? 3 : 2);
        html.append("<div class=\"postman-step\">");
        html.append("<div class=\"step-number\">").append(stepNum).append("</div>");
        html.append("<div class=\"step-content\">");
        html.append("<h2>Send the Request</h2>");
        html.append("<p>Execute the request and view the response.</p>");
        html.append("<div class=\"postman-demo\">");
        html.append("<div class=\"demo-box\">");
        html.append("<div class=\"demo-label\">1. Click Send Button</div>");
        html.append("<div class=\"demo-text\">Click the blue <strong>Send</strong> button in the top right corner</div>");
        html.append("</div>");
        html.append("<div class=\"demo-box\">");
        html.append("<div class=\"demo-label\">2. View Response</div>");
        html.append("<div class=\"demo-text\">The response will appear in the bottom panel. Check the status code and response body.</div>");
        html.append("</div>");
        html.append("</div>");
        html.append("<div class=\"postman-screenshot\">");
        html.append("<div class=\"screenshot-label\">📸 Postman Screenshot - Step ").append(stepNum).append(" (Sending Request)</div>");
        html.append("<div class=\"screenshot-container\">");
        html.append(generatePostmanMockupStep4());
        html.append("</div>");
        html.append("</div>");
        html.append("</div>");
        html.append("</div>");
        
        // Common Issues
        html.append("<div class=\"postman-troubleshooting\">");
        html.append("<h2>🔧 Common Issues & Solutions</h2>");
        html.append("<div class=\"troubleshooting-list\">");
        if (hasAuth) {
            html.append("<div class=\"troubleshooting-item\">");
            html.append("<div class=\"issue-icon\">❌</div>");
            html.append("<div class=\"issue-content\">");
            html.append("<strong>401 Unauthorized Error</strong>");
            html.append("<p>Make sure you added the Authorization header in Step 2. The header must be enabled (checkbox checked).</p>");
            html.append("</div>");
            html.append("</div>");
        }
        html.append("<div class=\"troubleshooting-item\">");
        html.append("<div class=\"issue-icon\">❌</div>");
        html.append("<div class=\"issue-content\">");
        html.append("<strong>400 Bad Request</strong>");
        html.append("<p>Check that the request body is valid JSON. Also ensure Content-Type header is set to <code>application/json</code>.</p>");
        html.append("</div>");
        html.append("</div>");
        html.append("<div class=\"troubleshooting-item\">");
        html.append("<div class=\"issue-icon\">❌</div>");
        html.append("<div class=\"issue-content\">");
        html.append("<strong>404 Not Found</strong>");
        html.append("<p>Verify the URL is correct. Check for typos in the endpoint path.</p>");
        html.append("</div>");
        html.append("</div>");
        html.append("</div>");
        html.append("</div>");
        
        // Video Tutorial Section
        html.append("<div class=\"postman-video-section\">");
        html.append("<h2>🎥 Video Tutorial</h2>");
        html.append("<p class=\"video-intro\">Watch this step-by-step video tutorial to see exactly how to test this API in Postman. Follow along with the video and pause when needed.</p>");
        html.append("<div class=\"video-container\">");
        html.append("<div class=\"video-wrapper\">");
        // Using Postman's official beginner tutorial video
        html.append("<iframe class=\"postman-video\" src=\"https://www.youtube.com/embed/VywxIQ2ZXw4?rel=0&modestbranding=1\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share\" allowfullscreen title=\"Postman API Testing Tutorial\" loading=\"lazy\"></iframe>");
        html.append("</div>");
        html.append("<div class=\"video-note\">");
        html.append("<p><strong>💡 How to Use This Video:</strong></p>");
        html.append("<ul style=\"text-align: left; margin: 12px 0; padding-left: 24px; color: inherit;\">");
        html.append("<li>Watch the video to see each step demonstrated visually</li>");
        html.append("<li>Pause the video at any step to follow along in your Postman</li>");
        html.append("<li><strong>Important:</strong> Make sure to add the Authorization header in the Headers tab (shown in Step 2 above)</li>");
        html.append("<li>Use the method (").append(spec.getMethod()).append(") and URL shown in Step 1</li>");
        if (hasBody) {
            html.append("<li>Add the request body in the Body tab as shown in Step ").append(hasAuth ? "3" : "2").append("</li>");
        }
        html.append("<li>If you encounter any issues, refer to the troubleshooting section below</li>");
        html.append("</ul>");
        html.append("<div style=\"margin-top: 16px; padding: 16px; background: rgba(79, 209, 197, 0.1); border-left: 4px solid #4fd1c5; border-radius: 4px;\">");
        html.append("<p style=\"margin: 0 0 8px 0;\"><strong>📝 Quick Reference for This API:</strong></p>");
        html.append("<ul style=\"margin: 0; padding-left: 24px; color: inherit;\">");
        html.append("<li>Method: <code>").append(spec.getMethod()).append("</code></li>");
        html.append("<li>URL: <code>").append(escapeHtml(url.length() > 70 ? url.substring(0, 70) + "..." : url)).append("</code></li>");
        if (hasAuth) {
            html.append("<li>Authorization Header: <strong>Required</strong> - Add in Headers tab (see Step 2)</li>");
        }
        if (hasBody) {
            html.append("<li>Request Body: JSON format required (see Step ").append(hasAuth ? "3" : "2").append(")</li>");
        }
        html.append("</ul>");
        html.append("</div>");
        html.append("<p style=\"margin-top: 16px; font-size: 0.9em; opacity: 0.8;\">");
        html.append("💡 <strong>Tip:</strong> If the video doesn't load, you can also watch it directly on <a href=\"https://www.youtube.com/watch?v=VywxIQ2ZXw4\" target=\"_blank\" style=\"color: #4fd1c5; text-decoration: underline;\">YouTube</a>");
        html.append("</p>");
        html.append("</div>");
        html.append("</div>");
        html.append("</div>");
        
        // Download Postman Section
        html.append("<div class=\"postman-download-section\">");
        html.append("<h2>📥 Download Postman</h2>");
        html.append("<p class=\"download-intro\">Don't have Postman installed? Download it now to start testing APIs.</p>");
        html.append("<div class=\"download-buttons\">");
        html.append("<a href=\"https://www.postman.com/downloads/\" target=\"_blank\" rel=\"noopener noreferrer\" class=\"download-postman-btn\">");
        html.append("<span class=\"download-icon\">⬇️</span>");
        html.append("<span class=\"download-text\">");
        html.append("<strong>Download Postman</strong>");
        html.append("<small>Free • Windows, Mac, Linux</small>");
        html.append("</span>");
        html.append("</a>");
        html.append("<a href=\"https://www.postman.com/downloads/postman-app/\" target=\"_blank\" rel=\"noopener noreferrer\" class=\"download-postman-btn download-postman-btn-secondary\">");
        html.append("<span class=\"download-icon\">🌐</span>");
        html.append("<span class=\"download-text\">");
        html.append("<strong>Use Postman Web</strong>");
        html.append("<small>No installation required</small>");
        html.append("</span>");
        html.append("</a>");
        html.append("</div>");
        html.append("<div class=\"download-info\">");
        html.append("<p>Postman is a powerful API testing tool. After downloading, you can follow the steps above or watch the video tutorial to test this API.</p>");
        html.append("</div>");
        html.append("</div>");
        
        html.append("</div>");
        
        return html.toString();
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
        if (json == null || json.isEmpty()) return "";
        // Simple formatting - just return the JSON as-is for now
        // Can be enhanced with proper formatting later
        String trimmed = json.trim();
        if (trimmed.length() > 5000) {
            return trimmed.substring(0, 5000) + "\n... (truncated)";
        }
        return trimmed;
    }
    
    // Generate HTML/CSS mockup of Postman interface for Step 1
    private String generatePostmanMockupStep1(String method, String url) {
        StringBuilder mockup = new StringBuilder();
        mockup.append("<div class=\"postman-mockup\">");
        mockup.append("<div class=\"postman-toolbar\">");
        mockup.append("<div class=\"postman-toolbar-left\">");
        mockup.append("<span class=\"postman-icon\">📮</span>");
        mockup.append("<span class=\"postman-title\">Postman</span>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-toolbar-right\">");
        mockup.append("<span class=\"postman-btn\">Send</span>");
        mockup.append("</div>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-request-bar\">");
        mockup.append("<select class=\"postman-method-select\">");
        mockup.append("<option").append("GET".equals(method) ? " selected" : "").append(">GET</option>");
        mockup.append("<option").append("POST".equals(method) ? " selected" : "").append(">POST</option>");
        mockup.append("<option").append("PUT".equals(method) ? " selected" : "").append(">PUT</option>");
        mockup.append("<option").append("DELETE".equals(method) ? " selected" : "").append(">DELETE</option>");
        mockup.append("<option").append("PATCH".equals(method) ? " selected" : "").append(">PATCH</option>");
        mockup.append("</select>");
        mockup.append("<input type=\"text\" class=\"postman-url-input\" value=\"").append(escapeHtml(url)).append("\" readonly>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-tabs\">");
        mockup.append("<div class=\"postman-tab active\">Params</div>");
        mockup.append("<div class=\"postman-tab\">Authorization</div>");
        mockup.append("<div class=\"postman-tab\">Headers</div>");
        mockup.append("<div class=\"postman-tab\">Body</div>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-content-area\">");
        mockup.append("<p class=\"postman-hint\">Select ").append(method).append(" method and enter the URL above</p>");
        mockup.append("</div>");
        mockup.append("</div>");
        return mockup.toString();
    }
    
    // Generate HTML/CSS mockup of Postman interface for Step 2 (Authorization)
    private String generatePostmanMockupStep2(String authValue) {
        StringBuilder mockup = new StringBuilder();
        String displayValue = authValue.length() > 60 ? authValue.substring(0, 60) + "..." : authValue;
        mockup.append("<div class=\"postman-mockup\">");
        mockup.append("<div class=\"postman-toolbar\">");
        mockup.append("<div class=\"postman-toolbar-left\">");
        mockup.append("<span class=\"postman-icon\">📮</span>");
        mockup.append("<span class=\"postman-title\">Postman</span>");
        mockup.append("</div>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-tabs\">");
        mockup.append("<div class=\"postman-tab\">Params</div>");
        mockup.append("<div class=\"postman-tab\">Authorization</div>");
        mockup.append("<div class=\"postman-tab active\">Headers</div>");
        mockup.append("<div class=\"postman-tab\">Body</div>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-content-area\">");
        mockup.append("<div class=\"postman-headers-table\">");
        mockup.append("<div class=\"postman-header-row\">");
        mockup.append("<div class=\"postman-checkbox\"><input type=\"checkbox\" checked></div>");
        mockup.append("<div class=\"postman-header-key\">Authorization</div>");
        mockup.append("<div class=\"postman-header-value\">").append(escapeHtml(displayValue)).append("</div>");
        mockup.append("<div class=\"postman-header-description\"></div>");
        mockup.append("</div>");
        mockup.append("</div>");
        mockup.append("<p class=\"postman-hint\">✓ Make sure the checkbox is checked next to Authorization header</p>");
        mockup.append("</div>");
        mockup.append("</div>");
        return mockup.toString();
    }
    
    // Generate HTML/CSS mockup of Postman interface for Step 3 (Body)
    private String generatePostmanMockupStep3(String body) {
        StringBuilder mockup = new StringBuilder();
        String bodyPreview = body != null && body.length() > 200 ? body.substring(0, 200) + "..." : (body != null ? body : "");
        mockup.append("<div class=\"postman-mockup\">");
        mockup.append("<div class=\"postman-toolbar\">");
        mockup.append("<div class=\"postman-toolbar-left\">");
        mockup.append("<span class=\"postman-icon\">📮</span>");
        mockup.append("<span class=\"postman-title\">Postman</span>");
        mockup.append("</div>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-tabs\">");
        mockup.append("<div class=\"postman-tab\">Params</div>");
        mockup.append("<div class=\"postman-tab\">Authorization</div>");
        mockup.append("<div class=\"postman-tab\">Headers</div>");
        mockup.append("<div class=\"postman-tab active\">Body</div>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-content-area\">");
        mockup.append("<div class=\"postman-body-options\">");
        mockup.append("<label class=\"postman-radio\"><input type=\"radio\" name=\"body-type\" checked> <span>raw</span></label>");
        mockup.append("<label class=\"postman-radio\"><input type=\"radio\" name=\"body-type\"> <span>form-data</span></label>");
        mockup.append("<label class=\"postman-radio\"><input type=\"radio\" name=\"body-type\"> <span>x-www-form-urlencoded</span></label>");
        mockup.append("<select class=\"postman-format-select\">");
        mockup.append("<option>Text</option>");
        mockup.append("<option selected>JSON</option>");
        mockup.append("<option>XML</option>");
        mockup.append("</select>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-body-editor\">");
        mockup.append("<pre class=\"postman-code\">").append(escapeHtml(bodyPreview)).append("</pre>");
        mockup.append("</div>");
        mockup.append("<p class=\"postman-hint\">Select 'raw' and 'JSON', then paste your request body</p>");
        mockup.append("</div>");
        mockup.append("</div>");
        return mockup.toString();
    }
    
    // Generate HTML/CSS mockup of Postman interface for Step 4 (Send)
    private String generatePostmanMockupStep4() {
        StringBuilder mockup = new StringBuilder();
        mockup.append("<div class=\"postman-mockup\">");
        mockup.append("<div class=\"postman-toolbar\">");
        mockup.append("<div class=\"postman-toolbar-left\">");
        mockup.append("<span class=\"postman-icon\">📮</span>");
        mockup.append("<span class=\"postman-title\">Postman</span>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-toolbar-right\">");
        mockup.append("<span class=\"postman-btn postman-btn-primary\">Send</span>");
        mockup.append("</div>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-response-area\">");
        mockup.append("<div class=\"postman-response-header\">");
        mockup.append("<span class=\"postman-status\">Status: <span class=\"status-success\">200 OK</span></span>");
        mockup.append("<span class=\"postman-time\">Time: 245 ms</span>");
        mockup.append("<span class=\"postman-size\">Size: 1.2 KB</span>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-response-tabs\">");
        mockup.append("<div class=\"postman-response-tab active\">Body</div>");
        mockup.append("<div class=\"postman-response-tab\">Headers</div>");
        mockup.append("</div>");
        mockup.append("<div class=\"postman-response-body\">");
        mockup.append("<pre class=\"postman-response-json\">{\n  \"success\": true,\n  \"message\": \"Request processed successfully\"\n}</pre>");
        mockup.append("</div>");
        mockup.append("</div>");
        mockup.append("<p class=\"postman-hint\">Click 'Send' button and view the response below</p>");
        mockup.append("</div>");
        return mockup.toString();
    }
}

