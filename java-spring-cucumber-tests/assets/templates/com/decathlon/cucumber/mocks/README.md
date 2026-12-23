# Template: WireMock mock file

Generated dynamically per endpoint.

**Naming convention:** `<method>-<resource>.json` (success), `<method>-<resource>-<status>.json` (errors)

## Example for `GET /api/v1/products/{id}`

`get-product.json` (200):

```json
{
  "request": {
    "method": "GET",
    "urlPathPattern": "/api/v1/products/[0-9]+"
  },
  "response": {
    "status": 200,
    "jsonBody": {
      "id": 12345,
      "name": "Example Product"
    },
    "headers": {
      "Content-Type": "application/json"
    }
  },
  "priority": 0
}
```

`get-product-404.json`:

```json
{
  "request": {
    "method": "GET",
    "urlPathPattern": "/api/v1/products/99999"
  },
  "response": {
    "status": 404,
    "jsonBody": {
      "error": "Not Found",
      "message": "Product not found"
    },
    "headers": {
      "Content-Type": "application/json"
    }
  },
  "priority": 1
}
```
