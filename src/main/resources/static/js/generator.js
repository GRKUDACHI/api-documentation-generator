const API_BASE_URL = 'http://localhost:8080/api';

// Check authentication on page load
window.addEventListener('DOMContentLoaded', () => {
    const token = localStorage.getItem('token');
    const username = localStorage.getItem('username');
    
    if (!token) {
        window.location.href = '/login.html';
        return;
    }
    
    // Display username
    const usernameDisplay = document.getElementById('usernameDisplay');
    if (usernameDisplay && username) {
        usernameDisplay.textContent = `Welcome, ${username}`;
    }
    
    // Setup logout button
    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', () => {
            localStorage.removeItem('token');
            localStorage.removeItem('username');
            window.location.href = '/index.html';
        });
    }
    
    // Setup tab switching
    setupTabs();
    
    // Setup download buttons
    setupDownloadButtons();
});

// Tab switching
function setupTabs() {
    const tabButtons = document.querySelectorAll('.tab-btn');
    const tabContents = document.querySelectorAll('.tab-content');
    
    tabButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            const targetTab = btn.getAttribute('data-tab');
            
            // Remove active class from all buttons and contents
            tabButtons.forEach(b => b.classList.remove('active'));
            tabContents.forEach(c => c.classList.remove('active'));
            
            // Add active class to clicked button and corresponding content
            btn.classList.add('active');
            document.getElementById(`${targetTab}Tab`).classList.add('active');
            
            // Apply theme to presentation if switching to presentation tab
            if (targetTab === 'presentation') {
                setTimeout(() => {
                    applyThemeToPresentation();
                }, 100);
            }
        });
    });
}

function setupPostmanButton() {
    const showPostmanBtn = document.getElementById('showPostmanInstructions');
    if (showPostmanBtn) {
        showPostmanBtn.addEventListener('click', () => {
            // Switch to Postman tab
            const postmanTabBtn = document.getElementById('postmanTabBtn');
            if (postmanTabBtn) {
                postmanTabBtn.click();
            }
        });
    }
}

function displayPostmanInstructions(html) {
    const postmanContent = document.getElementById('postmanInstructionsContent');
    if (postmanContent) {
        postmanContent.innerHTML = html;
    }
}

