# EMS Consumer

Spring Boot + MyBatis-Plus + Redis consumer that reads electric meter data from Redis list, merges two registers into float, and batch inserts into MySQL.

## Run

1. Start infra

```bash
docker compose up -d
```

2. Build & run app

```bash
./mvnw -v || mvn -v
mvn -q -f pom.xml clean package
java -jar target/ems-consumer-0.0.1-SNAPSHOT.jar
```

3. Prepare device cache mapping (HSET)

```bash
curl -s -X POST localhost:8080/demo/cache -H 'Content-Type: application/json' -d '{"client_id":"C526EA1C514F1465D61B3BE94A5BA09D","field":"1945","value":"db:133:相电压UA1"}'
curl -s -X POST localhost:8080/demo/cache -H 'Content-Type: application/json' -d '{"client_id":"C526EA1C514F1465D61B3BE94A5BA09D","field":"1946","value":"db:133:相电压UA2"}'
curl -s -X POST localhost:8080/demo/cache -H 'Content-Type: application/json' -d '{"client_id":"C526EA1C514F1465D61B3BE94A5BA09D","field":"1947","value":"db:133:相电压UB1"}'
curl -s -X POST localhost:8080/demo/cache -H 'Content-Type: application/json' -d '{"client_id":"C526EA1C514F1465D61B3BE94A5BA09D","field":"1948","value":"db:133:相电压UB2"}'
```

4. Push test payload (LPUSH)

```bash
curl -s -X POST localhost:8080/demo/lpush -H 'Content-Type: application/json' -d '{"data":[{"client_id":"C526EA1C514F1465D61B3BE94A5BA09D","device_type":"db","device_id":"133","point_table_id":1945,"value":18207,"ec_id":"1"},{"client_id":"C526EA1C514F1465D61B3BE94A5BA09D","device_type":"db","device_id":"133","point_table_id":1946,"value":30542,"ec_id":"1"},{"client_id":"C526EA1C514F1465D61B3BE94A5BA09D","device_type":"db","device_id":"133","point_table_id":1947,"value":16625,"ec_id":"1"},{"client_id":"C526EA1C514F1465D61B3BE94A5BA09D","device_type":"db","device_id":"133","point_table_id":1948,"value":18350,"ec_id":"1"}]}'
```

5. Watch app logs: should print "Saved X electric meter records" and data should appear in `dv_electric_meter_records`.

### Notes
- Queue name: `nc:mqtt:data:layer2:db`
- Hash key: `nc:device:cache:<client_id>` with fields = `point_table_id` and value like `db:133:相电压UB1`