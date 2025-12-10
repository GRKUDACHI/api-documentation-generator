package ApiDocumention.com.generate.dto;

import java.util.Map;

public class GenerateDocResponse {
    private String markdown;
    private String presentationHtml;
    private String postmanInstructions;
    private Map<String, Object> meta;

    public GenerateDocResponse() {
    }

    public GenerateDocResponse(String markdown, String presentationHtml, String postmanInstructions, Map<String, Object> meta) {
        this.markdown = markdown;
        this.presentationHtml = presentationHtml;
        this.postmanInstructions = postmanInstructions;
        this.meta = meta;
    }
    
    public GenerateDocResponse(String markdown, String presentationHtml, Map<String, Object> meta) {
        this.markdown = markdown;
        this.presentationHtml = presentationHtml;
        this.postmanInstructions = null;
        this.meta = meta;
    }

    public String getMarkdown() {
        return markdown;
    }

    public void setMarkdown(String markdown) {
        this.markdown = markdown;
    }

    public String getPresentationHtml() {
        return presentationHtml;
    }

    public void setPresentationHtml(String presentationHtml) {
        this.presentationHtml = presentationHtml;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public void setMeta(Map<String, Object> meta) {
        this.meta = meta;
    }

    public String getPostmanInstructions() {
        return postmanInstructions;
    }

    public void setPostmanInstructions(String postmanInstructions) {
        this.postmanInstructions = postmanInstructions;
    }
}