function setupDownloadButtons() {
    const downloadMarkdown = document.getElementById('downloadMarkdown');
    const downloadMarkdownDoc = document.getElementById('downloadMarkdownDoc');
    const downloadMarkdownPdf = document.getElementById('downloadMarkdownPdf');
    const downloadPresentation = document.getElementById('downloadPresentation');
    const downloadPresentationPdf = document.getElementById('downloadPresentationPdf');
    
    if (downloadMarkdown) {
        downloadMarkdown.addEventListener('click', () => {
            const markdownContent = document.getElementById('markdownContent').textContent;
            if (markdownContent) {
                downloadFile(markdownContent, 'api-documentation.md', 'text/markdown');
            }
        });
    }
    if (downloadMarkdownDoc) {
        downloadMarkdownDoc.addEventListener('click', () => {
            const markdownContent = document.getElementById('markdownContent').innerHTML;
            if (markdownContent) {
                const header = "<html xmlns:o='urn:schemas-microsoft-com:office:office' xmlns:w='urn:schemas-microsoft-com:office:word' xmlns='http://www.w3.org/TR/REC-html40'><head><meta charset='utf-8'></head><body>";
                const footer = "</body></html>";
                const html = header + markdownContent + footer;
                downloadFile(html, 'api-documentation.doc', 'application/msword');
            }
        });
    }
    if (downloadMarkdownPdf) {
        downloadMarkdownPdf.addEventListener('click', () => {
            const markdownContent = document.getElementById('markdownContent');
            if (!markdownContent || !markdownContent.innerHTML || markdownContent.innerHTML.trim() === '') {
                alert('No content to generate PDF. Please generate documentation first.');
                return;
            }
            
            // Use browser's native print-to-PDF (more reliable)
            const printWindow = window.open('', '_blank');
            if (!printWindow) {
                alert('Please allow popups to generate PDF, or use the browser\'s Print function (Ctrl+P / Cmd+P) and select "Save as PDF"');
                return;
            }
            
            // Get current theme
            const isLight = document.documentElement.getAttribute('data-theme') === 'light';
            
            printWindow.document.write(`
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>API Documentation</title>
                    <style>
                        @media print {
                            @page { margin: 1in; }
                            body { margin: 0; }
                        }
                        body {
                            font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                            max-width: 8.5in;
                            margin: 0 auto;
                            padding: 40px;
                            background: #ffffff;
                            color: #000000;
                            line-height: 1.6;
                        }
                        h1 { 
                            color: #000000; 
                            font-size: 28pt; 
                            margin: 24px 0 20px; 
                            font-weight: bold; 
                            page-break-after: avoid;
                        }
                        h2 { 
                            color: #000000; 
                            font-size: 20pt; 
                            margin: 20px 0 16px; 
                            font-weight: bold; 
                            border-bottom: 1px solid #cccccc; 
                            padding-bottom: 8px; 
                            page-break-after: avoid;
                        }
                        h3 { 
                            color: #000000; 
                            font-size: 16pt; 
                            margin: 18px 0 14px; 
                            font-weight: bold; 
                            page-break-after: avoid;
                        }
                        p { 
                            margin-bottom: 12px; 
                            color: #000000; 
                            line-height: 1.6;
                        }
                        code { 
                            background: #f5f5f5; 
                            color: #000000; 
                            padding: 2px 6px; 
                            border-radius: 3px; 
                            font-family: 'Courier New', monospace; 
                            font-size: 10pt; 
                            border: 1px solid #dddddd; 
                        }
                        pre { 
                            background: #f5f5f5; 
                            color: #000000; 
                            padding: 16px; 
                            border-radius: 4px; 
                            border: 1px solid #dddddd; 
                            overflow-x: auto; 
                            margin: 16px 0; 
                            font-family: 'Courier New', monospace; 
                            font-size: 9pt; 
                            word-break: break-word; 
                            white-space: pre-wrap; 
                            page-break-inside: avoid;
                        }
                        pre code { 
                            background: transparent; 
                            padding: 0; 
                            border: none; 
                        }
                        table { 
                            width: 100%; 
                            border-collapse: collapse; 
                            margin: 20px 0; 
                            page-break-inside: avoid;
                        }
                        table th { 
                            background: #f0f0f0; 
                            color: #000000; 
                            font-weight: bold; 
                            padding: 10px; 
                            border: 1px solid #cccccc; 
                            text-align: left;
                        }
                        table td { 
                            padding: 10px; 
                            border: 1px solid #cccccc; 
                            color: #000000; 
                            word-break: break-word; 
                            background: #ffffff; 
                        }
                        ul, ol { 
                            margin-left: 30px; 
                            margin-bottom: 12px; 
                            color: #000000; 
                        }
                        li { 
                            margin-bottom: 8px; 
                            color: #000000; 
                            line-height: 1.6;
                        }
                        strong { 
                            font-weight: bold; 
                            color: #000000; 
                        }
                        a { 
                            color: #0000ee; 
                            text-decoration: underline; 
                            word-break: break-all; 
                        }
                        blockquote {
                            border-left: 4px solid #cccccc;
                            padding-left: 16px;
                            margin: 16px 0;
                            color: #000000;
                            page-break-inside: avoid;
                        }
                        * {
                            color: #000000 !important;
                        }
                    </style>
                </head>
                <body>
                    ${markdownContent.innerHTML}
                </body>
                </html>
            `);
            
            printWindow.document.close();
            
            // Wait for content to load, then trigger print
            setTimeout(() => {
                printWindow.focus();
                printWindow.print();
            }, 500);
        });
    }
    
    if (downloadPresentation) {
        downloadPresentation.addEventListener('click', () => {
            const iframe = document.getElementById('presentationFrame');
            if (iframe && iframe.contentDocument) {
                const htmlContent = iframe.contentDocument.documentElement.outerHTML;
                downloadFile(htmlContent, 'api-presentation.html', 'text/html');
            }
        });
    }
    if (downloadPresentationPdf) {
        downloadPresentationPdf.addEventListener('click', () => {
            const iframe = document.getElementById('presentationFrame');
            if (!iframe || !iframe.contentDocument || !iframe.contentDocument.body) {
                alert('No presentation content available. Please generate documentation first.');
                return;
            }
            
            // Use browser's native print-to-PDF
            const printWindow = window.open('', '_blank');
            if (!printWindow) {
                alert('Please allow popups to generate PDF, or use the browser\'s Print function (Ctrl+P / Cmd+P) and select "Save as PDF"');
                return;
            }
            
            const iframeDoc = iframe.contentDocument;
            const bodyContent = iframeDoc.body.innerHTML;
            
            printWindow.document.write(`
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>API Presentation</title>
                    <style>
                        @media print {
                            @page { margin: 0.5in; }
                            body { margin: 0; }
                        }
                        body {
                            font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                            max-width: 8.5in;
                            margin: 0 auto;
                            padding: 20px;
                            background: #ffffff;
                            color: #000000;
                            line-height: 1.6;
                        }
                        * {
                            color: #000000 !important;
                            background: transparent !important;
                        }
                        h1, h2, h3 {
                            color: #000000 !important;
                            page-break-after: avoid;
                        }
                        table {
                            border-collapse: collapse;
                            width: 100%;
                            margin: 16px 0;
                            page-break-inside: avoid;
                        }
                        table th {
                            background: #f0f0f0 !important;
                            color: #000000 !important;
                            border: 1px solid #cccccc;
                            padding: 10px;
                            font-weight: bold;
                        }
                        table td {
                            color: #000000 !important;
                            border: 1px solid #cccccc;
                            padding: 10px;
                        }
                        code, pre {
                            background: #f5f5f5 !important;
                            color: #000000 !important;
                            border: 1px solid #dddddd;
                            padding: 8px;
                            border-radius: 4px;
                            font-family: 'Courier New', monospace;
                            page-break-inside: avoid;
                        }
                        pre code {
                            background: transparent !important;
                            border: none;
                            padding: 0;
                        }
                    </style>
                </head>
                <body>
                    ${bodyContent}
                </body>
                </html>
            `);
            
            printWindow.document.close();
            
            setTimeout(() => {
                printWindow.focus();
                printWindow.print();
            }, 500);
        });
    }
}

