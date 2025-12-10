package ApiDocumention.com.generate.service;

import ApiDocumention.com.generate.model.ApiSpec;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MarkdownService {

    public String generateMarkdown(ApiSpec spec) {
        StringBuilder md = new StringBuilder();
        
        // Title
        md.append("# API Documentation\n\n");
        
        // Method & Endpoint Section
        md.append("## ").append(spec.getMethod()).append(" ").append(spec.getEndpoint()).append("\n\n");
        if (spec.getUrl() != null && !spec.getUrl().equals(spec.getEndpoint())) {
            md.append("**URL:** `").append(spec.getUrl()).append("`\n\n");
        }

        // Authorization Section
        boolean hasAuth = false;
        String authValue = null;
        if (spec.getHeaders() != null && !spec.getHeaders().isEmpty()) {
            String auth = spec.getHeaders().entrySet().stream()
                    .filter(e -> e.getKey().toLowerCase().contains("authorization"))
                    .map(Map.Entry::getValue)
                    .findFirst().orElse(null);
            if (auth != null) {
                hasAuth = true;
                authValue = auth;
                md.append("## Authorization\n\n");
                md.append("`").append(auth).append("`\n\n");
            }
        }
        
        
        // Request Body Section
        if (spec.getBody() != null && !spec.getBody().isEmpty()) {
            md.append("## Request Body\n\n");
            
            // Check if body is array or object
            String bodyTrimmed = spec.getBody().trim();
            boolean isArray = bodyTrimmed.startsWith("[");
            boolean isObject = bodyTrimmed.startsWith("{");
            
            if (isArray) {
                md.append("*Note: Request body is a JSON array.*\n\n");
            }
            
            md.append("```json\n");
            md.append(formatJson(spec.getBody()));
            md.append("\n```\n\n");

            // Payload Description table with all fields from JSON
            // Only extract fields if body is not too large
            if (spec.getBody().length() <= 5_000_000) {
                try {
                    Map<String, String> fieldTypes = extractAllFields(spec.getBody());
                    if (!fieldTypes.isEmpty()) {
                        md.append("## Payload Description\n\n");
                        md.append("| Field | Type | Description |\n");
                        md.append("| --- | --- | --- |\n");
                        int fieldCount = 0;
                        int maxFieldsToShow = 1000; // Limit fields shown in table
                        for (Map.Entry<String, String> e : fieldTypes.entrySet()) {
                            if (fieldCount >= maxFieldsToShow) {
                                md.append("| ... | ... | (Additional fields truncated - too many fields to display) |\n");
                                break;
                            }
                            String description = generateDescription(e.getKey(), e.getValue());
                            md.append("| `").append(escapeMarkdown(e.getKey()))
                              .append("` | ").append(escapeMarkdown(e.getValue()))
                              .append(" | ").append(escapeMarkdown(description))
                              .append(" |\n");
                            fieldCount++;
                        }
                        md.append("\n");
                    } else if (isArray) {
                        md.append("## Payload Description\n\n");
                        md.append("*Note: This is a JSON array. Fields are extracted from the first array element(s).*\n\n");
                    }
                } catch (Exception e) {
                    // If extraction fails, just show a note
                    md.append("## Payload Description\n\n");
                    md.append("*Note: Unable to extract field descriptions. The payload may be too complex or malformed.*\n\n");
                }
            } else {
                md.append("## Payload Description\n\n");
                md.append("*Note: Payload is too large to extract all fields. Showing request body only.*\n\n");
            }
        }
        
        // Add notes section at the end
        md.append("## Notes\n\n");
        if (spec.getBody() != null && !spec.getBody().isEmpty()) {
            String bodyTrimmed = spec.getBody().trim();
            boolean isArray = bodyTrimmed.startsWith("[");
            
            if (isArray) {
                md.append("- **Request Body Format**: This API expects a JSON array. The payload should be sent as an array of objects.\n");
                md.append("- **Field Extraction**: Field descriptions shown above are extracted from the first array element(s) for reference.\n");
                md.append("- **Multiple Items**: You can send multiple items in the array. Each item should follow the same structure as shown in the payload description.\n\n");
            } else {
                md.append("- **Request Body Format**: This API expects a JSON object in the request body.\n");
                md.append("- **Content-Type**: Make sure to set the `Content-Type` header to `application/json` when sending the request.\n\n");
            }
        }
        
        md.append("---\n\n");
        md.append("*Generated by API Documentation Generator*\n");
        
        return md.toString();
    }

    private boolean isInvoiceImport(ApiSpec spec) {
        if (spec.getUrl() == null) return false;
        return spec.getUrl().contains("/invoices/ajax_import_request");
    }

    private void appendInvoiceImportTemplate(StringBuilder md, ApiSpec spec) {
        md.append("## Direct Invoice API Document\n\n");
        md.append("**POST URL**\n\n");
        md.append("`").append(spec.getUrl() != null ? spec.getUrl() : "https://qa.intelaccounts.in/prapp/index.php//invoices/ajax_import_request").append("`\n\n");

        md.append("**Authorization (Bearer token)**\n\n");
        md.append("`<your-token-here>`\n\n");

        md.append("**Headers**\n\n");
        md.append("| Header | Value |\n");
        md.append("| --- | --- |\n");
        md.append("| Content-Type | application/json |\n");
        md.append("| Authorization | Bearer <token> |\n\n");

        md.append("## Sample cURL\n\n");
        md.append("```bash\n");
        md.append("curl -X POST \"").append(spec.getUrl() != null ? spec.getUrl() : "https://qa.intelaccounts.in/prapp/index.php//invoices/ajax_import_request").append("\" \\\n");
        md.append("  -H \"Content-Type: application/json\" \\\n");
        md.append("  -H \"Authorization: Bearer <token>\" \\\n");
        md.append("  -d @invoice_payload.json\n");
        md.append("```\n\n");

        md.append("## Sample Payload (skeleton)\n\n");
        md.append("```json\n");
        md.append(getInvoicePayloadSample());
        md.append("\n```\n\n");

        md.append("## Payload Description\n\n");
        md.append("| Field | Type | Description |\n");
        md.append("| --- | --- | --- |\n");
        for (String row : getInvoicePayloadDescription()) {
            md.append(row).append("\n");
        }
        md.append("\n");
    }

    private String getInvoicePayloadSample() {
        return "{\n" +
                "  \"pan_na\": \"0\",\n" +
                "  \"raise_non_po_based_inv\": \"0\",\n" +
                "  \"msme\": \"0\",\n" +
                "  \"invoice_id\": \"\",\n" +
                "  \"is_rejected_invoice\": \"0\",\n" +
                "  \"draft_invoice_id\": \"\",\n" +
                "  \"drafted_invoice_id\": \"\",\n" +
                "  \"is_draft\": \"0\",\n" +
                "  \"journal_date\": \"2025-12-08\",\n" +
                "  \"accural_entry_date\": \"2025-12-08\",\n" +
                "  \"inv_msg_fo_vendor_out_ind\": \"\",\n" +
                "  \"section_206ab_verified_msg\": \"\",\n" +
                "  \"tds_attachments\": [],\n" +
                "  \"zero_paid_price_allowed\": \"0\",\n" +
                "  \"userid\": \"123\",\n" +
                "  \"attachment\": [],\n" +
                "  \"supporting_document_attachment\": [],\n" +
                "  \"company_id\": 10,\n" +
                "  \"tds_rate\": \"0.0\",\n" +
                "  \"section_name\": \"\",\n" +
                "  \"adjusted_amount\": \"0\",\n" +
                "  \"product_total_amount\": 0,\n" +
                "  \"invoice_total\": \"0\",\n" +
                "  \"invoice_items\": [],\n" +
                "  \"bill_location\": \"1\",\n" +
                "  \"invoice_date\": \"2025-12-08\",\n" +
                "  \"invoice_due_date\": \"2025-12-15\",\n" +
                "  \"tds_calculated\": \"0\",\n" +
                "  \"invoice_approvals\": [],\n" +
                "  \"freight_cost\": \"0\",\n" +
                "  \"installation_charge\": \"0\",\n" +
                "  \"less_discount\": \"0\",\n" +
                "  \"invoice_no\": \"\",\n" +
                "  \"total_tds_amount\": \"0\",\n" +
                "  \"tds_amount\": \"0\",\n" +
                "  \"previous_tds_amount\": \"0\",\n" +
                "  \"is_ddc_previous_tds_amount\": \"0\",\n" +
                "  \"old_invoice_ids\": [],\n" +
                "  \"invoice_total_tax\": \"0\",\n" +
                "  \"remaining_amount\": \"0\",\n" +
                "  \"total_paid_amount\": 0,\n" +
                "  \"total_invoice_amount\": 0,\n" +
                "  \"total_amount_difference\": \"0\",\n" +
                "  \"total_paid_tax\": \"0\",\n" +
                "  \"total_invoice_tax\": \"0\",\n" +
                "  \"total_tax_difference\": \"0\",\n" +
                "  \"grandTotal_paid_amount\": \"0\",\n" +
                "  \"grandTotal_invoice_amount\": \"0\"\n" +
                "}";
    }

    private String[] getInvoicePayloadDescription() {
        return new String[] {
                "| pan_na | str | PAN not available flag (0 or 1) |",
                "| raise_non_po_based_inv | str | Flag to raise non-PO based invoice (0 or 1) |",
                "| msme | str | MSME vendor flag (0 or 1) |",
                "| invoice_id | str | Existing invoice ID (empty for new invoice) |",
                "| is_rejected_invoice | str | Flag indicating if invoice is rejected (0 or 1) |",
                "| draft_invoice_id | str | Draft invoice ID |",
                "| drafted_invoice_id | str | Drafted invoice ID |",
                "| is_draft | str | Draft status flag (0 or 1) |",
                "| journal_date | str | Journal entry date |",
                "| accural_entry_date | str | Accrual entry date |",
                "| inv_msg_fo_vendor_out_ind | str | Invoice message for vendor out indicator |",
                "| section_206ab_verified_msg | str | Section 206AB verification message |",
                "| tds_attachments | array | List of TDS attachment files |",
                "| zero_paid_price_allowed | str | Flag to allow zero paid price (0 or 1) |",
                "| userid | str | User ID who created the invoice |",
                "| attachment | array | List of invoice attachment files |",
                "| supporting_document_attachment | array | List of supporting document attachments |",
                "| company_id | int | Company ID |",
                "| tds_rate | str | TDS rate percentage |",
                "| section_name | str | TDS section name |",
                "| adjusted_amount | str | Adjusted amount for invoice |",
                "| product_total_amount | int | Total amount of all products |",
                "| invoice_total | str | Total invoice amount |",
                "| invoice_items | array | Array of invoice line items |",
                "| bill_location | str | Billing location ID |",
                "| invoice_date | str | Invoice date (YYYY-MM-DD format) |",
                "| invoice_due_date | str | Invoice due date (YYYY-MM-DD format) |",
                "| tds_calculated | str | Calculated TDS amount |",
                "| invoice_approvals | array | Array of approval objects |",
                "| freight_cost | str | Freight cost amount |",
                "| installation_charge | str | Installation charge amount |",
                "| less_discount | str | Discount amount to be deducted |",
                "| invoice_no | str | Invoice number |",
                "| total_tds_amount | str | Total TDS amount |",
                "| tds_amount | str | TDS amount |",
                "| previous_tds_amount | str | Previous TDS amount |",
                "| is_ddc_previous_tds_amount | str | DDC previous TDS amount flag |",
                "| old_invoice_ids | array | Array of old invoice IDs |",
                "| invoice_total_tax | str | Total tax on invoice |",
                "| remaining_amount | str | Remaining amount to be paid |",
                "| total_paid_amount | int | Total paid amount |",
                "| total_invoice_amount | int | Total invoice amount |",
                "| total_amount_difference | str | Difference between paid and invoice amount |",
                "| total_paid_tax | str | Total paid tax amount |",
                "| total_invoice_tax | str | Total invoice tax amount |",
                "| total_tax_difference | str | Difference in tax amounts |",
                "| grandTotal_paid_amount | str | Grand total paid amount |",
                "| grandTotal_invoice_amount | str | Grand total invoice amount |"
        };
    }

    private String generateCurlExample(ApiSpec spec) {
        StringBuilder curl = new StringBuilder("curl -X ").append(spec.getMethod());
        
        // Add headers
        if (spec.getHeaders() != null) {
            for (Map.Entry<String, String> entry : spec.getHeaders().entrySet()) {
                curl.append(" \\\n  -H \"").append(entry.getKey())
                    .append(": ").append(entry.getValue()).append("\"");
            }
        }
        
        // Add body
        if (spec.getBody() != null && !spec.getBody().isEmpty()) {
            curl.append(" \\\n  -d '").append(spec.getBody()).append("'");
        }
        
        // Add URL
        curl.append(" \\\n  \"").append(spec.getUrl() != null ? spec.getUrl() : spec.getEndpoint()).append("\"");
        
        return curl.toString();
    }

    private String escapeMarkdown(String text) {
        if (text == null) return "";
        return text.replace("|", "\\|")
                   .replace("\n", " ")
                   .replace("\r", "");
    }

    private String formatJson(String json) {
        if (json == null || json.isEmpty()) {
            return "{}";
        }
        
        String trimmed = json.trim();
        
        // For very large JSON, skip formatting to avoid performance issues
        if (trimmed.length() > 1_000_000) { // 1MB limit for formatting
            if (trimmed.length() > 50000) {
                return trimmed.substring(0, 50000) + "\n... (JSON truncated - too large to display fully)";
            }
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

    // Extract all fields from JSON including nested ones
    private Map<String, String> extractAllFields(String rawJson) {
        Map<String, String> types = new LinkedHashMap<>();
        
        // Skip extraction for very large JSON to avoid performance issues
        if (rawJson == null || rawJson.length() > 5_000_000) { // 5MB limit for field extraction
            return types; // Return empty map for very large JSON
        }
        
        try {
            // Limit recursion depth and field count for very large JSON
            int maxFields = 5000; // Reduced limit to prevent memory issues
            int maxDepth = 15; // Reduced recursion depth
            
            extractFieldsRecursive(rawJson.trim(), "", types, 0, maxDepth, maxFields);
        } catch (StackOverflowError e) {
            // JSON too deeply nested, use simple extraction
            extractFieldsSimple(rawJson, types);
        } catch (OutOfMemoryError e) {
            // Out of memory, return what we have
            return types;
        } catch (Exception e) {
            // Fallback to simple extraction
            try {
                extractFieldsSimple(rawJson, types);
            } catch (Exception ex) {
                // If even simple extraction fails, return empty map
                return types;
            }
        }
        return types;
    }

    private void extractFieldsRecursive(String json, String prefix, Map<String, String> types, int currentDepth, int maxDepth, int maxFields) {
        if (json == null || json.trim().isEmpty()) return;
        
        // Check depth limit
        if (currentDepth >= maxDepth) {
            extractFieldsSimple(json, types);
            return;
        }
        
        // Check field count limit
        if (types.size() >= maxFields) {
            return;
        }
        
        // Skip very large JSON strings to avoid performance issues
        if (json.length() > 1_000_000) {
            return;
        }
        
        String trimmed = json.trim();
        
        // Handle JSON arrays - extract fields from first element(s)
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            // Remove outer brackets
            String arrayContent = trimmed.substring(1, trimmed.length() - 1).trim();
            if (arrayContent.isEmpty()) {
                types.put(prefix.isEmpty() ? "array" : prefix, "array");
                return;
            }
            
            // Extract first few array elements (limit to 3 to avoid performance issues)
            List<String> elements = extractArrayElements(arrayContent, 3);
            for (int i = 0; i < elements.size() && types.size() < maxFields; i++) {
                String element = elements.get(i);
                String elementPrefix = prefix.isEmpty() ? "array[" + i + "]" : prefix + "[" + i + "]";
                
                // If element is an object, recursively extract its fields
                if (element.trim().startsWith("{") && element.trim().endsWith("}")) {
                    extractFieldsRecursive(element, elementPrefix, types, currentDepth, maxDepth, maxFields);
                } else {
                    // For non-object elements, just record the type
                    String type = inferType(element);
                    types.put(elementPrefix, type);
                }
            }
            return;
        }
        
        // Handle JSON objects
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) {
            extractFieldsSimple(json, types);
            return;
        }
        
        // Remove outer braces
        trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
        if (trimmed.isEmpty()) return;
        
        // Split by comma, but respect quotes and nested objects/arrays
        List<String> pairs = new ArrayList<>();
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        StringBuilder current = new StringBuilder();
        
        for (char c : trimmed.toCharArray()) {
            if (escaped) {
                current.append(c);
                escaped = false;
                continue;
            }
            if (c == '\\') {
                escaped = true;
                current.append(c);
                continue;
            }
            if (c == '"') {
                inString = !inString;
                current.append(c);
                continue;
            }
            if (!inString) {
                if (c == '{' || c == '[') {
                    depth++;
                    current.append(c);
                    continue;
                }
                if (c == '}' || c == ']') {
                    depth--;
                    current.append(c);
                    continue;
                }
                if (c == ',' && depth == 0) {
                    pairs.add(current.toString().trim());
                    current = new StringBuilder();
                    continue;
                }
            }
            current.append(c);
        }
        if (current.length() > 0) {
            pairs.add(current.toString().trim());
        }
        
        for (String pair : pairs) {
            if (pair.isEmpty()) continue;
            int colonIndex = -1;
            depth = 0;
            inString = false;
            escaped = false;
            
            for (int i = 0; i < pair.length(); i++) {
                char c = pair.charAt(i);
                if (escaped) {
                    escaped = false;
                    continue;
                }
                if (c == '\\') {
                    escaped = true;
                    continue;
                }
                if (c == '"') {
                    inString = !inString;
                    continue;
                }
                if (!inString && c == ':' && depth == 0) {
                    colonIndex = i;
                    break;
                }
                if (!inString) {
                    if (c == '{' || c == '[') depth++;
                    if (c == '}' || c == ']') depth--;
                }
            }
            
            if (colonIndex > 0) {
                String key = pair.substring(0, colonIndex).trim();
                String value = pair.substring(colonIndex + 1).trim();
                
                key = key.replaceAll("^\"|\"$", "");
                if (key.isEmpty()) continue;
                
                String fullKey = prefix.isEmpty() ? key : prefix + "." + key;
                String type = inferType(value);
                
                types.put(fullKey, type);
                
                // Recursively extract nested objects (with depth limit)
                // Skip if value is too large or if we've hit limits
                if (value.startsWith("{") && value.endsWith("}") && 
                    currentDepth < maxDepth && 
                    types.size() < maxFields &&
                    value.length() < 500_000) { // Skip very large nested objects
                    extractFieldsRecursive(value, fullKey, types, currentDepth + 1, maxDepth, maxFields);
                }
                // Skip arrays - they can be very large and cause performance issues
                // Arrays are already identified by type inference
            }
        }
    }

    private void extractFieldsSimple(String json, Map<String, String> types) {
        try {
            String cleaned = json.trim();
            
            // Handle arrays
            if (cleaned.startsWith("[") && cleaned.endsWith("]")) {
                cleaned = cleaned.substring(1, cleaned.length() - 1).trim();
                if (cleaned.isEmpty()) {
                    types.put("array", "array");
                    return;
                }
                // Extract first element if it's an object
                List<String> elements = extractArrayElements(cleaned, 1);
                if (!elements.isEmpty() && elements.get(0).trim().startsWith("{")) {
                    extractFieldsSimple(elements.get(0), types);
                } else {
                    types.put("array", inferType(cleaned));
                }
                return;
            }
            
            // Handle objects
            if (cleaned.startsWith("{") && cleaned.endsWith("}")) {
                cleaned = cleaned.substring(1, cleaned.length() - 1);
            }
            String[] pairs = cleaned.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
            for (String pair : pairs) {
                String[] kv = pair.split(":(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", 2);
                if (kv.length != 2) continue;
                String key = kv[0].trim();
                key = key.replaceAll("^\"|\"$", "");
                String value = kv[1].trim();
                String type = inferType(value);
                if (!key.isEmpty()) {
                    types.put(key, type);
                }
            }
        } catch (Exception ignored) {
        }
    }
    
    // Extract array elements respecting nested structures
    private List<String> extractArrayElements(String arrayContent, int maxElements) {
        List<String> elements = new ArrayList<>();
        if (arrayContent == null || arrayContent.trim().isEmpty()) {
            return elements;
        }
        
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        StringBuilder current = new StringBuilder();
        
        for (char c : arrayContent.toCharArray()) {
            if (escaped) {
                current.append(c);
                escaped = false;
                continue;
            }
            if (c == '\\') {
                escaped = true;
                current.append(c);
                continue;
            }
            if (c == '"') {
                inString = !inString;
                current.append(c);
                continue;
            }
            if (!inString) {
                if (c == '{' || c == '[') {
                    depth++;
                    current.append(c);
                    continue;
                }
                if (c == '}' || c == ']') {
                    depth--;
                    current.append(c);
                    continue;
                }
                if (c == ',' && depth == 0) {
                    String element = current.toString().trim();
                    if (!element.isEmpty()) {
                        elements.add(element);
                        if (elements.size() >= maxElements) {
                            break;
                        }
                    }
                    current = new StringBuilder();
                    continue;
                }
            }
            current.append(c);
        }
        
        // Add the last element if any
        String lastElement = current.toString().trim();
        if (!lastElement.isEmpty() && elements.size() < maxElements) {
            elements.add(lastElement);
        }
        
        return elements;
    }

    private String inferType(String value) {
        if (value == null || value.equals("null")) return "string";
        String v = value.trim();
        if (v.isEmpty()) return "string";
        
        // Check for arrays
        if (v.startsWith("[") && v.endsWith("]")) {
            if (v.length() == 2) return "array";
            // Try to infer array element type
            String inner = v.substring(1, v.length() - 1).trim();
            if (inner.isEmpty()) return "array";
            if (inner.startsWith("{")) return "array<object>";
            if (inner.startsWith("\"")) return "array<string>";
            if (inner.matches("-?\\d+(\\.\\d+)?")) return "array<number>";
            return "array";
        }
        
        // Check for objects
        if (v.startsWith("{") && v.endsWith("}")) {
            return "object";
        }
        
        // Check for strings (quoted)
        if (v.startsWith("\"") && v.endsWith("\"")) {
            return "string";
        }
        
        // Check for booleans
        if (v.equals("true") || v.equals("false")) {
            return "boolean";
        }
        
        // Check for numbers
        if (v.matches("-?\\d+(\\.\\d+)?")) {
            return v.contains(".") ? "number" : "number";
        }
        
        // Default to string
        return "string";
    }

    private String generateDescription(String fieldName, String fieldType) {
        if (fieldName == null || fieldName.isEmpty()) return "";
        
        String name = fieldName.toLowerCase();
        String description = "";
        
        // Handle nested fields (e.g., "device_info.browser")
        String baseField = fieldName;
        if (fieldName.contains(".")) {
            String[] parts = fieldName.split("\\.");
            baseField = parts[parts.length - 1];
            name = baseField.toLowerCase();
        }
        
        // Common field patterns and their descriptions
        if (name.contains("id") && !name.contains("valid")) {
            if (name.contains("user")) return "User ID.";
            if (name.contains("company")) return "Company ID.";
            if (name.contains("customer")) return "Customer ID.";
            if (name.contains("vendor")) return "Vendor ID.";
            if (name.contains("invoice")) return "Invoice ID.";
            if (name.contains("product")) return "Product ID.";
            if (name.contains("approval")) return "Approval ID.";
            if (name.contains("employee")) return "Employee ID.";
            if (name.contains("location")) return "Location ID.";
            if (name.contains("project")) return "Project ID.";
            if (name.contains("task")) return "Task ID.";
            if (name.contains("account")) return "Account ID.";
            if (name.contains("role")) return "Role ID.";
            return "ID identifier.";
        }
        
        if (name.contains("name")) {
            if (name.contains("company")) return "Company name.";
            if (name.contains("customer")) return "Customer name.";
            if (name.contains("vendor")) return "Vendor name.";
            if (name.contains("product")) return "Product name.";
            if (name.contains("location")) return "Location name.";
            if (name.contains("person")) return "Name of the person.";
            if (name.contains("contact")) return "Contact person name.";
            return "Name field.";
        }
        
        if (name.contains("email")) {
            return "Email address.";
        }
        
        if (name.contains("phone") || name.contains("mobile") || name.contains("number") && name.contains("phone")) {
            return "Phone or mobile number.";
        }
        
        if (name.contains("date")) {
            if (name.contains("due")) return "Due date (YYYY-MM-DD format).";
            if (name.contains("invoice")) return "Invoice date (YYYY-MM-DD format).";
            if (name.contains("customer")) return "Customer invoice date (YYYY-MM-DD format).";
            if (name.contains("journal")) return "Journal entry date.";
            if (name.contains("accrual")) return "Accrual entry date.";
            if (name.contains("validity")) return "Validity date.";
            if (name.contains("po")) return "PO date.";
            return "Date field (YYYY-MM-DD format).";
        }
        
        if (name.contains("amount") || name.contains("total") || name.contains("price") || name.contains("cost")) {
            if (name.contains("invoice")) {
                if (name.contains("total")) return "Total invoice amount.";
                if (name.contains("tax")) return "Total tax amount on invoice.";
                if (name.contains("grand")) return "Grand total invoice amount.";
            }
            if (name.contains("paid")) {
                if (name.contains("total")) return "Total paid amount.";
                if (name.contains("tax")) return "Total paid tax amount.";
                if (name.contains("grand")) return "Grand total paid amount.";
            }
            if (name.contains("tds")) return "TDS amount.";
            if (name.contains("discount")) return "Discount amount.";
            if (name.contains("freight")) return "Freight cost amount.";
            if (name.contains("installation")) return "Installation charge amount.";
            if (name.contains("adjusted")) return "Adjusted amount for invoice.";
            if (name.contains("remaining")) return "Remaining amount to be paid.";
            if (name.contains("difference")) return "Difference between amounts.";
            if (name.contains("unit")) return "Unit price.";
            if (name.contains("product")) return "Product unit price.";
            if (name.contains("conversion")) return "Conversion unit price.";
            return "Amount or price value.";
        }
        
        if (name.contains("code")) {
            if (name.contains("vendor")) return "Unique code assigned to vendor.";
            if (name.contains("customer")) return "Customer code.";
            if (name.contains("tds")) return "TDS code number.";
            if (name.contains("hsn")) return "HSN code.";
            if (name.contains("ifsc")) return "IFSC code.";
            return "Code identifier.";
        }
        
        if (name.contains("number")) {
            if (name.contains("invoice")) return "Invoice number.";
            if (name.contains("pan")) return "PAN number.";
            if (name.contains("gst")) return "GSTIN number.";
            if (name.contains("account")) return "Bank account number.";
            if (name.contains("adhaar") || name.contains("aadhaar")) return "Aadhaar number.";
            if (name.contains("po")) return "Customer PO number.";
            if (name.contains("eid")) return "EID number.";
            if (name.contains("vehicle")) return "Vehicle number.";
            return "Number field.";
        }
        
        if (name.contains("rate")) {
            if (name.contains("tds")) return "TDS rate percentage.";
            if (name.contains("conversion")) return "Conversion rate.";
            if (name.contains("merchant")) return "Merchant rate.";
            return "Rate value.";
        }
        
        if (name.contains("status") || name.contains("approval")) {
            if (name.contains("approval")) {
                if (name.contains("vendor")) return "Vendor approval list.";
                if (name.contains("invoice")) return "Invoice approval list.";
                return "Approval status or list.";
            }
            return "Status field.";
        }
        
        if (name.contains("flag") || name.contains("is_") || name.contains("_flag")) {
            if (name.contains("update") && name.contains("approval")) return "Whether creation is part of approval workflow.";
            if (name.contains("pan") && name.contains("na")) return "PAN Not Applicable flag.";
            if (name.contains("draft")) return "Draft status flag.";
            if (name.contains("rejected")) return "Flag indicating if invoice is rejected.";
            if (name.contains("ddc")) return "DDC flag.";
            if (name.contains("validated")) return "Validation flag.";
            if (name.contains("editable")) return "Editable flag.";
            if (name.contains("vendor")) return "Vendor flag.";
            if (name.contains("e_commerce")) return "E-commerce flag.";
            if (name.contains("sales_invoice_raised")) return "Sales invoice raised flag.";
            if (name.contains("unbilled")) return "Unbilled journal entry flag.";
            if (name.contains("exclude") && name.contains("gst")) return "Exclude GST flag.";
            if (name.contains("send") && name.contains("mail")) return "Send email flag.";
            if (name.contains("send") && name.contains("vendor")) return "Send vendor login details flag.";
            if (name.contains("hold") && name.contains("payment")) return "Hold payment flag.";
            if (name.contains("blacklisted")) return "Blacklisted flag.";
            if (name.contains("related") && name.contains("party")) return "Related party flag.";
            if (name.contains("apply") && name.contains("tds")) return "Whether TDS applies.";
            if (name.contains("zero") && name.contains("paid")) return "Flag to allow zero paid price.";
            if (name.contains("raise") && name.contains("non") && name.contains("po")) return "Flag to raise non-PO based invoice.";
            if (name.contains("msme")) return "MSME vendor flag.";
            if (name.contains("e_invoice")) return "E-invoice applicable flag.";
            if (name.contains("different") && name.contains("currency")) return "Different document currency flag.";
            if (name.contains("merchant") && name.contains("export")) return "Merchant export flag.";
            if (name.contains("bar_code")) return "Bar code field flag.";
            if (name.contains("custom") && name.contains("ship")) return "Custom ship to location flag.";
            if (name.contains("tax_free")) return "Tax free flag.";
            if (name.contains("lut")) return "LUT validation flag.";
            if (name.contains("override")) return "Override flag.";
            return "Boolean flag (0 or 1).";
        }
        
        if (name.contains("attachment") || name.contains("document")) {
            if (name.contains("tds")) return "List of TDS attachment files.";
            if (name.contains("supporting")) return "List of supporting document attachments.";
            return "List of attachment files.";
        }
        
        if (name.contains("item") || name.contains("items")) {
            if (name.contains("invoice")) return "Array of invoice line items.";
            return "Array of items.";
        }
        
        if (name.contains("array") || fieldType.contains("array")) {
            if (name.contains("approval")) return "Array of approval objects.";
            if (name.contains("role")) return "Roles assigned.";
            if (name.contains("restrict")) return "Restriction categories.";
            if (name.contains("currency")) return "Document currency list.";
            if (name.contains("old") && name.contains("invoice")) return "Array of old invoice IDs.";
            if (name.contains("email")) {
                if (name.contains("cc")) return "Email CC recipients list.";
                if (name.contains("to")) return "Email TO recipients list.";
                return "Email recipients list.";
            }
            if (name.contains("bar_code")) return "Bar code list.";
            if (name.contains("nick")) return "Nick name list.";
            if (name.contains("crm")) return "CRM manager list.";
            return "Array or list of items.";
        }
        
        if (name.contains("location")) {
            if (name.contains("bill")) return "Billing location ID.";
            if (name.contains("ship")) return "Shipping location ID.";
            if (name.contains("customer")) {
                if (name.contains("bill")) return "Customer billing location ID.";
                if (name.contains("ship")) return "Customer shipping location ID.";
            }
            if (name.contains("company")) {
                if (name.contains("bill")) return "Company billing location ID.";
                if (name.contains("ship")) return "Company shipping location ID.";
            }
            if (name.contains("place") && name.contains("supply")) return "Place of supply ID.";
            return "Location identifier.";
        }
        
        if (name.contains("address")) {
            return "Address field.";
        }
        
        if (name.contains("pincode") || name.contains("zip")) {
            return "Pincode or ZIP code.";
        }
        
        if (name.contains("country") || name.contains("state") || name.contains("city")) {
            if (name.contains("country")) return "Country ID.";
            if (name.contains("state")) return "State ID.";
            if (name.contains("city")) return "City ID.";
        }
        
        if (name.contains("currency")) {
            if (name.contains("document")) return "Document currency.";
            if (name.contains("default")) return "Default document currency.";
            if (name.contains("reporting")) return "Reporting currency.";
            return "Currency identifier.";
        }
        
        if (name.contains("type")) {
            if (name.contains("product")) return "Product type (goods/services).";
            if (name.contains("entity")) return "Entity type.";
            if (name.contains("income") && name.contains("tax")) return "Income tax type.";
            if (name.contains("invoice")) return "Invoice type.";
            if (name.contains("unit")) return "Unit type name.";
            if (name.contains("device")) return "Device type.";
            return "Type identifier.";
        }
        
        if (name.contains("description") || name.contains("remarks") || name.contains("instructions") || name.contains("message")) {
            if (name.contains("description")) return "Description field.";
            if (name.contains("remarks")) return "Remarks or notes.";
            if (name.contains("instructions")) return "Instructions or notes.";
            if (name.contains("message")) return "Message text.";
            return "Text description or notes.";
        }
        
        if (name.contains("subject") || name.contains("body")) {
            if (name.contains("email")) {
                if (name.contains("subject")) return "Email subject line.";
                if (name.contains("body")) return "Email body content.";
            }
        }
        
        if (name.contains("discount")) {
            if (name.contains("value")) return "Discount value.";
            if (name.contains("per") && name.contains("unit")) return "Discount per unit price.";
            if (name.contains("additional")) return "Additional discount amount.";
            return "Discount amount or percentage.";
        }
        
        if (name.contains("tax") || name.contains("gst") || name.contains("cgst") || name.contains("sgst") || name.contains("igst") || name.contains("ugst") || name.contains("cess")) {
            if (name.contains("total")) return "Total tax amount.";
            if (name.contains("invoice")) {
                if (name.contains("cgst")) return "Invoice CGST amount.";
                if (name.contains("sgst")) return "Invoice SGST amount.";
                if (name.contains("igst")) return "Invoice IGST amount.";
                if (name.contains("ugst")) return "Invoice UGST amount.";
                if (name.contains("cess")) return "Invoice CESS amount.";
                if (name.contains("other")) return "Invoice other tax amount.";
                return "Invoice tax amount.";
            }
            if (name.contains("total") && name.contains("invoice")) {
                if (name.contains("cgst")) return "Total invoice CGST.";
                if (name.contains("sgst")) return "Total invoice SGST.";
                if (name.contains("igst")) return "Total invoice IGST.";
                if (name.contains("ugst")) return "Total invoice UGST.";
                if (name.contains("cess")) return "Total invoice CESS.";
                if (name.contains("other")) return "Total invoice other tax.";
            }
            if (name.contains("calculated")) return "Calculated tax amount.";
            if (name.contains("section")) return "TDS section name.";
            if (name.contains("gst") && name.contains("reg")) return "GST registration type.";
            if (name.contains("gst") && name.contains("in")) return "GSTIN number.";
            if (name.contains("gst") && name.contains("e_commerce")) return "E-commerce GST.";
            return "Tax related field.";
        }
        
        if (name.contains("quantity") || name.contains("qty")) {
            if (name.contains("invoice")) return "Invoice quantity.";
            return "Quantity value.";
        }
        
        if (name.contains("password")) {
            return "Password field.";
        }
        
        if (name.contains("image") || name.contains("photo") || name.contains("profile")) {
            return "Image or profile picture (base64/path).";
        }
        
        if (name.contains("bank")) {
            if (name.contains("name")) return "Bank name.";
            if (name.contains("branch")) return "Bank branch.";
            if (name.contains("city")) return "Bank city.";
            return "Bank related field.";
        }
        
        if (name.contains("user") || name.contains("userid") || name.contains("user_id")) {
            return "User ID who created or owns the record.";
        }
        
        if (name.contains("added_by") || name.contains("created_by")) {
            return "User ID creating the record.";
        }
        
        if (name.contains("approval")) {
            return "Approval user ID.";
        }
        
        if (name.contains("module")) {
            if (name.contains("name")) return "Module name.";
            if (name.contains("id")) return "Module ID.";
            return "Module information.";
        }
        
        if (name.contains("url")) {
            return "URL or endpoint path.";
        }
        
        if (name.contains("device") || name.contains("browser") || name.contains("os") || name.contains("ip") || name.contains("agent")) {
            if (name.contains("device")) {
                if (name.contains("type")) return "Device type.";
                if (name.contains("mobile")) return "Is mobile device flag.";
                if (name.contains("tablet")) return "Is tablet device flag.";
                if (name.contains("desktop")) return "Is desktop device flag.";
                if (name.contains("info")) return "Device information object.";
            }
            if (name.contains("browser")) return "Browser name.";
            if (name.contains("os")) {
                if (name.contains("version")) return "OS version.";
                return "Operating system name.";
            }
            if (name.contains("ip")) return "IP address.";
            if (name.contains("agent")) return "User agent string.";
            return "Device or system information.";
        }
        
        if (name.contains("color")) {
            return "Color indicator.";
        }
        
        if (name.contains("classification")) {
            if (name.contains("date")) return "Classification date.";
            if (name.contains("year")) return "Classification year.";
            return "Classification information.";
        }
        
        if (name.contains("period") || name.contains("limit")) {
            if (name.contains("credit")) {
                if (name.contains("period")) return "Credit period.";
                if (name.contains("limit")) return "Credit limit.";
                if (name.contains("balance")) return "Balance credit limit.";
            }
        }
        
        if (name.contains("terms")) {
            if (name.contains("payment")) return "Payment terms.";
        }
        
        if (name.contains("mode")) {
            if (name.contains("transport")) return "Transport mode.";
        }
        
        if (name.contains("brand")) {
            if (name.contains("id")) return "Brand ID.";
            if (name.contains("name")) return "Brand name.";
        }
        
        // Generate description from field name by converting snake_case to readable text
        if (description.isEmpty()) {
            description = convertFieldNameToDescription(fieldName);
        }
        
        return description.isEmpty() ? "" : description;
    }
    
    private String convertFieldNameToDescription(String fieldName) {
        if (fieldName == null || fieldName.isEmpty()) return "";
        
        // Handle nested fields
        String baseField = fieldName;
        if (fieldName.contains(".")) {
            String[] parts = fieldName.split("\\.");
            baseField = parts[parts.length - 1];
        }
        
        // Convert snake_case to Title Case
        String[] words = baseField.split("_");
        StringBuilder desc = new StringBuilder();
        
        for (int i = 0; i < words.length; i++) {
            if (words[i].isEmpty()) continue;
            String word = words[i].toLowerCase();
            
            // Capitalize first letter
            if (word.length() > 0) {
                word = word.substring(0, 1).toUpperCase() + word.substring(1);
            }
            
            if (i > 0) {
                desc.append(" ");
            }
            desc.append(word);
        }
        
        String result = desc.toString().trim();
        
        // Add appropriate ending
        if (result.endsWith("Id") || result.endsWith("ID")) {
            return result.replace("Id", "ID") + ".";
        }
        if (result.endsWith("Flag") || result.toLowerCase().endsWith("flag")) {
            return result + " (0 or 1).";
        }
        if (result.toLowerCase().endsWith("list") || result.toLowerCase().endsWith("array")) {
            return result + ".";
        }
        
        return result + " field.";
    }
}

