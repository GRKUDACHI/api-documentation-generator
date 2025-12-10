# Example Curl Commands for Testing

Use these examples to test the API Documentation Generator:

## Example 1: Simple GET Request

```bash
curl -X GET https://api.example.com/users
```

## Example 2: POST Request with Headers and Body

```bash
curl -X POST https://api.example.com/users \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "age": 30,
    "active": true
  }'
```

## Example 3: PUT Request with Query Parameters

```bash
curl -X PUT "https://api.example.com/users/123?include=profile,settings" \
  -H "Content-Type: application/json" \
  -H "X-API-Key: abc123xyz" \
  -d '{"name": "Jane Doe", "email": "jane@example.com"}'
```

## Example 4: DELETE Request

```bash
curl -X DELETE https://api.example.com/users/123 \
  -H "Authorization: Bearer token123"
```

## Example 5: PATCH Request

```bash
curl -X PATCH https://api.example.com/users/123 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer token123" \
  -d '{"status": "inactive"}'
```

## Example 6: Complex Request with Multiple Headers

```bash
curl -X POST https://api.example.com/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9" \
  -H "X-Request-ID: req-12345" \
  -H "X-Client-Version: 1.0.0" \
  -H "Accept: application/json" \
  -d '{
    "items": [
      {"productId": 1, "quantity": 2},
      {"productId": 3, "quantity": 1}
    ],
    "shippingAddress": {
      "street": "123 Main St",
      "city": "New York",
      "zip": "10001"
    }
  }'
```

## Example 7: Request with Query Parameters

```bash
curl -X GET "https://api.example.com/products?category=electronics&page=1&limit=10&sort=price&order=asc"
```

## Example 8: Request without Curl Prefix (Direct HTTP)

```
POST https://api.example.com/auth/login
Content-Type: application/json

{
  "username": "johndoe",
  "password": "secretpassword"
}
```

## Testing Tips

1. Copy any of these examples
2. Paste into the generator textarea
3. Click "Generate Documentation"
4. View the generated markdown and presentation
5. Download the files if needed

## Expected Output

Each example will generate:
- **Markdown Documentation**: Clean, formatted markdown with tables, code blocks, and examples
- **HTML Presentation**: Interactive slides with navigation, perfect for sharing