function downloadFile(content, filename, mimeType) {
    const blob = new Blob([content], { type: mimeType });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
}

// Generate documentation
const generateBtn = document.getElementById('generateBtn');
const rawInput = document.getElementById('rawInput');
const loadingIndicator = document.getElementById('loadingIndicator');
const results = document.getElementById('results');

if (generateBtn) {
    generateBtn.addEventListener('click', async () => {
        const inputText = rawInput.value.trim();
        
        if (!inputText) {
            alert('Please paste a curl command or HTTP request');
            return;
        }
        
        const token = localStorage.getItem('token');
        if (!token) {
            window.location.href = '/login.html';
            return;
        }
        
        // Show loading
        loadingIndicator.style.display = 'block';
        results.style.display = 'none';
        generateBtn.disabled = true;
        
        try {
            // Create abort controller for timeout handling (more compatible than AbortSignal.timeout)
            const controller = new AbortController();
            const timeoutId = setTimeout(() => controller.abort(), 300000); // 5 minutes timeout
            
            const response = await fetch(`${API_BASE_URL}/docs/generate`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ rawText: inputText }),
                signal: controller.signal
            });
            
            clearTimeout(timeoutId);
            
            if (response.status === 401) {
                // Token expired or invalid
                localStorage.removeItem('token');
                localStorage.removeItem('username');
                window.location.href = '/login.html';
                return;
            }
            
            let data;
            try {
                data = await response.json();
            } catch (parseError) {
                // If response is not JSON, try to get text
                const text = await response.text();
                throw new Error(text || `Server returned status ${response.status}`);
            }
            
            if (response.ok) {
                // Display markdown
                displayMarkdown(data.markdown);
                
                // Display presentation
                displayPresentation(data.presentationHtml);
                
                // Display Postman instructions if available
                if (data.postmanInstructions) {
                    displayPostmanInstructions(data.postmanInstructions);
                    // Show Postman tab button and instruction button
                    const postmanTabBtn = document.getElementById('postmanTabBtn');
                    const showPostmanBtn = document.getElementById('showPostmanInstructions');
                    if (postmanTabBtn) {
                        postmanTabBtn.style.display = 'inline-block';
                    }
                    if (showPostmanBtn) {
                        showPostmanBtn.style.display = 'inline-block';
                    }
                } else {
                    // Hide Postman tab button if no instructions
                    const postmanTabBtn = document.getElementById('postmanTabBtn');
                    const showPostmanBtn = document.getElementById('showPostmanInstructions');
                    if (postmanTabBtn) {
                        postmanTabBtn.style.display = 'none';
                    }
                    if (showPostmanBtn) {
                        showPostmanBtn.style.display = 'none';
                    }
                }
                
                // Setup Postman button click handler
                setupPostmanButton();
                
                // Show results
                loadingIndicator.style.display = 'none';
                results.style.display = 'block';
            } else {
                // Show detailed error message
                const errorMsg = data.message || data.error || `Error generating documentation (Status: ${response.status})`;
                alert(errorMsg);
                console.error('Error response:', data);
                loadingIndicator.style.display = 'none';
            }
        } catch (error) {
            let errorMessage = 'Network error. Please try again.';
            
            if (error.name === 'AbortError' || error.name === 'TimeoutError') {
                errorMessage = 'Request timed out after 5 minutes. The content may be too large. Please try with a smaller payload or contact support.';
            } else if (error.message) {
                errorMessage = error.message;
            }
            
            alert(errorMessage);
            console.error('Error generating documentation:', error);
            loadingIndicator.style.display = 'none';
        } finally {
            generateBtn.disabled = false;
        }
    });
}

