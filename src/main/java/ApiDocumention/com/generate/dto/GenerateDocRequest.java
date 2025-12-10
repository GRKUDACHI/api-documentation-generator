package ApiDocumention.com.generate.dto;

public class GenerateDocRequest {
    private String rawText;

    public GenerateDocRequest() {
    }

    public GenerateDocRequest(String rawText) {
        this.rawText = rawText;
    }

    public String getRawText() {
        return rawText;
    }

    public void setRawText(String rawText) {
        this.rawText = rawText;
    }
}

