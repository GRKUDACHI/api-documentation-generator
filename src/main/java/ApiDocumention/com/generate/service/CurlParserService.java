package ApiDocumention.com.generate.service;

import ApiDocumention.com.generate.model.ApiSpec;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class CurlParserService {

    public ApiSpec parseCurl(String rawText) {
        ApiSpec spec = new ApiSpec();
        
        if (rawText == null || rawText.isEmpty()) {
            return spec;
        }
        
        // Extract body FIRST from original text to preserve multi-line JSON
        String body = extractBody(rawText);
        if (body != null && !body.isEmpty()) {
            spec.setBody(body);
        }
        
        // Remove body from text before processing other parts to avoid regex issues with large JSON
        String textWithoutBody = removeBodyFromText(rawText);
        
        // Extract HTTP method - check original text first for data flags, then textWithoutBody for -X flag
        String method = extractMethod(rawText, textWithoutBody);
        spec.setMethod(method != null ? method.toUpperCase() : "GET");
        
        // Extract URL
        String url = extractUrl(textWithoutBody);
        if (url != null) {
            spec.setUrl(url);
            // Extract endpoint (path without query params)
            int queryIndex = url.indexOf('?');
            String endpoint = queryIndex > 0 ? url.substring(0, queryIndex) : url;
            spec.setEndpoint(endpoint);
            
            // Extract query parameters
            if (queryIndex > 0) {
                String queryString = url.substring(queryIndex + 1);
                spec.setQueryParams(parseQueryParams(queryString));
            }
        }
        
        // Extract headers
        spec.setHeaders(extractHeaders(textWithoutBody));
        
        return spec;
    }
    
    private String removeBodyFromText(String text) {
        // Find where body starts and remove it to avoid processing large JSON
        String lowerText = text.toLowerCase();
        int dataIndex = -1;
        String dataFlag = null;
        
        // Try --data-raw first
        int dataRawIndex = lowerText.indexOf("--data-raw");
        if (dataRawIndex >= 0) {
            dataIndex = dataRawIndex;
            dataFlag = "--data-raw";
        } else {
            // Try --data
            int dataIndex2 = lowerText.indexOf("--data");
            if (dataIndex2 >= 0) {
                dataIndex = dataIndex2;
                dataFlag = "--data";
            } else {
                // Try -d
                int dIndex = lowerText.indexOf(" -d ");
                if (dIndex < 0) {
                    dIndex = lowerText.indexOf(" -d'");
                }
                if (dIndex < 0) {
                    dIndex = lowerText.indexOf(" -d\"");
                }
                if (dIndex < 0 && lowerText.startsWith("-d ")) {
                    dIndex = 0;
                }
                if (dIndex >= 0) {
                    dataIndex = dIndex + 1;
                    dataFlag = "-d";
                }
            }
        }
        
        if (dataIndex < 0) {
            // No body found, return original text
            return text;
        }
        
        // Return text up to the data flag
        return text.substring(0, dataIndex).trim();
    }

    private String extractMethod(String originalText, String textWithoutBody) {
        if (originalText == null || originalText.isEmpty()) {
            return null;
        }
        
        String lowerOriginal = originalText.toLowerCase();
        String lowerText = textWithoutBody != null ? textWithoutBody.toLowerCase() : lowerOriginal;
        
        // Look for -X METHOD flag first (most explicit) - case insensitive
        // Try multiple patterns to catch different curl formats
        int xIndex = -1;
        String xPattern = null;
        
        // Pattern 1: " -X " or " -x " (with spaces)
        int x1 = lowerText.indexOf(" -x ");
        if (x1 >= 0) {
            xIndex = x1;
            xPattern = " -x ";
        }
        
        // Pattern 2: "\ -X " or "\ -x " (after backslash continuation)
        if (xIndex < 0) {
            int x2 = lowerText.indexOf("\\ -x ");
            if (x2 >= 0) {
                xIndex = x2;
                xPattern = "\\ -x ";
            }
        }
        
        // Pattern 3: "-X " or "-x " at start of line or after curl
        if (xIndex < 0) {
            int x3 = lowerText.indexOf("-x ");
            if (x3 >= 0 && (x3 == 0 || lowerText.charAt(x3 - 1) == ' ' || lowerText.charAt(x3 - 1) == '\\')) {
                xIndex = x3;
                xPattern = "-x ";
            }
        }
        
        // Pattern 4: " -X'" or " -x'" (with single quote)
        if (xIndex < 0) {
            int x4 = lowerText.indexOf(" -x'");
            if (x4 >= 0) {
                xIndex = x4;
                xPattern = " -x'";
            }
        }
        
        // Pattern 5: " -X\"" or " -x\"" (with double quote)
        if (xIndex < 0) {
            int x5 = lowerText.indexOf(" -x\"");
            if (x5 >= 0) {
                xIndex = x5;
                xPattern = " -x\"";
            }
        }
        
        // Pattern 6: "--request " or "--request " (long form)
        if (xIndex < 0) {
            int x6 = lowerText.indexOf("--request ");
            if (x6 >= 0) {
                xIndex = x6;
                xPattern = "--request ";
            }
        }
        
        if (xIndex >= 0 && xPattern != null) {
            // Extract method after -X flag
            int start = xIndex + xPattern.length();
            // Skip any remaining whitespace
            while (start < textWithoutBody.length() && Character.isWhitespace(textWithoutBody.charAt(start))) {
                start++;
            }
            
            if (start < textWithoutBody.length()) {
                int end = start;
                // Extract method name until whitespace, quote, backslash, or end
                while (end < textWithoutBody.length() && 
                       !Character.isWhitespace(textWithoutBody.charAt(end)) && 
                       textWithoutBody.charAt(end) != '\'' && 
                       textWithoutBody.charAt(end) != '"' && 
                       textWithoutBody.charAt(end) != '\\') {
                    end++;
                }
                
                if (end > start) {
                    String method = textWithoutBody.substring(start, end).trim().toUpperCase();
                    if (method.matches("GET|POST|PUT|DELETE|PATCH|HEAD|OPTIONS")) {
                        return method;
                    }
                }
            }
        }
        
        // If no explicit -X flag found, check for data flags in original text to infer POST
        // Check original text because it has the data flags
        if (lowerOriginal.startsWith("curl")) {
            // Check for data flags (these indicate POST request)
            boolean hasData = lowerOriginal.contains(" -d ") || 
                            lowerOriginal.contains(" -d'") ||
                            lowerOriginal.contains(" -d\"") ||
                            lowerOriginal.contains("\\ -d ") ||
                            lowerOriginal.contains("--data") || 
                            lowerOriginal.contains("--data-raw") ||
                            lowerOriginal.contains("--data-binary");
            
            if (hasData) {
                return "POST";
            }
            
            // Default to GET if no data flags found
            return "GET";
        }
        
        return null;
    }

    private String extractUrl(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        
        // Find first occurrence of http:// or https://
        int httpIndex = text.indexOf("http://");
        int httpsIndex = text.indexOf("https://");
        
        int urlStart = -1;
        if (httpsIndex >= 0 && (httpIndex < 0 || httpsIndex < httpIndex)) {
            urlStart = httpsIndex;
        } else if (httpIndex >= 0) {
            urlStart = httpIndex;
        }
        
        if (urlStart >= 0) {
            // Extract URL until whitespace, quote, or end of string
            int urlEnd = urlStart + 7; // Skip "http://" or "https://"
            if (text.startsWith("https://", urlStart)) {
                urlEnd = urlStart + 8; // Skip "https://"
            }
            
            while (urlEnd < text.length()) {
                char c = text.charAt(urlEnd);
                if (Character.isWhitespace(c) || c == '\'' || c == '"' || c == '\\') {
                    break;
                }
                urlEnd++;
            }
            
            if (urlEnd > urlStart) {
                return text.substring(urlStart, urlEnd);
            }
        }
        
        return null;
    }

    private Map<String, String> extractHeaders(String text) {
        Map<String, String> headers = new HashMap<>();
        
        if (text == null || text.isEmpty()) {
            return headers;
        }
        
        String lowerText = text.toLowerCase();
        int searchIndex = 0;
        
        while (true) {
            // Find -H or --header
            int hIndex = lowerText.indexOf(" -h ", searchIndex);
            int headerIndex = lowerText.indexOf("--header", searchIndex);
            
            int flagIndex = -1;
            String flag = null;
            
            if (headerIndex >= 0 && (hIndex < 0 || headerIndex < hIndex)) {
                flagIndex = headerIndex;
                flag = "--header";
            } else if (hIndex >= 0) {
                flagIndex = hIndex;
                flag = "-h";
            }
            
            if (flagIndex < 0) {
                break;
            }
            
            // Find the start of the header value (after flag and whitespace)
            int valueStart = flagIndex + flag.length();
            while (valueStart < text.length() && Character.isWhitespace(text.charAt(valueStart))) {
                valueStart++;
            }
            
            if (valueStart >= text.length()) {
                break;
            }
            
            // Check if value is quoted
            char quoteChar = 0;
            if (text.charAt(valueStart) == '\'' || text.charAt(valueStart) == '"') {
                quoteChar = text.charAt(valueStart);
                valueStart++;
            }
            
            // Find the end of the header value
            int valueEnd = valueStart;
            if (quoteChar != 0) {
                // Find matching quote
                valueEnd = findMatchingQuote(text, valueStart, quoteChar);
            } else {
                // Find until whitespace or newline
                while (valueEnd < text.length() && 
                       !Character.isWhitespace(text.charAt(valueEnd)) && 
                       text.charAt(valueEnd) != '\\') {
                    valueEnd++;
                }
            }
            
            if (valueEnd > valueStart) {
                String headerValue = text.substring(valueStart, valueEnd).trim();
                // Split by colon to get key and value
                int colonIndex = headerValue.indexOf(':');
                if (colonIndex > 0) {
                    String key = headerValue.substring(0, colonIndex).trim();
                    String value = colonIndex + 1 < headerValue.length() ? 
                                  headerValue.substring(colonIndex + 1).trim() : "";
                    if (!key.isEmpty()) {
                        headers.put(key, value);
                    }
                }
            }
            
            searchIndex = valueEnd + 1;
            if (searchIndex >= text.length()) {
                break;
            }
        }
        
        return headers;
    }

    private String extractBody(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        
        // Find --data-raw or --data or -d (case insensitive)
        String lowerText = text.toLowerCase();
        int dataIndex = -1;
        String dataFlag = null;
        
        // Try --data-raw first
        int dataRawIndex = lowerText.indexOf("--data-raw");
        if (dataRawIndex >= 0) {
            dataIndex = dataRawIndex;
            dataFlag = "--data-raw";
        } else {
            // Try --data
            int dataIndex2 = lowerText.indexOf("--data");
            if (dataIndex2 >= 0) {
                dataIndex = dataIndex2;
                dataFlag = "--data";
            } else {
                // Try -d (but make sure it's not part of another word)
                int dIndex = lowerText.indexOf(" -d ");
                if (dIndex < 0) {
                    dIndex = lowerText.indexOf(" -d'");
                }
                if (dIndex < 0) {
                    dIndex = lowerText.indexOf(" -d\"");
                }
                if (dIndex < 0 && lowerText.startsWith("-d ")) {
                    dIndex = 0;
                }
                if (dIndex >= 0) {
                    dataIndex = dIndex + 1; // +1 to account for the space
                    dataFlag = "-d";
                }
            }
        }
        
        if (dataIndex < 0) {
            return null;
        }
        
        // Find the start of the data (after the flag and whitespace)
        int startIndex = dataIndex + dataFlag.length();
        // Skip whitespace
        while (startIndex < text.length() && Character.isWhitespace(text.charAt(startIndex))) {
            startIndex++;
        }
        
        if (startIndex >= text.length()) {
            return null;
        }
        
        // Check if data starts with a quote
        char firstChar = text.charAt(startIndex);
        if (firstChar == '\'' || firstChar == '"') {
            // Find the matching closing quote
            char quoteChar = firstChar;
            int quoteStart = startIndex + 1;
            int quoteEnd = findMatchingQuote(text, quoteStart, quoteChar);
            
            if (quoteEnd > quoteStart) {
                return text.substring(quoteStart, quoteEnd).trim();
            }
        } else {
            // No quotes - extract until end of string or next flag
            // Find the end - either end of string or next --flag
            int endIndex = text.length();
            int nextFlag = text.indexOf(" --", startIndex);
            if (nextFlag > startIndex) {
                endIndex = nextFlag;
            }
            
            String body = text.substring(startIndex, endIndex).trim();
            // Remove trailing backslash if present
            if (body.endsWith("\\")) {
                body = body.substring(0, body.length() - 1).trim();
            }
            return body;
        }
        
        return null;
    }
    
    private int findMatchingQuote(String text, int startPos, char quoteChar) {
        boolean escaped = false;
        for (int i = startPos; i < text.length(); i++) {
            char c = text.charAt(i);
            
            if (escaped) {
                escaped = false;
                continue;
            }
            
            if (c == '\\') {
                escaped = true;
                continue;
            }
            
            if (c == quoteChar) {
                return i;
            }
        }
        
        // If no closing quote found, return end of string
        // This handles cases where the quote might be at the end of the input
        return text.length();
    }

    private Map<String, String> parseQueryParams(String queryString) {
        Map<String, String> params = new HashMap<>();
        if (queryString == null || queryString.isEmpty()) {
            return params;
        }
        
        String[] pairs = queryString.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                params.put(keyValue[0], keyValue[1]);
            } else if (keyValue.length == 1) {
                params.put(keyValue[0], "");
            }
        }
        
        return params;
    }
}