function displayMarkdown(markdown) {
    const markdownContent = document.getElementById('markdownContent');
    
    // Use marked.js to convert markdown to HTML
    if (typeof marked !== 'undefined') {
        const html = marked.parse(markdown);
        markdownContent.innerHTML = html;
        
        // Style Authorization section code to match Request Body
        const h2Elements = markdownContent.querySelectorAll('h2');
        h2Elements.forEach(h2 => {
            if (h2.textContent.trim() === 'Authorization') {
                const nextP = h2.nextElementSibling;
                if (nextP && nextP.tagName === 'P') {
                    const codeElement = nextP.querySelector('code');
                    if (codeElement) {
                        codeElement.classList.add('authorization-code');
                    }
                }
            }
        });
        
        // Add copy buttons to Request Body and Authorization sections
        addCopyButtonsToMarkdown(markdownContent);
        
        // Highlight code blocks
        if (typeof hljs !== 'undefined') {
            markdownContent.querySelectorAll('pre code').forEach(block => {
                hljs.highlightElement(block);
            });
        }
    } else {
        // Fallback: display as plain text
        markdownContent.textContent = markdown;
    }
}

function addCopyButtonsToMarkdown(container) {
    // Find Request Body section
    const h2Elements = container.querySelectorAll('h2');
    h2Elements.forEach(h2 => {
        const headingText = h2.textContent.trim();
        
        // Request Body section
        if (headingText === 'Request Body') {
            const preElement = h2.nextElementSibling;
            if (preElement && preElement.tagName === 'PRE') {
                const codeElement = preElement.querySelector('code');
                const textToCopy = codeElement ? codeElement.textContent : preElement.textContent;
                addCopyButtonToElement(preElement, textToCopy);
            }
        }
        
        // Authorization section
        if (headingText === 'Authorization') {
            const nextP = h2.nextElementSibling;
            if (nextP && nextP.tagName === 'P') {
                const codeElement = nextP.querySelector('code');
                if (codeElement) {
                    addCopyButtonToElement(codeElement, codeElement.textContent);
                }
            }
        }
    });
}

