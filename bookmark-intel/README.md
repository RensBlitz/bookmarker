# Bookmark Intel

Maven Spring Boot app.

## Run

```
mvn spring-boot:run
```

App on http://localhost:8080

H2 console: http://localhost:8080/h2-console
JDBC URL: `jdbc:h2:file:./data/bookmark-intel-db`

## cURL

Create/share:
```
curl -s -X POST http://localhost:8080/api/bookmarks/share \
  -H 'Content-Type: application/json' \
  -d '{"url":"https://example.com/path?utm_source=foo","title":"Ex","sourceApp":"curl"}'
```

List:
```
curl -s http://localhost:8080/api/bookmarks | jq .
```

Share-target form:
```
curl -s -X POST http://localhost:8080/share-target \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  --data 'url=https://x.com/somepost?utm_medium=aa&gclid=bb&title=Hello'
```