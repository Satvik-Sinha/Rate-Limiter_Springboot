*** Try these postman curls to test v1 of rate-limiter ***

1- With API Key : 

curl -i -X POST http://localhost:8080/api/v1/checkLimit \
  -H "Content-Type: application/json" \
  -H "X-API-Key: user-123" \
  -d '{"tier": "normal", "ipAddress": "192.168.1.10"}'

2- Without API Key

curl -i -X POST http://localhost:8080/api/v1/checkLimit \
  -H "Content-Type: application/json" \
  -d '{"tier": "plus", "ipAddress": "192.168.1.10"}'