function addCopyButtonToElement(element, textToCopy) {
    // Check if button already exists
    if (element.querySelector('.copy-button')) {
        return;
    }
    
    // Create copy button
    const copyBtn = document.createElement('button');
    copyBtn.className = 'copy-button';
    copyBtn.innerHTML = '<svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M5.5 3.5V1.5C5.5 0.671573 6.17157 0 7 0H12.5C13.3284 0 14 0.671573 14 1.5V9.5C14 10.3284 13.3284 11 12.5 11H10.5V13.5C10.5 14.3284 9.82843 15 9 15H3.5C2.67157 15 2 14.3284 2 13.5V5.5C2 4.67157 2.67157 4 3.5 4H5.5V3.5ZM6.5 4H9C9.82843 4 10.5 4.67157 10.5 5.5V10H12.5C12.7761 10 13 9.77614 13 9.5V1.5C13 1.22386 12.7761 1 12.5 1H7C6.72386 1 6.5 1.22386 6.5 1.5V4ZM3.5 5C3.22386 5 3 5.22386 3 5.5V13.5C3 13.7761 3.22386 14 3.5 14H9C9.27614 14 9.5 13.7761 9.5 13.5V5.5C9.5 5.22386 9.27614 5 9 5H3.5Z" fill="currentColor"/></svg>';
    copyBtn.setAttribute('aria-label', 'Copy to clipboard');
    copyBtn.title = 'Copy to clipboard';
    
    // Ensure parent has relative positioning
    const computedStyle = window.getComputedStyle(element);
    if (computedStyle.position === 'static') {
        element.style.position = 'relative';
    }
    
    // Add click handler
    copyBtn.addEventListener('click', async (e) => {
        e.stopPropagation();
        try {
            await navigator.clipboard.writeText(textToCopy);
            copyBtn.innerHTML = '<svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M13.5 2L6 9.5L2.5 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
            copyBtn.classList.add('copied');
            copyBtn.title = 'Copied!';
            
            setTimeout(() => {
                copyBtn.innerHTML = '<svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M5.5 3.5V1.5C5.5 0.671573 6.17157 0 7 0H12.5C13.3284 0 14 0.671573 14 1.5V9.5C14 10.3284 13.3284 11 12.5 11H10.5V13.5C10.5 14.3284 9.82843 15 9 15H3.5C2.67157 15 2 14.3284 2 13.5V5.5C2 4.67157 2.67157 4 3.5 4H5.5V3.5ZM6.5 4H9C9.82843 4 10.5 4.67157 10.5 5.5V10H12.5C12.7761 10 13 9.77614 13 9.5V1.5C13 1.22386 12.7761 1 12.5 1H7C6.72386 1 6.5 1.22386 6.5 1.5V4ZM3.5 5C3.22386 5 3 5.22386 3 5.5V13.5C3 13.7761 3.22386 14 3.5 14H9C9.27614 14 9.5 13.7761 9.5 13.5V5.5C9.5 5.22386 9.27614 5 9 5H3.5Z" fill="currentColor"/></svg>';
                copyBtn.classList.remove('copied');
                copyBtn.title = 'Copy to clipboard';
            }, 2000);
        } catch (err) {
            console.error('Failed to copy:', err);
            copyBtn.innerHTML = '<svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M8 4V8M8 12H8.01M15 8C15 11.866 11.866 15 8 15C4.13401 15 1 11.866 1 8C1 4.13401 4.13401 1 8 1C11.866 1 15 4.13401 15 8Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
            setTimeout(() => {
                copyBtn.innerHTML = '<svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M5.5 3.5V1.5C5.5 0.671573 6.17157 0 7 0H12.5C13.3284 0 14 0.671573 14 1.5V9.5C14 10.3284 13.3284 11 12.5 11H10.5V13.5C10.5 14.3284 9.82843 15 9 15H3.5C2.67157 15 2 14.3284 2 13.5V5.5C2 4.67157 2.67157 4 3.5 4H5.5V3.5ZM6.5 4H9C9.82843 4 10.5 4.67157 10.5 5.5V10H12.5C12.7761 10 13 9.77614 13 9.5V1.5C13 1.22386 12.7761 1 12.5 1H7C6.72386 1 6.5 1.22386 6.5 1.5V4ZM3.5 5C3.22386 5 3 5.22386 3 5.5V13.5C3 13.7761 3.22386 14 3.5 14H9C9.27614 14 9.5 13.7761 9.5 13.5V5.5C9.5 5.22386 9.27614 5 9 5H3.5Z" fill="currentColor"/></svg>';
            }, 2000);
        }
    });
    
    element.appendChild(copyBtn);
}

function displayPresentation(html) {
    const presentationFrame = document.getElementById('presentationFrame');
    const blob = new Blob([html], { type: 'text/html' });
    const url = URL.createObjectURL(blob);
    
    // Apply theme to presentation after iframe loads
    presentationFrame.onload = function() {
        // Try multiple times in case iframe isn't ready immediately
        setTimeout(() => applyThemeToPresentation(), 50);
        setTimeout(() => applyThemeToPresentation(), 200);
        setTimeout(() => applyThemeToPresentation(), 500);
    };
    
    presentationFrame.src = url;
    
    // Also apply theme immediately if iframe is already loaded
    setTimeout(() => applyThemeToPresentation(), 100);
}

function applyThemeToPresentation() {
    const presentationFrame = document.getElementById('presentationFrame');
    if (!presentationFrame) return;
    
    try {
        // Check if iframe is accessible (blob URLs should be accessible)
        if (!presentationFrame.contentDocument && !presentationFrame.contentWindow) {
            return;
        }
        
        const iframeDoc = presentationFrame.contentDocument || presentationFrame.contentWindow.document;
        if (!iframeDoc || !iframeDoc.body) return;
        
        const currentTheme = document.documentElement.getAttribute('data-theme') || 'dark';
        
        if (currentTheme === 'light') {
        // Inject light theme styles
        let styleElement = iframeDoc.getElementById('light-theme-styles');
        if (!styleElement) {
            styleElement = iframeDoc.createElement('style');
            styleElement.id = 'light-theme-styles';
            iframeDoc.head.appendChild(styleElement);
        }
        
        styleElement.textContent = `
            body {
                background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 50%, #f1f3f5 100%) !important;
                color: #1a1a1a !important;
                margin: 0 !important;
                padding: 0 !important;
            }
            .slides-container {
                max-width: 1200px !important;
                margin: 0 auto !important;
                padding: 28px 22px 100px !important;
            }
            .slide {
                background: linear-gradient(160deg, rgba(255,255,255,0.95), rgba(248,249,250,0.95)) !important;
                border: 1px solid #e2e8f0 !important;
                box-shadow: 0 8px 24px rgba(0,0,0,0.1) !important;
                padding: 40px !important;
                margin-bottom: 22px !important;
                border-radius: 18px !important;
                min-height: 460px !important;
                flex-direction: column !important;
                justify-content: flex-start !important;
                /* Hide by default - JavaScript inline styles will override this */
                display: none;
            }
            /* JavaScript sets inline style="display: flex" on active slide */
            /* Inline styles override CSS, so this will work correctly */
            .slide h1 {
                color: #1a1a1a !important;
            }
            .slide h2 {
                color: #4fd1c5 !important;
                border-bottom: 1px solid #e2e8f0 !important;
                margin-top: 26px !important;
                margin-bottom: 20px !important;
                padding-bottom: 10px !important;
            }
            .slide h3 {
                color: #4a5568 !important;
                margin-top: 18px !important;
                margin-bottom: 12px !important;
            }
            .slide p {
                color: #4a5568 !important;
                margin-bottom: 14px !important;
                line-height: 1.7 !important;
            }
            .slide table {
                background: #ffffff !important;
                border: 1px solid #e2e8f0 !important;
                border-collapse: collapse !important;
                width: 100% !important;
                table-layout: auto !important;
            }
            .slide table th {
                background-color: #f0f7ff !important;
                color: #1a1a1a !important;
                border-bottom: 2px solid #4fd1c5 !important;
                padding: 14px 16px !important;
                text-align: left !important;
                font-weight: 700 !important;
                vertical-align: top !important;
            }
            .slide table td {
                color: #1a1a1a !important;
                border-bottom: 1px solid #e2e8f0 !important;
                padding: 14px 16px !important;
                text-align: left !important;
                vertical-align: top !important;
                word-break: break-word !important;
                background-color: #ffffff !important;
            }
            .slide table td code {
                background-color: transparent !important;
                color: #1a1a1a !important;
                border: none !important;
                padding: 0 !important;
                font-family: 'Courier New', monospace !important;
            }
            .slide table td:not(:has(code)) {
                color: #1a1a1a !important;
                background-color: #ffffff !important;
            }
            .slide table th:first-child,
            .slide table td:first-child {
                width: 30% !important;
                min-width: 150px !important;
            }
            .slide table th:last-child,
            .slide table td:last-child {
                width: 70% !important;
            }
            .slide table tr:hover {
                background-color: rgba(79, 209, 197, 0.1) !important;
            }
            .slide code {
                background-color: #f0f7ff !important;
                color: #1a1a1a !important;
                border: 1px solid #cbd5e0 !important;
                padding: 2px 6px !important;
                border-radius: 6px !important;
                font-family: 'Courier New', monospace !important;
                font-size: 0.9em !important;
            }
            /* Override code styles in table cells - no background, dark text */
            /* Fix code elements in table cells - no background box, dark text */
            .slide table td code,
            .slide table td > code,
            .slide table tbody td code {
                background-color: transparent !important;
                color: #1a1a1a !important;
                border: none !important;
                padding: 0 !important;
                font-size: inherit !important;
                display: inline !important;
            }
            /* Fix all text in table value cells */
            .slide table tbody td:last-child,
            .slide table tbody td:nth-child(2) {
                color: #1a1a1a !important;
                background-color: #ffffff !important;
            }
            /* Ensure table cell text is dark, not blue */
            .slide table td {
                color: #1a1a1a !important;
                background-color: #ffffff !important;
            }
            .slide table td *,
            .slide table td span,
            .slide table td div {
                color: #1a1a1a !important;
                background-color: transparent !important;
            }
            /* Remove any gray backgrounds from table cells */
            .slide table td:not(:has(code)) {
                background-color: #ffffff !important;
            }
            /* Ensure no blue colors in table values */
            .slide table tbody td {
                color: #1a1a1a !important;
                background-color: #ffffff !important;
            }
            .method-badge {
                display: inline-block !important;
                padding: 9px 16px !important;
                border-radius: 8px !important;
                font-weight: 700 !important;
                font-size: 0.9em !important;
                margin-right: 10px !important;
                margin-bottom: 10px !important;
            }
            .slide pre {
                background-color: #ffffff !important;
                background: #ffffff !important;
                color: #000000 !important;
                border: 1px solid #e2e8f0 !important;
                padding: 18px 50px 18px 18px !important;
                border-radius: 12px !important;
                overflow-x: auto !important;
                margin: 16px 0 !important;
                white-space: pre-wrap !important;
                word-wrap: break-word !important;
                position: relative !important;
            }
            .slide pre code {
                background-color: transparent !important;
                background: transparent !important;
                color: #000000 !important;
                padding: 0 !important;
                font-family: 'Courier New', monospace !important;
                font-size: 0.95em !important;
            }
            /* Force all text inside pre/code to be black - override syntax highlighting */
            .slide pre code *,
            .slide pre code span,
            .slide pre code .hljs-string,
            .slide pre code .hljs-keyword,
            .slide pre code .hljs-comment,
            .slide pre code .hljs-number,
            .slide pre code .hljs-function,
            .slide pre code .hljs-variable,
            .slide pre code .hljs-attr,
            .slide pre code .hljs-property,
            .slide pre code .hljs-title,
            .slide pre code .hljs-built_in,
            .slide pre code .hljs-literal,
            .slide pre code .hljs-type,
            .slide pre code .hljs-selector-class,
            .slide pre code .hljs-selector-id,
            .slide pre code .hljs-tag,
            .slide pre code .hljs-name,
            .slide pre code .hljs-attribute,
            .slide pre code .hljs-value,
            .slide pre code .hljs-punctuation,
            .slide pre code .hljs-operator {
                color: #000000 !important;
                background-color: transparent !important;
                background: transparent !important;
            }
            /* Override any syntax highlighting classes - force white background and black text */
            .slide pre .hljs,
            .slide pre code.hljs,
            .slide pre code.hljs * {
                background-color: #ffffff !important;
                background: #ffffff !important;
                color: #000000 !important;
            }
            /* Ensure all pre elements have white background - very specific overrides */
            .slide pre * {
                background-color: transparent !important;
                background: transparent !important;
            }
            /* Override any inline styles or other CSS - Request Body and cURL slides */
            .slide div[data-slide="5"] pre,
            .slide div[data-slide="6"] pre,
            .slide div[data-slide="5"] pre code,
            .slide div[data-slide="6"] pre code,
            .slide div[data-slide="5"] pre code *,
            .slide div[data-slide="6"] pre code * {
                background-color: #ffffff !important;
                background: #ffffff !important;
                color: #000000 !important;
            }
            /* Force all nested elements to have black text - universal override */
            .slide pre *,
            .slide pre code *,
            .slide pre code span,
            .slide pre code span *,
            .slide pre code div,
            .slide pre code div *,
            .slide pre code em,
            .slide pre code strong,
            .slide pre code b,
            .slide pre code i {
                color: #000000 !important;
                background-color: transparent !important;
                background: transparent !important;
            }
            /* Universal override for ANY element inside pre */
            .slide pre [class*="hljs"],
            .slide pre [class*="hljs"] *,
            .slide pre code [class*="hljs"],
            .slide pre code [class*="hljs"] * {
                color: #000000 !important;
                background-color: transparent !important;
                background: transparent !important;
            }
            /* Force white background on pre container */
            .slide pre,
            .slide pre[class],
            .slide pre[style] {
                background-color: #ffffff !important;
                background: #ffffff !important;
            }
            /* Copy Button Styling for Presentation */
            .code-block-wrapper {
                position: relative !important;
                margin: 16px 0 !important;
            }
            .copy-button {
                position: absolute !important;
                top: 10px !important;
                right: 10px !important;
                background: rgba(79, 209, 197, 0.1) !important;
                border: 1px solid rgba(79, 209, 197, 0.3) !important;
                border-radius: 6px !important;
                padding: 0 !important;
                cursor: pointer !important;
                color: #4fd1c5 !important;
                transition: all 0.2s ease !important;
                z-index: 100 !important;
                display: flex !important;
                align-items: center !important;
                justify-content: center !important;
                opacity: 0.85 !important;
                font-size: 0 !important;
                width: 32px !important;
                height: 32px !important;
                box-shadow: 0 2px 8px rgba(0,0,0,0.2) !important;
                margin: 0 !important;
            }
            .copy-button:hover {
                background: rgba(79, 209, 197, 0.2) !important;
                border-color: rgba(79, 209, 197, 0.5) !important;
                opacity: 1 !important;
                transform: scale(1.05) !important;
            }
            .copy-button.copied {
                background: rgba(73, 204, 144, 0.2) !important;
                border-color: rgba(73, 204, 144, 0.5) !important;
                color: #49cc90 !important;
            }
            .copy-button svg {
                width: 16px !important;
                height: 16px !important;
            }
            .endpoint {
                background-color: #ffffff !important;
                color: #1a1a1a !important;
                border: 1px solid #e2e8f0 !important;
                padding: 12px !important;
                border-radius: 10px !important;
                display: inline-block !important;
                margin: 10px 0 !important;
                word-break: break-all !important;
                max-width: 100% !important;
            }
            .slide-counter {
                background-color: rgba(255,255,255,0.95) !important;
                color: #4fd1c5 !important;
                border: 1px solid #e2e8f0 !important;
                box-shadow: 0 4px 12px rgba(0,0,0,0.1) !important;
            }
            .nav-btn {
                background: linear-gradient(120deg, #4fd1c5, #38c4b8) !important;
                color: #ffffff !important;
                box-shadow: 0 4px 12px rgba(79, 209, 197, 0.3) !important;
            }
            .nav-btn:hover {
                box-shadow: 0 6px 16px rgba(79, 209, 197, 0.4) !important;
            }
            .slide ul {
                list-style: none !important;
                padding: 0 !important;
                margin: 16px 0 !important;
            }
            .slide ul li {
                color: #4a5568 !important;
                border-bottom: 1px solid #e2e8f0 !important;
                padding: 12px 0 !important;
                margin: 0 !important;
                line-height: 1.6 !important;
            }
            .slide ul li:last-child {
                border-bottom: none !important;
            }
            .slide ul li strong {
                color: #1a1a1a !important;
                font-weight: 700 !important;
            }
            .slide table tr:last-child td {
                border-bottom: none !important;
            }
        `;
    } else {
        // Remove light theme styles if dark theme
        const styleElement = iframeDoc.getElementById('light-theme-styles');
        if (styleElement) {
            styleElement.remove();
        }
        }
    } catch (e) {
        // Silently fail if iframe is not accessible (cross-origin or not loaded)
        console.debug('Could not apply theme to presentation:', e);
    }
}

// Listen for theme changes and update presentation
document.addEventListener('DOMContentLoaded', () => {
    // Override toggleTheme to also update presentation
    const originalToggleTheme = window.toggleTheme;
    if (originalToggleTheme) {
        window.toggleTheme = function() {
            originalToggleTheme();
            setTimeout(() => {
                applyThemeToPresentation();
            }, 100);
        };
    }
    
    // Also listen for theme changes via theme.js
    const observer = new MutationObserver(() => {
        applyThemeToPresentation();
    });
    
    observer.observe(document.documentElement, {
        attributes: true,
        attributeFilter: ['data-theme']
    });
});


